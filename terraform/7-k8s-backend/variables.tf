
variable "project_id" {
  type        = string
  description = "The target Google Cloud Platform project ID"

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{4,29}$", var.project_id))
    error_message = "The project_id must be a valid GCP project ID (5-30 chars, lowercase, digits, hyphens)."
  }
}

variable "region" {
  type        = string
  default     = "asia-east1"
  description = "GCP region where the GKE cluster is deployed"
}

variable "remote_state_bucket" {
  type        = string
  default     = "fju-miia-terraform-states"
  description = "GCS bucket storing all Terraform remote states"
}

variable "webapp_image" {
  type        = string
  description = "Full image reference for the backend (webapp) container (e.g. asia-east1-docker.pkg.dev/PROJECT/fju-miia-backend/backend:v1.0.0)"
}

variable "vault_addr" {
  type        = string
  default     = "http://10.0.1.9:8200"
  description = "Vault server address; reachable from the Terraform runner (CI or local via IAP tunnel)"
}

variable "google_oauth_secret_revision" {
  type        = string
  default     = "1"
  description = "Opaque revision token for the Google OAuth write-only secret; increment whenever credentials are rotated to force a kubernetes_secret update"
}

variable "frontend_image" {
  type        = string
  description = "Full image reference for the frontend container (e.g. asia-east1-docker.pkg.dev/PROJECT/fju-miia-frontend/frontend:v1.0.0)"
}
