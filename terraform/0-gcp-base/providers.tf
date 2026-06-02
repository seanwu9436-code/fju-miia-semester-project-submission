
terraform {
  backend "gcs" {
    bucket = "fju-miia-terraform-states"
    prefix = "terraform/state/gcp-base"
  }
  required_version = ">= 1.8.0"
  required_providers {
    google = {
      source  = "hashicorp/google"
      version = "~> 7.32.0"
    }
    time = {
      source  = "hashicorp/time"
      version = "~> 0.11.0"
    }
  }
}

provider "google" {
  project = var.project_id
  region  = var.region
}
