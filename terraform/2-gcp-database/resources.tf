
# 1. Managed Cloud SQL PostgreSQL Instance
resource "google_sql_database_instance" "postgres" {
  name             = "fju-miia-postgres"
  database_version = var.database_version
  region           = var.region

  # Set deletion protection to false for easy cleanup in development/semester environment
  deletion_protection = false

  settings {
    tier    = var.tier
    edition = "ENTERPRISE"

    ip_configuration {
      ipv4_enabled = true
      ssl_mode     = "ENCRYPTED_ONLY"

      # Keep authorized networks empty to block all direct ingress TCP traffic from the public internet.
      # Secure access is routed natively via Cloud Run Cloud SQL Connectors / Cloud SQL Auth Proxy.
    }

    backup_configuration {
      enabled = true
    }
  }
}

# 2. Provision Separated Databases inside the SQL Instance
resource "google_sql_database" "incd" {
  name     = "INCD" # Matches local Spring app's database name
  instance = google_sql_database_instance.postgres.name
}

resource "google_sql_database" "keycloak" {
  name     = "keycloak" # Matches Keycloak OIDC database name
  instance = google_sql_database_instance.postgres.name
}

# 3. Provision Dedicated Database Users
resource "google_sql_user" "incd" {
  name     = "postgres" # Matches Spring app's expected default connection username
  instance = google_sql_database_instance.postgres.name
  password = var.db_password_incd
}

resource "google_sql_user" "keycloak" {
  name     = "keycloak" # Matches Keycloak's connection username
  instance = google_sql_database_instance.postgres.name
  password = var.db_password_keycloak
}
