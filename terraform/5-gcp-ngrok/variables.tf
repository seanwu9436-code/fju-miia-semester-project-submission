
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
  description = "The primary GCP region for infrastructure deployment"

  validation {
    condition     = can(regex("^[a-z]{2,}-[a-z]{4,}[0-9]$", var.region))
    error_message = "The region value must be a valid GCP region format (e.g., asia-east1)."
  }
}

variable "machine_type" {
  type        = string
  default     = "e2-small"
  description = "The machine type for the Ngrok GCE instance (e2-small = 2 vCPU shared, 2 GB RAM)"
}
