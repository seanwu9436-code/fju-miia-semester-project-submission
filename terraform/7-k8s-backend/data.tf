
ephemeral "vault_kv_secret_v2" "line" {
  mount = "secret"
  name  = "app/line"
}

ephemeral "vault_kv_secret_v2" "gemini" {
  mount = "secret"
  name  = "app/gemini"
}

ephemeral "vault_kv_secret_v2" "postgres" {
  mount = "secret"
  name  = "app/postgres"
}

ephemeral "vault_kv_secret_v2" "google" {
  mount = "secret"
  name  = "app/google"
}

ephemeral "vault_kv_secret_v2" "backend" {
  mount = "secret"
  name  = "backend"
}

data "terraform_remote_state" "base" {
  backend = "gcs"
  config = {
    bucket = var.remote_state_bucket
    prefix = "terraform/state/gcp-base"
  }
}

data "terraform_remote_state" "database" {
  backend = "gcs"
  config = {
    bucket = var.remote_state_bucket
    prefix = "terraform/state/gcp-database"
  }
}
