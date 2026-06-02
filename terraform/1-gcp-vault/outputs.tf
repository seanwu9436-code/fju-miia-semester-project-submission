
output "vault_instance_id" {
  value       = google_compute_instance.vault.id
  description = "The unique system-generated GCE instance ID of the Vault VM"
}

output "vault_instance_name" {
  value       = google_compute_instance.vault.name
  description = "The defined resource name of the Vault VM"
}

output "vault_private_ip" {
  value       = google_compute_instance.vault.network_interface[0].network_ip
  description = "The internal VPC IP address assigned to the private Vault instance"
}

output "vault_api_addr" {
  value       = "http://${google_compute_instance.vault.network_interface[0].network_ip}:8200"
  description = "The complete private HTTP API address for downstream applications to connect to Vault"
}
