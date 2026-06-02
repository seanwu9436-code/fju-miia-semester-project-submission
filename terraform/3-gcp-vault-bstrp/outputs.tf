
output "role_id" {
  value       = vault_approle_auth_backend_role.terraform_admin.role_id
  description = "The Role ID for terraform-admin AppRole"
}

output "secret_id" {
  value       = vault_approle_auth_backend_role_secret_id.terraform_admin.secret_id
  description = "The Secret ID for terraform-admin AppRole"
  sensitive   = true
}
