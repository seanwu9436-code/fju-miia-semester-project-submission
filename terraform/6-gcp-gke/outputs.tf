
output "cluster_name" {
  value       = google_container_cluster.primary.name
  description = "GKE cluster name; used in gcloud container clusters get-credentials"
}

output "cluster_location" {
  value       = google_container_cluster.primary.location
  description = "Region where the GKE cluster is deployed"
}

output "gke_subnet_name" {
  value       = google_compute_subnetwork.gke.name
  description = "Name of the dedicated GKE subnet"
}

output "workload_identity_pool" {
  value       = "${var.project_id}.svc.id.goog"
  description = "Workload Identity Pool; annotate Kubernetes ServiceAccounts with this value"
}
