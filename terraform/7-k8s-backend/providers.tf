
terraform {
  backend "gcs" {
    bucket = "fju-miia-terraform-states"
    prefix = "terraform/state/k8s-backend"
  }
  required_version = ">= 1.11.0"
  required_providers {
    google = {
      source  = "hashicorp/google"
      version = "~> 7.32.0"
    }
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "2.38.0"
    }
    helm = {
      source  = "hashicorp/helm"
      version = "3.0.2"
    }
    vault = {
      source  = "hashicorp/vault"
      version = "5.5.0"
    }
  }
}

provider "google" {
  project = var.project_id
  region  = var.region
}

# Resolve GKE credentials at plan-time from the existing cluster.
# Requires the caller to have container.clusters.get permission.
data "google_client_config" "default" {}

data "google_container_cluster" "primary" {
  name     = "fju-miia-gke"
  location = var.region
}

provider "kubernetes" {
  host  = "https://${data.google_container_cluster.primary.endpoint}"
  token = data.google_client_config.default.access_token
  cluster_ca_certificate = base64decode(
    data.google_container_cluster.primary.master_auth[0].cluster_ca_certificate
  )
}

provider "vault" {
  address          = var.vault_addr
  skip_child_token = true
  # Token resolved from VAULT_TOKEN env var (set by caller before terraform apply)
}

provider "helm" {
  kubernetes = {
    host  = "https://${data.google_container_cluster.primary.endpoint}"
    token = data.google_client_config.default.access_token
    cluster_ca_certificate = base64decode(
      data.google_container_cluster.primary.master_auth[0].cluster_ca_certificate
    )
  }
}
