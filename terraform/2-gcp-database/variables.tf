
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
  description = "The primary GCP region for database deployment"

  validation {
    condition     = can(regex("^[a-z]{2,}-[a-z]{4,}[0-9]$", var.region))
    error_message = "The region value must be a valid GCP region format (e.g., asia-east1)."
  }
}

variable "database_version" {
  type        = string
  default     = "POSTGRES_18"
  description = "The database engine version for Cloud SQL"
}

variable "tier" {
  type        = string
  default     = "db-f1-micro"
  description = "The machine tier for the Cloud SQL PostgreSQL instance"
}

variable "db_password_incd" {
  type        = string
  sensitive   = true
  description = "The password for the INCD spring backend database user"
}

variable "db_password_keycloak" {
  type        = string
  sensitive   = true
  description = "The password for the Keycloak OIDC database user"
}
