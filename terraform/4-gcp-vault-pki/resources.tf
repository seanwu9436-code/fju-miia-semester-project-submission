
# 1. Root CA
resource "vault_mount" "pki" {
  path                  = "pki"
  type                  = "pki"
  description           = "Infrastructure Root CA"
  max_lease_ttl_seconds = 315360000 # 10 Years
}

resource "vault_pki_secret_backend_root_cert" "root" {
  backend     = vault_mount.pki.path
  type        = "internal"
  common_name = "Dev Root CA"
  ttl         = "87600h" # 10 Years
}

# 2. Intermediate CA
resource "vault_mount" "pki_int" {
  path                  = "pki_int"
  type                  = "pki"
  description           = "Infrastructure Intermediate CA"
  max_lease_ttl_seconds = 157680000 # 5 Years
}

resource "vault_pki_secret_backend_intermediate_cert_request" "pki_int" {
  backend     = vault_mount.pki_int.path
  type        = "internal"
  common_name = "Dev Intermediate CA"
}

resource "vault_pki_secret_backend_root_sign_intermediate" "pki_int" {
  backend     = vault_mount.pki.path
  csr         = vault_pki_secret_backend_intermediate_cert_request.pki_int.csr
  common_name = "Dev Intermediate CA"
  ttl         = "43800h" # 5 Years
}

resource "vault_pki_secret_backend_intermediate_set_signed" "pki_int" {
  backend     = vault_mount.pki_int.path
  certificate = vault_pki_secret_backend_root_sign_intermediate.pki_int.certificate
}

# Set the imported intermediate certificate as the default issuer for pki_int.
# Required in Vault 1.11+: importing via set_signed does not automatically configure
# a default issuer, so issuing certificates would fail with "no default issuer configured".
resource "vault_pki_secret_backend_config_issuers" "pki_int" {
  backend                       = vault_mount.pki_int.path
  default                       = vault_pki_secret_backend_intermediate_set_signed.pki_int.imported_issuers[0]
  default_follows_latest_issuer = true
}

# 3. Issuing Role
resource "vault_pki_secret_backend_role" "infrastructure" {
  backend            = vault_mount.pki_int.path
  name               = "infrastructure-role"
  allowed_domains    = ["localhost", "keycloak", "incd.internal"]
  allow_subdomains   = true
  allow_ip_sans      = true
  allow_localhost    = true
  allow_any_name     = false
  allow_bare_domains = true
  enforce_hostnames  = true
  max_ttl            = 60 * 60 * 24 * 30 # 30 Days
}

# 4. Certificates
resource "vault_pki_secret_backend_cert" "keycloak" {
  backend = vault_mount.pki_int.path
  name    = vault_pki_secret_backend_role.infrastructure.name

  common_name = "keycloak"
  alt_names   = ["localhost"]
  ip_sans     = ["127.0.0.1"]
  ttl         = "720h"

  depends_on = [vault_pki_secret_backend_config_issuers.pki_int]
}

# 5. Local Files
resource "local_file" "keycloak_pem" {
  content  = vault_pki_secret_backend_cert.keycloak.certificate
  filename = abspath("${path.root}/../../keycloak/certs/keycloak.pem")
}

resource "local_file" "keycloak_key" {
  content  = vault_pki_secret_backend_cert.keycloak.private_key
  filename = abspath("${path.root}/../../keycloak/certs/keycloak-key.pem")
}

resource "local_file" "trust_bundle" {
  content  = vault_pki_secret_backend_cert.keycloak.ca_chain
  filename = abspath("${path.root}/../../keycloak/certs/trust-bundle.pem")
}
