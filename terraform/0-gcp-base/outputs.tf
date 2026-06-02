
output "terraform_states_bucket_name" {
  value       = google_storage_bucket.terraform_states.name
  description = "GCS bucket name used for all Terraform remote state"
}

output "sql_files_bucket_name" {
  value       = google_storage_bucket.sql_files.name
  description = "GCS bucket name for Cloud SQL schema import files"
}

output "network_id" {
  value       = google_compute_network.this.id
  description = "The ID of the created VPC network"
}

output "network_name" {
  value       = google_compute_network.this.name
  description = "The name of the created VPC network"
}

output "private_subnet_id" {
  value       = google_compute_subnetwork.private.id
  description = "The ID of the private subnet"
}

output "private_subnet_name" {
  value       = google_compute_subnetwork.private.name
  description = "The name of the private subnet"
}

output "public_subnet_id" {
  value       = google_compute_subnetwork.public.id
  description = "The ID of the public subnet"
}

output "public_subnet_name" {
  value       = google_compute_subnetwork.public.name
  description = "The name of the public subnet"
}

output "vault_service_account_email" {
  value       = google_service_account.vault.email
  description = "The email address of the Vault service account"
}

output "app_service_account_email" {
  value       = google_service_account.app.email
  description = "The email address of the application runtime service account"
}

output "kms_key_ring_id" {
  value       = google_kms_key_ring.this.id
  description = "The fully qualified ID of the KMS Key Ring"
}

output "kms_crypto_key_id" {
  value       = google_kms_crypto_key.vault_unseal.id
  description = "The fully qualified ID of the KMS Crypto Key for Vault auto-unseal"
}

output "kms_key_ring_name" {
  value       = google_kms_key_ring.this.name
  description = "The short name of the KMS Key Ring"
}

output "kms_crypto_key_name" {
  value       = google_kms_crypto_key.vault_unseal.name
  description = "The short name of the KMS Crypto Key"
}

output "artifact_registry_url" {
  value       = "${var.region}-docker.pkg.dev/${var.project_id}/${google_artifact_registry_repository.backend.repository_id}"
  description = "The base URL of the Artifact Registry Docker repository (without image name)"
}

output "ci_service_account_email" {
  value       = google_service_account.ci.email
  description = "Email of the CI/CD service account used by GitHub Actions; set as GCP_CI_SA Actions variable"
}

output "workload_identity_provider" {
  value       = google_iam_workload_identity_pool_provider.github.name
  description = "Full WIF provider resource name for google-github-actions/auth; set as GCP_WIF_PROVIDER Actions variable"
}
