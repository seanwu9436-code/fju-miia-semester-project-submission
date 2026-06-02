
# 1. Read Remote States
data "terraform_remote_state" "base" {
  backend = "gcs"

  config = {
    bucket = "fju-miia-terraform-states"
    prefix = "terraform/state/gcp-base"
  }
}

data "terraform_remote_state" "vault" {
  backend = "gcs"

  config = {
    bucket = "fju-miia-terraform-states"
    prefix = "terraform/state/gcp-vault"
  }
}

# 2. Ngrok GCE Instance
# Placed in Layer 5 (after Layer 3 vault-bstrp) because the startup script
# requires the ngrok-gce-role Vault auth role to exist before first boot.
resource "google_compute_instance" "ngrok" {
  name         = "fju-miia-ngrok-vm"
  machine_type = var.machine_type
  zone         = "${var.region}-a"
  tags         = ["ngrok-server"]

  boot_disk {
    initialize_params {
      image = "debian-cloud/debian-12"
      size  = 20
      type  = "pd-standard"
    }
  }

  # Private subnet only — Cloud NAT handles outbound egress to ngrok.io
  network_interface {
    subnetwork = data.terraform_remote_state.base.outputs.private_subnet_id
  }

  service_account {
    email  = data.terraform_remote_state.base.outputs.app_service_account_email
    scopes = ["https://www.googleapis.com/auth/cloud-platform"]
  }

  metadata_startup_script = templatefile("${path.module}/templates/ngrok-startup.sh.tftpl", {
    vault_addr = data.terraform_remote_state.vault.outputs.vault_private_ip
  })
}

# 3. Ingress Firewall: IAP SSH access for operators
resource "google_compute_firewall" "allow_iap_ssh_ngrok" {
  name        = "fju-miia-allow-iap-ssh-ngrok"
  network     = data.terraform_remote_state.base.outputs.network_name
  description = "Allows SSH into the Ngrok VM only via Identity-Aware Proxy (IAP)"

  allow {
    protocol = "tcp"
    ports    = ["22"]
  }

  source_ranges = ["35.235.240.0/20"]
  target_tags   = ["ngrok-server"]
}
