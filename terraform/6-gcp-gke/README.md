# Layer 6: GKE Cluster

本層建立 GKE Autopilot cluster，作為 backend 的生產運行環境。

## 架構決策

### Autopilot vs Standard

選擇 Autopilot：

- 不需要管理 node pool，Pod 有需求時 GCP 自動佈建節點
- 無 Pod 執行時不計算節點費用，適合間歇性使用的開發環境
- Workload Identity 預設啟用

### 網路

```mermaid
flowchart LR
    GKE["GKE Nodes\nfju-miia-gke-subnet 10.0.4.0/22\nprivate nodes，無 public IP"]
    NAT["Cloud NAT\nfju-miia-gke-nat"]
    Internet["Internet\nArtifact Registry / Cloud SQL API"]

    GKE -->|outbound egress| NAT
    NAT --> Internet
```

GKE master endpoint 保持 public（`enable_private_endpoint = false`），讓開發者可以直接 `kubectl`，不需要 VPN。

### Workload Identity

Pod 透過 Kubernetes ServiceAccount（KSA）→ `app-runtime-sa` 的綁定來存取 GCP 服務（Cloud SQL），不需要 key file：

```text
Pod（使用 KSA: backend/backend-sa）
    → Workload Identity
    → app-runtime-sa
    → roles/cloudsql.client（Layer 0 已授予）
```

## 前置條件

1. Layer 0 已 apply（含 `container.googleapis.com`）
2. 建立 `terraform.tfvars`：

    ```hcl
    project_id = "YOUR_GCP_PROJECT_ID"
    ```

## 部署

```bash
terraform init -upgrade
terraform plan
terraform apply -auto-approve
```

## 部署後：取得 Cluster 憑證

```bash
gcloud container clusters get-credentials fju-miia-gke \
    --region=asia-east1 \
    --project=<PROJECT_ID>

kubectl get nodes
```

## Kubernetes 對應設定（Stage 2）

Layer 6 apply 完成後，k8s manifests 需要對應建立：

```yaml
# Namespace
apiVersion: v1
kind: Namespace
metadata:
    name: backend

---
# Kubernetes ServiceAccount（需要 annotation 才能觸發 Workload Identity）
apiVersion: v1
kind: ServiceAccount
metadata:
    name: backend-sa
    namespace: backend
    annotations:
        iam.gke.io/gcp-service-account: app-runtime-sa@<PROJECT_ID>.iam.gserviceaccount.com
```
