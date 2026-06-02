
# 1. Read Base Foundation Layer Remote State
data "terraform_remote_state" "base" {
  backend = "gcs"

  config = {
    bucket = "fju-miia-terraform-states"
    prefix = "terraform/state/gcp-base"
  }
}

# 2. Zonal Persistent SSD Disk for Vault Storage
resource "google_compute_disk" "vault_data" {
  name = "fju-miia-vault-data-disk"
  type = "pd-ssd"
  zone = "${var.region}-a"
  size = var.disk_size_gb
}

# 3. Vault Private GCE Instance (Debian 12, Zonal)
resource "google_compute_instance" "vault" {
  name         = "fju-miia-vault-vm"
  machine_type = var.machine_type
  zone         = "${var.region}-a"
  tags         = ["vault-server"]

  boot_disk {
    initialize_params {
      image = "debian-cloud/debian-12"
      size  = 10
      type  = "pd-standard"
    }
  }

  network_interface {
    subnetwork = data.terraform_remote_state.base.outputs.private_subnet_id
    # Note: No access_config block here. This guarantees NO public IP is allocated.
  }

  service_account {
    email  = data.terraform_remote_state.base.outputs.vault_service_account_email
    scopes = ["https://www.googleapis.com/auth/cloud-platform"]
  }

  # Clean deployment: startup script is loaded dynamically from an external template file
  metadata_startup_script = templatefile("${path.module}/templates/startup.sh.tftpl", {
    project_id = var.project_id
    region     = var.region
    key_ring   = data.terraform_remote_state.base.outputs.kms_key_ring_name
    crypto_key = data.terraform_remote_state.base.outputs.kms_crypto_key_name
  })

  lifecycle {
    ignore_changes = [attached_disk]
  }
}

# 4. Attach Persistent SSD to Vault VM
resource "google_compute_attached_disk" "vault" {
  instance    = google_compute_instance.vault.id
  disk        = google_compute_disk.vault_data.id
  device_name = "vault-data" # Matches the disk symlink under /dev/disk/by-id/google-vault-data
}

# 5. Ingress Firewall: Allow internal VPC components (e.g. Keycloak / Apps) to access Vault ports
resource "google_compute_firewall" "allow_vault_internal" {
  name        = "fju-miia-allow-vault-internal"
  network     = data.terraform_remote_state.base.outputs.network_name
  description = "Allow internal routing for Vault API and cluster communications from private subnets"

  allow {
    protocol = "tcp"
    ports    = ["8200", "8201"]
  }

  # Allows all hosts within the private subnets and VPC IP range (10.0.0.0/16)
  source_ranges = ["10.0.0.0/16"]
  target_tags   = ["vault-server"]
}

# 6. Ingress Firewall: Secure SSH access solely via Google Cloud IAP Tunneling
resource "google_compute_firewall" "allow_iap_ssh" {
  name        = "fju-miia-allow-iap-ssh"
  network     = data.terraform_remote_state.base.outputs.network_name
  description = "Allows SSH connection into the private VM only via Identity-Aware Proxy (IAP)"

  allow {
    protocol = "tcp"
    ports    = ["22", "8200"]
  }

  # Strict GCP IAP range
  source_ranges = ["35.235.240.0/20"]
  target_tags   = ["vault-server"]
}
