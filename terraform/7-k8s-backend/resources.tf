
# 1. Namespace
resource "kubernetes_namespace" "webapp" {
  metadata {
    name = "webapp"
  }
}

# 2. Kubernetes ServiceAccount
# Annotation links this KSA to app-runtime-sa via Workload Identity (IAM binding in Layer 6).
resource "kubernetes_service_account" "webapp" {
  metadata {
    name      = "backend-sa"
    namespace = kubernetes_namespace.webapp.metadata[0].name
    annotations = {
      "iam.gke.io/gcp-service-account" = data.terraform_remote_state.base.outputs.app_service_account_email
    }
  }
}

# 3. ConfigMap: non-sensitive runtime config
resource "kubernetes_config_map" "webapp" {
  metadata {
    name      = "backend-config"
    namespace = kubernetes_namespace.webapp.metadata[0].name
  }

  data = {
    # Cloud SQL Auth Proxy sidecar listens on localhost:5432
    SPRING_DATASOURCE_URL                          = "jdbc:postgresql://127.0.0.1:5432/INCD"
    SPRING_DATASOURCE_USERNAME                     = data.terraform_remote_state.database.outputs.db_incd_username
    SPRING_JPA_PROPERTIES_HIBERNATE_JDBC_TIME_ZONE = "Asia/Taipei"
    SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE          = "2"
    SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE     = "5"
  }
}

# 4. Secret: sensitive credentials pulled directly from Vault
resource "kubernetes_secret" "webapp" {
  metadata {
    name      = "backend-secrets"
    namespace = kubernetes_namespace.webapp.metadata[0].name
  }

  # All secrets use write-only attributes — values are never stored in
  # Terraform state.  Bump secret_revision in terraform.tfvars whenever
  # any credential is rotated to force a kubernetes_secret update.
  data_wo = {
    SPRING_DATASOURCE_PASSWORD = ephemeral.vault_kv_secret_v2.postgres.data["password"]
    LINE_CHANNEL_TOKEN         = ephemeral.vault_kv_secret_v2.line.data["channel_token"]
    LINE_CHANNEL_SECRET        = ephemeral.vault_kv_secret_v2.line.data["channel_secret"]
    GEMINI_API_KEY             = ephemeral.vault_kv_secret_v2.gemini.data["api_key"]
    GOOGLE_CLIENT_ID           = ephemeral.vault_kv_secret_v2.google.data["client_id"]
    GOOGLE_CLIENT_SECRET       = ephemeral.vault_kv_secret_v2.google.data["client_secret"]
    APP_JWT_SECRET             = ephemeral.vault_kv_secret_v2.backend.data["app.jwt.secret"]
  }
  data_wo_revision = var.google_oauth_secret_revision
}

# 5. Deployment
resource "kubernetes_deployment" "backend" {
  metadata {
    name      = "backend"
    namespace = kubernetes_namespace.webapp.metadata[0].name
    labels = {
      app = "backend"
    }
  }

  # GKE Autopilot mutates annotations, adds ephemeral-storage to resources,
  # injects security_context and tolerations.  Ignoring these prevents Terraform
  # from reverting Autopilot's adjustments on every apply.
  lifecycle {
    ignore_changes = [
      metadata[0].annotations,
      spec[0].template[0].spec[0].security_context,
      spec[0].template[0].spec[0].toleration,
      spec[0].template[0].spec[0].container[0].image,
      spec[0].template[0].spec[0].container[0].security_context,
      spec[0].template[0].spec[0].container[0].resources[0].limits["ephemeral-storage"],
      spec[0].template[0].spec[0].container[0].resources[0].requests["ephemeral-storage"],
      spec[0].template[0].spec[0].container[1].security_context,
      spec[0].template[0].spec[0].container[1].resources[0].limits["ephemeral-storage"],
      spec[0].template[0].spec[0].container[1].resources[0].requests["ephemeral-storage"],
    ]
  }

  spec {
    replicas = 1

    selector {
      match_labels = {
        app = "backend"
      }
    }

    template {
      metadata {
        labels = {
          app = "backend"
        }
      }

      spec {
        service_account_name = kubernetes_service_account.webapp.metadata[0].name

        # App container
        container {
          name  = "backend"
          image = var.webapp_image

          # Override wait-for-it entrypoint used in docker-compose;
          # Cloud SQL proxy readiness is handled by HikariCP retry + readiness probe.
          command = ["java", "-jar", "app.jar"]

          port {
            container_port = 8080
            protocol       = "TCP"
          }

          env_from {
            config_map_ref {
              name = kubernetes_config_map.webapp.metadata[0].name
            }
          }

          env_from {
            secret_ref {
              name = kubernetes_secret.webapp.metadata[0].name
            }
          }

          resources {
            requests = {
              cpu    = "500m"
              memory = "512Mi"
            }
            limits = {
              cpu    = "1000m"
              memory = "1Gi"
            }
          }

          readiness_probe {
            http_get {
              path = "/actuator/health/readiness"
              port = 8080
            }
            initial_delay_seconds = 30
            period_seconds        = 10
            failure_threshold     = 3
          }

          liveness_probe {
            http_get {
              path = "/actuator/health/liveness"
              port = 8080
            }
            initial_delay_seconds = 60
            period_seconds        = 30
            failure_threshold     = 3
          }
        }

        # Cloud SQL Auth Proxy sidecar
        # Uses Workload Identity; no key file needed.
        container {
          name  = "cloud-sql-proxy"
          image = "gcr.io/cloud-sql-connectors/cloud-sql-proxy:2.14.1"

          args = [
            "--structured-logs",
            "--port=5432",
            data.terraform_remote_state.database.outputs.db_connection_name,
          ]

          resources {
            requests = {
              cpu    = "250m"
              memory = "256Mi"
            }
            limits = {
              cpu    = "500m"
              memory = "512Mi"
            }
          }

          security_context {
            run_as_non_root = true
          }
        }
      }
    }
  }
}

# 6. Service (NodePort required by GKE Ingress, LoadBalancer for GCE VM internal access)
resource "kubernetes_service" "backend" {
  metadata {
    name      = "backend-svc"
    namespace = kubernetes_namespace.webapp.metadata[0].name
    annotations = {
      "cloud.google.com/neg"                = jsonencode({ ingress = true })
      "cloud.google.com/load-balancer-type" = "Internal"
    }
  }

  lifecycle {
    ignore_changes = [metadata[0].annotations["cloud.google.com/neg-status"]]
  }

  spec {
    type = "LoadBalancer"
    selector = {
      app = "backend"
    }
    port {
      port        = 8080
      target_port = 8080
      protocol    = "TCP"
    }
  }
}

# 7. Google-managed TLS certificate
# Provisioned only after DNS A record points to the Ingress external IP (Stage 3).
# 7. Google-managed TLS certificates — both domains on the same LB
resource "kubernetes_manifest" "managed_certificate" {
  manifest = {
    apiVersion = "networking.gke.io/v1"
    kind       = "ManagedCertificate"
    metadata = {
      name      = "webapp-cert"
      namespace = kubernetes_namespace.webapp.metadata[0].name
    }
    spec = {
      domains = ["api.homelab-infra.dev"]
    }
  }
}

resource "kubernetes_manifest" "frontend_managed_certificate" {
  manifest = {
    apiVersion = "networking.gke.io/v1"
    kind       = "ManagedCertificate"
    metadata = {
      name      = "frontend-cert"
      namespace = kubernetes_namespace.webapp.metadata[0].name
    }
    spec = {
      domains = ["app.homelab-infra.dev"]
    }
  }
}

# 8. Ingress — single GCE LB shared by backend and frontend
# Both ManagedCertificates are in the same (backend) namespace as the Ingress.
resource "kubernetes_ingress_v1" "webapp" {
  metadata {
    name      = "backend-ingress"
    namespace = kubernetes_namespace.webapp.metadata[0].name
    annotations = {
      "kubernetes.io/ingress.class"            = "gce"
      "networking.gke.io/managed-certificates" = "webapp-cert,frontend-cert"
      "kubernetes.io/ingress.allow-http"       = "true"
    }
  }

  spec {
    ingress_class_name = "gce"

    rule {
      host = "api.homelab-infra.dev"
      http {
        path {
          path      = "/*"
          path_type = "ImplementationSpecific"
          backend {
            service {
              name = kubernetes_service.backend.metadata[0].name
              port {
                number = 8080
              }
            }
          }
        }
      }
    }

    rule {
      host = "app.homelab-infra.dev"
      http {
        path {
          path      = "/*"
          path_type = "ImplementationSpecific"
          backend {
            service {
              name = kubernetes_service.frontend.metadata[0].name
              port {
                number = 80
              }
            }
          }
        }
      }
    }
  }
}

# ── Frontend ──────────────────────────────────────────────────────────────────
# Frontend resources live in the backend namespace so the shared Ingress can
# reference the service without cross-namespace restrictions.

# 9. Frontend Deployment
resource "kubernetes_deployment" "frontend" {
  metadata {
    name      = "frontend"
    namespace = kubernetes_namespace.webapp.metadata[0].name
    labels    = { app = "frontend" }
  }

  lifecycle {
    ignore_changes = [
      metadata[0].annotations,
      spec[0].template[0].spec[0].security_context,
      spec[0].template[0].spec[0].toleration,
      spec[0].template[0].spec[0].container[0].image,
      spec[0].template[0].spec[0].container[0].security_context,
      spec[0].template[0].spec[0].container[0].resources[0].limits["ephemeral-storage"],
      spec[0].template[0].spec[0].container[0].resources[0].requests["ephemeral-storage"],
    ]
  }

  spec {
    replicas = 1

    selector {
      match_labels = { app = "frontend" }
    }

    template {
      metadata {
        labels = { app = "frontend" }
      }

      spec {
        container {
          name  = "frontend"
          image = var.frontend_image

          port {
            container_port = 80
          }

          readiness_probe {
            http_get {
              path = "/"
              port = 80
            }
            initial_delay_seconds = 5
            period_seconds        = 10
          }

          liveness_probe {
            http_get {
              path = "/"
              port = 80
            }
            initial_delay_seconds = 10
            period_seconds        = 30
          }
        }
      }
    }
  }
}

# 10. Frontend Service
resource "kubernetes_service" "frontend" {
  metadata {
    name      = "frontend-svc"
    namespace = kubernetes_namespace.webapp.metadata[0].name
    annotations = {
      "cloud.google.com/neg" = jsonencode({ ingress = true })
    }
  }

  lifecycle {
    ignore_changes = [metadata[0].annotations["cloud.google.com/neg-status"]]
  }

  spec {
    selector = { app = "frontend" }
    type     = "NodePort"

    port {
      port        = 80
      target_port = 80
      protocol    = "TCP"
    }
  }
}
