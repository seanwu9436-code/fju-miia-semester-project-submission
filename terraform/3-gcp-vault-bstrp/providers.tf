
terraform {
  backend "gcs" {
    bucket = "fju-miia-terraform-states"
    prefix = "terraform/state/gcp-vault-bstrp"
  }
  required_version = ">= 1.8.0"
  required_providers {
    vault = {
      source  = "hashicorp/vault"
      version = "5.5.0"
    }
  }
}

provider "vault" {
  address          = var.vault_addr
  skip_child_token = true
}
