
output "ngrok_instance_name" {
  value       = google_compute_instance.ngrok.name
  description = "The defined resource name of the Ngrok VM"
}

output "ngrok_private_ip" {
  value       = google_compute_instance.ngrok.network_interface[0].network_ip
  description = "The internal VPC IP address of the Ngrok VM"
}
