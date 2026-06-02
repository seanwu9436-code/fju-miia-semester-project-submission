
locals {
  admin_policy_rules = {
    # Auth & Mounts
    "auth/*"       = { capabilities = ["create", "read", "update", "delete", "list"] }
    "sys/auth/*"   = { capabilities = ["create", "read", "update", "delete", "list", "sudo"] }
    "sys/auth"     = { capabilities = ["read", "list"] }
    "sys/mounts/*" = { capabilities = ["create", "read", "update", "delete", "list", "sudo"] }
    "sys/mounts"   = { capabilities = ["read", "list"] }

    # PKI & Secrets
    "pki*"     = { capabilities = ["create", "read", "update", "delete", "list", "sudo"] }
    "secret/*" = { capabilities = ["create", "read", "update", "delete", "list"] }

    # Identity & Policies
    "identity/*"         = { capabilities = ["create", "read", "update", "delete", "list"] }
    "sys/policies/acl/*" = { capabilities = ["create", "update", "read", "delete", "list", "sudo"] }

    # System
    "sys/health" = { capabilities = ["read"] }
  }
}
