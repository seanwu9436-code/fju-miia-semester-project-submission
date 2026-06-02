
# 0. GCS Buckets

# Bootstrap bucket — created manually before Terraform was initialized.
# State for all layers is stored here; prevent_destroy guards against accidental deletion.
resource "google_storage_bucket" "terraform_states" {
  name                        = "fju-miia-terraform-states"
  location                    = var.region
  uniform_bucket_level_access = true

  versioning {
    enabled = true
  }

  lifecycle {
    prevent_destroy = true
  }
}

# Dedicated bucket for SQL schema files uploaded during Cloud SQL import operations.
resource "google_storage_bucket" "sql_files" {
  name                        = "fju-miia-sql-file"
  location                    = var.region
  uniform_bucket_level_access = true

  lifecycle {
    prevent_destroy = true
  }
}

# Allow the Cloud SQL instance's service account to read SQL files for import.
data "google_sql_database_instance" "postgres" {
  name = "fju-miia-postgres"
}

resource "google_storage_bucket_iam_member" "cloudsql_sql_files_reader" {
  bucket = google_storage_bucket.sql_files.name
  role   = "roles/storage.objectViewer"
  member = "serviceAccount:${data.google_sql_database_instance.postgres.service_account_email_address}"
}

# 1. Declarative GCP APIs Activation
locals {
  gcp_services = [
    "compute.googleapis.com",
    "cloudkms.googleapis.com",
    "iam.googleapis.com",
    "iamcredentials.googleapis.com",
    "sqladmin.googleapis.com",
    "run.googleapis.com",
    "vpcaccess.googleapis.com",
    "artifactregistry.googleapis.com",
    "container.googleapis.com",
    "sts.googleapis.com",
    "iap.googleapis.com"
  ]
}

resource "google_project_service" "services" {
  for_each = toset(local.gcp_services)
  project  = var.project_id
  service  = each.key

  disable_on_destroy = false
}

# Introduce a sleep period to allow enabled Google Cloud APIs to fully propagate across GCP internal systems.
resource "time_sleep" "wait_api_propagation" {
  depends_on      = [google_project_service.services]
  create_duration = "30s"
}

# 2. Custom VPC Network
resource "google_compute_network" "this" {
  name                    = "fju-miia-vpc"
  auto_create_subnetworks = false

  depends_on = [time_sleep.wait_api_propagation]
}

# 3. Subnets
resource "google_compute_subnetwork" "private" {
  name                     = "fju-miia-private-subnet"
  ip_cidr_range            = cidrsubnet(var.vpc_cidr, 8, 1) # 10.0.1.0/24
  network                  = google_compute_network.this.id
  region                   = var.region
  private_ip_google_access = true
}

resource "google_compute_subnetwork" "public" {
  name          = "fju-miia-public-subnet"
  ip_cidr_range = cidrsubnet(var.vpc_cidr, 8, 2) # 10.0.2.0/24
  network       = google_compute_network.this.id
  region        = var.region
}

# 4. Cloud Router & NAT Gateway (for Private Subnet internet outbound egress)
resource "google_compute_router" "this" {
  name    = "fju-miia-router"
  network = google_compute_network.this.id
  region  = var.region
}

resource "google_compute_router_nat" "this" {
  name                               = "fju-miia-nat"
  router                             = google_compute_router.this.name
  region                             = var.region
  nat_ip_allocate_option             = "AUTO_ONLY"
  source_subnetwork_ip_ranges_to_nat = "LIST_OF_SUBNETWORKS"

  subnetwork {
    name                    = google_compute_subnetwork.private.id
    source_ip_ranges_to_nat = ["ALL_IP_RANGES"]
  }
}

# 5. Service Accounts
resource "google_service_account" "vault" {
  account_id   = "vault-gce-sa"
  display_name = "Service Account for Vault GCE VM instance"

  depends_on = [time_sleep.wait_api_propagation]
}

resource "google_service_account" "app" {
  account_id   = "app-runtime-sa"
  display_name = "Service Account for Keycloak and Application Runtime"

  depends_on = [time_sleep.wait_api_propagation]
}

# 6. Cloud KMS for Vault Auto-Unseal
resource "google_kms_key_ring" "this" {
  name     = "vault-keyring"
  location = var.region

  depends_on = [time_sleep.wait_api_propagation]
}

resource "google_kms_crypto_key" "vault_unseal" {
  name            = "vault-unseal-key"
  key_ring        = google_kms_key_ring.this.id
  rotation_period = "2592000s" # 30 days
}

resource "google_kms_crypto_key_iam_binding" "vault_kms" {
  crypto_key_id = google_kms_crypto_key.vault_unseal.id
  role          = "roles/cloudkms.cryptoKeyEncrypterDecrypter"

  members = [
    "serviceAccount:${google_service_account.vault.email}"
  ]
}

resource "google_kms_crypto_key_iam_binding" "vault_kms_viewer" {
  crypto_key_id = google_kms_crypto_key.vault_unseal.id
  role          = "roles/cloudkms.viewer"

  members = [
    "serviceAccount:${google_service_account.vault.email}"
  ]
}

resource "google_project_iam_member" "app_cloudsql_client" {
  project = var.project_id
  role    = "roles/cloudsql.client"
  member  = "serviceAccount:${google_service_account.app.email}"
}

# Allow Vault GCE SA to look up service account metadata in GCP IAM.
# Required by the Vault GCP auth backend to verify signed JWTs during developer login (iam type).
resource "google_project_iam_member" "vault_sa_viewer" {
  project = var.project_id
  role    = "roles/iam.serviceAccountViewer"
  member  = "serviceAccount:${google_service_account.vault.email}"
}

# Allow Vault GCE SA to look up Compute instances in GCP.
# Required by the Vault GCP auth backend to verify GCE identity tokens (gce type).
resource "google_project_iam_member" "vault_compute_viewer" {
  project = var.project_id
  role    = "roles/compute.viewer"
  member  = "serviceAccount:${google_service_account.vault.email}"
}

# Grant developers IAP tunnel access so they can SSH into private infra VMs (e.g. Vault)
resource "google_project_iam_member" "developer_iap_tunnel" {
  for_each = toset(var.developer_emails)
  project  = var.project_id
  role     = "roles/iap.tunnelResourceAccessor"
  member   = "user:${each.value}"
}

# 7. Artifact Registry for backend container images
resource "google_artifact_registry_repository" "backend" {
  repository_id = "fju-miia-backend"
  location      = var.region
  format        = "DOCKER"
  description   = "Docker registry for backend application images"

  depends_on = [time_sleep.wait_api_propagation]
}

# Allow app-runtime-sa to pull images from Artifact Registry
resource "google_artifact_registry_repository_iam_member" "app_reader" {
  project    = var.project_id
  location   = google_artifact_registry_repository.backend.location
  repository = google_artifact_registry_repository.backend.name
  role       = "roles/artifactregistry.reader"
  member     = "serviceAccount:${google_service_account.app.email}"
}

# 8. Grant developers serviceAccountTokenCreator on app-runtime-sa so they can
# generate signed JWTs to authenticate against Vault's GCP auth backend
resource "google_service_account_iam_member" "developer_impersonate_app" {
  for_each           = toset(var.developer_emails)
  service_account_id = google_service_account.app.name
  role               = "roles/iam.serviceAccountTokenCreator"
  member             = "user:${each.value}"
}

# 9. Workload Identity Federation — GitHub Actions CI/CD

resource "google_service_account" "ci" {
  account_id   = "ci-cd-sa"
  display_name = "Service Account for GitHub Actions CI/CD"

  depends_on = [time_sleep.wait_api_propagation]
}

# WIF pool: one pool per project is typical.
resource "google_iam_workload_identity_pool" "github" {
  workload_identity_pool_id = "github-actions-pool"
  display_name              = "GitHub Actions Pool"
  description               = "WIF pool for GitHub Actions OIDC tokens"

  depends_on = [time_sleep.wait_api_propagation]
}

# OIDC provider — bound to this repo only via attribute_condition.
resource "google_iam_workload_identity_pool_provider" "github" {
  workload_identity_pool_id          = google_iam_workload_identity_pool.github.workload_identity_pool_id
  workload_identity_pool_provider_id = "github-provider"
  display_name                       = "GitHub Actions OIDC Provider"

  attribute_mapping = {
    "google.subject"       = "assertion.sub"
    "attribute.actor"      = "assertion.actor"
    "attribute.repository" = "assertion.repository"
  }

  # Restrict to tokens issued for this repository only.
  attribute_condition = "assertion.repository == \"${var.github_repo}\""

  oidc {
    issuer_uri = "https://token.actions.githubusercontent.com"
  }
}

# Allow GitHub Actions from the bound repository to impersonate the CI SA.
resource "google_service_account_iam_member" "github_wif_ci" {
  service_account_id = google_service_account.ci.name
  role               = "roles/iam.workloadIdentityUser"
  member             = "principalSet://iam.googleapis.com/${google_iam_workload_identity_pool.github.name}/attribute.repository/${var.github_repo}"
}

# CI SA: push images to Artifact Registry.
resource "google_artifact_registry_repository_iam_member" "ci_writer" {
  project    = var.project_id
  location   = google_artifact_registry_repository.backend.location
  repository = google_artifact_registry_repository.backend.name
  role       = "roles/artifactregistry.writer"
  member     = "serviceAccount:${google_service_account.ci.email}"
}

# CI SA: update Kubernetes Deployments in GKE (kubectl set image).
resource "google_project_iam_member" "ci_gke_developer" {
  project = var.project_id
  role    = "roles/container.developer"
  member  = "serviceAccount:${google_service_account.ci.email}"
}

# GKE node kubelet pulls images using the Compute Engine default SA, not the pod SA.
# Without this binding the node gets 403 when pulling from Artifact Registry.
data "google_compute_default_service_account" "default" {
  project = var.project_id
}

resource "google_artifact_registry_repository_iam_member" "gke_node_reader" {
  project    = var.project_id
  location   = google_artifact_registry_repository.backend.location
  repository = google_artifact_registry_repository.backend.name
  role       = "roles/artifactregistry.reader"
  member     = "serviceAccount:${data.google_compute_default_service_account.default.email}"
}

# Note: Google Sign-In OAuth 2.0 Client ID (Web application type) cannot be
# managed via Terraform. The google_iap_brand / google_iap_client resources
# were permanently shut down on 2026-03-19, and google_iam_oauth_client is
# for Workforce Identity Federation only (not end-user OAuth).
#
# Manual step (one-time):
#   GCP Console → APIs & Services → Credentials → Create Credentials
#   → OAuth client ID → Web application
#   → Authorised redirect URIs: https://api.homelab-infra.dev/login/oauth2/code/google
#
# After creation, set the resulting client_id / client_secret as the
# google_oauth_client_id / google_oauth_client_secret variables in
# terraform/3-gcp-vault-bstrp/terraform.tfvars — Layer 3 will write them
# into Vault at secret/app/google.
