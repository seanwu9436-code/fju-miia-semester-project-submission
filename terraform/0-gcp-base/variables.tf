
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

variable "vpc_cidr" {
  type        = string
  default     = "10.0.0.0/16"
  description = "The CIDR block for the custom VPC network"

  validation {
    condition     = can(cidrsubnet(var.vpc_cidr, 8, 0))
    error_message = "The vpc_cidr must be a valid IPv4 CIDR block of size /16 or larger."
  }
}

variable "developer_emails" {
  type        = list(string)
  description = "Google account emails of developers who need IAP SSH tunnel access to infra VMs (e.g. Vault)"
  default     = []

  validation {
    condition = alltrue([
      for email in var.developer_emails :
      can(regex("^[^@]+@[^@]+\\.[^@]+$", email))
    ])
    error_message = "All developer_emails must be valid email addresses."
  }
}

variable "github_repo" {
  type        = string
  description = "GitHub repository in 'owner/repo' format for WIF attribute binding (e.g. 'Yuuu819/fju-miia-semester-project')"

  validation {
    condition     = can(regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$", var.github_repo))
    error_message = "github_repo must be in 'owner/repo' format."
  }
}
