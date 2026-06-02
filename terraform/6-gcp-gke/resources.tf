
# 1. Read Remote States
data "terraform_remote_state" "base" {
  backend = "gcs"
  config = {
    bucket = var.remote_state_bucket
    prefix = "terraform/state/gcp-base"
  }
}

# 2. Dedicated GKE Subnet with secondary IP ranges
# Placed in Layer 6 (not Layer 0) because it exists solely to support GKE.
# Primary range : 10.0.4.0/22  — up to 1 024 nodes
# Pod range     : 10.100.0.0/14 — ~260 k pod IPs  (alias IP, can exceed VPC CIDR)
# Service range : 10.104.0.0/20 —   4 096 ClusterIP services
resource "google_compute_subnetwork" "gke" {
  name                     = "fju-miia-gke-subnet"
  ip_cidr_range            = "10.0.4.0/22"
  network                  = data.terraform_remote_state.base.outputs.network_id
  region                   = var.region
  private_ip_google_access = true

  secondary_ip_range {
    range_name    = "gke-pods"
    ip_cidr_range = "10.100.0.0/14"
  }

  secondary_ip_range {
    range_name    = "gke-services"
    ip_cidr_range = "10.104.0.0/20"
  }
}

# 3. Cloud Router NAT for GKE subnet egress
# The existing NAT in Layer 0 only covers the private subnet.
# Adding a second NAT config on the same router handles GKE node outbound traffic
# (pulling container images, reaching external APIs, etc.).
data "google_compute_router" "base" {
  name    = "fju-miia-router"
  network = data.terraform_remote_state.base.outputs.network_name
  region  = var.region
}

resource "google_compute_router_nat" "gke" {
  name                               = "fju-miia-gke-nat"
  router                             = data.google_compute_router.base.name
  region                             = var.region
  nat_ip_allocate_option             = "AUTO_ONLY"
  source_subnetwork_ip_ranges_to_nat = "LIST_OF_SUBNETWORKS"

  subnetwork {
    name                    = google_compute_subnetwork.gke.id
    source_ip_ranges_to_nat = ["ALL_IP_RANGES"]
  }
}

# 4. GKE Autopilot Cluster
# Autopilot: no node pool management, nodes are provisioned on-demand per Pod request.
# Private nodes: node VMs have only internal IPs; egress via Cloud NAT above.
# Master endpoint is public (enable_private_endpoint = false) so operators can run
# kubectl from their workstations without VPN.
resource "google_container_cluster" "primary" {
  name     = "fju-miia-gke"
  location = var.region

  enable_autopilot = true

  network    = data.terraform_remote_state.base.outputs.network_name
  subnetwork = google_compute_subnetwork.gke.name

  private_cluster_config {
    enable_private_nodes    = true
    enable_private_endpoint = false
    master_ipv4_cidr_block  = "172.16.0.0/28"
  }

  ip_allocation_policy {
    cluster_secondary_range_name  = "gke-pods"
    services_secondary_range_name = "gke-services"
  }

  workload_identity_config {
    workload_pool = "${var.project_id}.svc.id.goog"
  }

  dynamic "master_authorized_networks_config" {
    for_each = length(var.admin_ipv4_cidr_blocks) > 0 ? [1] : []
    content {
      dynamic "cidr_blocks" {
        for_each = var.admin_ipv4_cidr_blocks
        content {
          cidr_block   = cidr_blocks.value.cidr_block
          display_name = cidr_blocks.value.display_name
        }
      }
    }
  }

  deletion_protection = var.deletion_protection
}

# 5. Wait for Workload Identity Pool to propagate
# The pool (project.svc.id.goog) is created when the GKE cluster is provisioned,
# but it takes additional time to become available in GCP IAM.
resource "time_sleep" "wait_workload_identity_pool" {
  depends_on      = [google_container_cluster.primary]
  create_duration = "30s"
}

# 6. Workload Identity binding
# Allows the Kubernetes ServiceAccount (KSA) inside the backend namespace to
# impersonate app-runtime-sa, so Pods can call GCP APIs (Cloud SQL) without
# storing a service-account key file.
resource "google_service_account_iam_member" "workload_identity_backend" {
  service_account_id = "projects/${var.project_id}/serviceAccounts/${data.terraform_remote_state.base.outputs.app_service_account_email}"
  role               = "roles/iam.workloadIdentityUser"
  member             = "serviceAccount:${var.project_id}.svc.id.goog[${var.app_namespace}/${var.app_ksa_name}]"

  depends_on = [time_sleep.wait_workload_identity_pool]
}
