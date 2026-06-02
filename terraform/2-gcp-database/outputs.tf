
output "db_instance_name" {
  value       = google_sql_database_instance.postgres.name
  description = "The defined resource name of the Cloud SQL instance"
}

output "db_connection_name" {
  value       = google_sql_database_instance.postgres.connection_name
  description = "The fully qualified connection name (PROJECT:REGION:INSTANCE) for proxy/IAM connections"
}

output "db_public_ip" {
  value       = google_sql_database_instance.postgres.public_ip_address
  description = "The public IPv4 address assigned to the Cloud SQL instance"
}

output "db_incd_username" {
  value       = google_sql_user.incd.name
  description = "The database username for the INCD application"
}

output "db_keycloak_username" {
  value       = google_sql_user.keycloak.name
  description = "The database username for Keycloak OIDC"
}
