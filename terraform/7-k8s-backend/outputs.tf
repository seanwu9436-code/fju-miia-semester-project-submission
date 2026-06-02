
output "ingress_ip" {
  value       = try(kubernetes_ingress_v1.webapp.status[0].load_balancer[0].ingress[0].ip, "pending")
  description = "External IP of the GKE L7 Load Balancer; set this as the A record in Cloudflare"
}

output "managed_certificate_status" {
  value       = "Run: kubectl get managedcertificate webapp-cert -n webapp"
  description = "Command to check Google-managed TLS cert provisioning status"
}
