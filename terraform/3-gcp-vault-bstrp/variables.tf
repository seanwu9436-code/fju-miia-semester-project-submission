
variable "vault_addr" {
  type        = string
  default     = "http://127.0.0.1:8200"
  description = "The address of the Vault server"
}

variable "region" {
  type        = string
  default     = "asia-east1"
  description = "The primary GCP region, used to derive zone bindings for Vault GCE auth roles"

  validation {
    condition     = can(regex("^[a-z]{2,}-[a-z]{4,}[0-9]$", var.region))
    error_message = "The region value must be a valid GCP region format (e.g., asia-east1)."
  }
}

variable "project_id" {
  type        = string
  description = "The target Google Cloud Platform project ID"

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{4,29}$", var.project_id))
    error_message = "The project_id must be a valid GCP project ID (5-30 chars, lowercase, digits, hyphens)."
  }
}
