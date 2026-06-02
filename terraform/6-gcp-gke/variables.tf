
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
  description = "The primary GCP region for GKE deployment"

  validation {
    condition     = can(regex("^[a-z]{2,}-[a-z]{4,}[0-9]$", var.region))
    error_message = "The region value must be a valid GCP region format (e.g., asia-east1)."
  }
}

variable "app_namespace" {
  type        = string
  default     = "webapp"
  description = "Kubernetes namespace for the backend workloads; used to scope the Workload Identity binding"
}

variable "app_ksa_name" {
  type        = string
  default     = "backend-sa"
  description = "Kubernetes ServiceAccount name inside app_namespace that will be bound to app-runtime-sa via Workload Identity"
}

variable "remote_state_bucket" {
  type        = string
  default     = "fju-miia-terraform-states"
  description = "GCS bucket name storing all Terraform remote states"
}

variable "deletion_protection" {
  type        = bool
  default     = true
  description = "Enable deletion protection on the GKE cluster; set to false only in development"
}

variable "admin_ipv4_cidr_blocks" {
  type = list(object({
    cidr_block   = string
    display_name = string
  }))
  default     = []
  description = "Authorized IPv4 CIDR blocks for GKE master endpoint access; empty list means unrestricted"
}
