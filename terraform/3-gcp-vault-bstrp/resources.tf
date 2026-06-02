
# 1. Define Terraform Administrative Policy
resource "vault_policy" "terraform_admin" {
  name = "terraform-admin-policy"
  policy = jsonencode({
    path = local.admin_policy_rules
  })
}

# 2. Enable AppRole auth backend
resource "vault_auth_backend" "approle" {
  type = "approle"
}

# 3. Create the Terraform AppRole
resource "vault_approle_auth_backend_role" "terraform_admin" {
  backend        = vault_auth_backend.approle.path
  role_name      = "terraform-admin-role"
  token_policies = [vault_policy.terraform_admin.name]
  token_ttl      = 3600
  token_max_ttl  = 14400
}

# 4. Generate Secret ID for the AppRole
resource "vault_approle_auth_backend_role_secret_id" "terraform_admin" {
  backend   = vault_auth_backend.approle.path
  role_name = vault_approle_auth_backend_role.terraform_admin.role_name
}

# 5. Enable KV-v2 secrets engine
resource "vault_mount" "secret" {
  path        = "secret"
  type        = "kv"
  options     = { version = "2" }
  description = "KV Version 2 secret engine for bootstrap credentials"
}

# 6. Store credentials in Vault KV2 for subsequent layers
resource "vault_kv_secret_v2" "terraform_bootstrap_creds" {
  mount = vault_mount.secret.path
  name  = "terraform/bootstrap"
  data_json = jsonencode({
    role_id   = vault_approle_auth_backend_role.terraform_admin.role_id
    secret_id = vault_approle_auth_backend_role_secret_id.terraform_admin.secret_id
  })
}

# 7. Enable GCP auth backend for developer access
resource "vault_auth_backend" "gcp" {
  type = "gcp"
}

# 8. Define developer policy — read/write secrets and PKI, no admin operations
resource "vault_policy" "developer" {
  name   = "developer-policy"
  policy = <<-EOT
    path "secret/*" {
      capabilities = ["create", "read", "update", "delete", "list"]
    }
    path "pki/*" {
      capabilities = ["create", "read", "update", "list"]
    }
    path "sys/health" {
      capabilities = ["read"]
    }
  EOT
}

# 9. Ngrok VM policy — read-only access to the Ngrok auth token only
resource "vault_policy" "ngrok" {
  name   = "ngrok-policy"
  policy = <<-EOT
    path "secret/data/app/ngrok" {
      capabilities = ["read"]
    }
    path "sys/health" {
      capabilities = ["read"]
    }
  EOT
}

# 10. GCP auth role for the Ngrok GCE VM (gce type — uses instance identity token)
resource "vault_gcp_auth_backend_role" "ngrok_vm" {
  backend                = vault_auth_backend.gcp.path
  role                   = "ngrok-gce-role"
  type                   = "gce"
  bound_projects         = [var.project_id]
  bound_service_accounts = ["app-runtime-sa@${var.project_id}.iam.gserviceaccount.com"]
  bound_zones            = ["${var.region}-a"]
  token_policies         = [vault_policy.ngrok.name]
  token_ttl              = 3600
  token_max_ttl          = 14400
}

# 11. GCP auth role bound to app-runtime-sa
# Developers authenticate by impersonating app-runtime-sa to generate a signed JWT
resource "vault_gcp_auth_backend_role" "developer" {
  backend                = vault_auth_backend.gcp.path
  role                   = "developer-role"
  type                   = "iam"
  bound_projects         = [var.project_id]
  bound_service_accounts = ["app-runtime-sa@${var.project_id}.iam.gserviceaccount.com"]
  token_policies         = [vault_policy.developer.name]
  token_ttl              = 60 * 60
  token_max_ttl          = 60 * 60 * 4
}
