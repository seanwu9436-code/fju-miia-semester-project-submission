
terraform {
  required_providers {
    vault = {
      source  = "hashicorp/vault"
      version = "5.5.0"
    }
  }
}

provider "vault" {
  address      = var.vault_addr
  ca_cert_file = abspath("${path.root}/../../vault/tls/ca.pem")

  auth_login {
    path = "auth/approle/login"
    parameters = {
      role_id   = local.state.vault_cred.role_id
      secret_id = local.state.vault_cred.secret_id
    }
  }
  skip_child_token = true
}