# Terraform Infrastructure Overview

本目錄包含本專案所有 Terraform Layer 的基礎設施宣告。各 Layer 依序部署，每層以 GCS Remote State 作為跨層資料傳遞的媒介。

## Layer Structure

| Layer | 目錄 | 說明 |
| ----- | ---- | ---- |
| 0 | `0-gcp-base` | GCP 基礎資源：VPC、KMS、Service Account、IAM、Artifact Registry、WIF（CI/CD） |
| 1 | `1-gcp-vault` | Vault GCE VM、防火牆、Persistent Disk |
| 2 | `2-gcp-database` | Cloud SQL PostgreSQL |
| 3 | `3-gcp-vault-bstrp` | Vault Bootstrap：Auth Backend、Policy、AppRole |
| 4 | `4-gcp-vault-pki` | Vault PKI 憑證引擎 |
| 5 | `5-gcp-ngrok` | Ngrok GCE VM：LINE Bot Webhook Tunnel |
| 6 | `6-gcp-gke` | GKE Autopilot Cluster、Workload Identity |
| 7 | `7-k8s-backend` | Kubernetes Manifests：Namespace、Deployment、Service、Ingress |

---

## Developer Access to Vault

### Overview

開發者需要存取 Vault 取得憑證與 Secret，但 Vault 是獨立系統，不直接認識 GCP 帳號。GCP Auth 的核心思想是讓 Vault 信任 GCP IAM 作為身份來源，開發者不需要額外的帳密，用 GCP 身份就能換到 Vault Token。

```mermaid
flowchart LR
    A[開發者 GCP 身份] -->|信任鏈| B[Vault Token]
```

---

### How It Works (Top-Down)

#### Layer 1: Establishing the Chain of Trust

Vault 憑什麼相信「這個登入請求真的是 GCP 授權的人發的」？

答案是 **RSA 數位簽章**。GCP 的每個 Service Account 都有一對非對稱金鑰，Vault 可以拿公鑰驗證簽章，確認 JWT 真的是由 GCP 簽發的。

```mermaid
sequenceDiagram
    participant GCP as GCP（持有私鑰）
    participant Vault as Vault（持有公鑰）

    GCP ->> Vault: sign → JWT
    Vault ->> Vault: verify 這個 JWT 是真的
```

#### Layer 2: Full Login Flow

```mermaid
sequenceDiagram
    participant Dev as 開發者本機
    participant GCP as GCP IAM
    participant V as Vault Server（vault-gce-sa）

    Dev ->> V: vault login -method=gcp（帶著 SA email）
    V ->> GCP: 1. 要求 GCP 對 JWT 簽章
    GCP -->> Dev: 2. 回傳 signed JWT
    Dev ->> V: 3. 把 JWT 送給 Vault
    V ->> GCP: 4. 查詢 SA 資訊（iam.serviceAccounts.get）
    GCP -->> V: 回傳 SA 公鑰
    V ->> V: 5. 用公鑰驗證 JWT 簽章
    V ->> V: 6. 確認 SA 在 bound_service_accounts
    V ->> V: 7. 確認 project 在 bound_projects
    V -->> Dev: 8. 發放 Vault Token
```

每一步對應的 Terraform 資源：

| 步驟                               | 對應資源                                                                                                | 所在 Layer |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------- | ---------- |
| 開發者能要求 GCP 對 JWT 簽章       | `google_service_account_iam_member.developer_impersonate_app`（`roles/iam.serviceAccountTokenCreator`） | Layer 0    |
| Vault 能查詢 SA 資訊               | `google_project_iam_member.vault_sa_viewer`（`roles/iam.serviceAccountViewer`）                         | Layer 0    |
| 開發者能透過 IAP 隧道連到 Vault VM | `google_project_iam_member.developer_iap_tunnel`（`roles/iap.tunnelResourceAccessor`）                  | Layer 0    |
| Vault 知道哪些 SA 允許登入         | `vault_gcp_auth_backend_role.developer`（`bound_service_accounts`）                                     | Layer 3    |
| 登入後拿到哪些 Vault 權限          | `vault_policy.developer`（`developer-policy`）                                                          | Layer 3    |

#### Layer 3: The Role of `serviceAccountTokenCreator`

這是整個機制的關鍵。正常情況下，只有 SA 自己（或持有 key file 的人）才能用私鑰簽章 JWT。`roles/iam.serviceAccountTokenCreator` 讓開發者可以「代替」一個 SA 去簽章，不需要拿到它的私鑰：

```mermaid
sequenceDiagram
    participant Dev as 開發者
    participant GCP as GCP IAM
    participant SA as app-runtime-sa（私鑰留在 GCP）

    Dev ->> GCP: 請用 app-runtime-sa 的私鑰幫我簽這份 JWT
    GCP ->> GCP: 驗證開發者有 roles/iam.serviceAccountTokenCreator
    GCP ->> SA: 以 SA 私鑰簽章
    SA -->> Dev: 回傳 signed JWT（私鑰從未離開 GCP）
```

私鑰從未離開 GCP，開發者只是借用了簽章能力，因此整個流程**不需要任何 SA key file**。

#### Layer 4: Vault JWT Verification

Vault GCP Auth Backend 收到 JWT 後依序執行：

```mermaid
flowchart LR
    A[收到 JWT] --> B[解碼 JWT header，找到簽章用的 SA]
    B --> C[呼叫 GCP IAM API 取得 SA 公鑰\n需要 vault-gce-sa 有 roles/iam.serviceAccountViewer]
    C --> D{用公鑰驗證 JWT 簽章是否有效？}
    D -- 無效 --> X[拒絕登入]
    D -- 有效 --> E{claims 是否符合 bound 條件？\nbound_projects / bound_service_accounts}
    E -- 不符合 --> X
    E -- 符合 --> F[發放帶有 developer-policy 的 Vault Token\nTTL 1h]
```

#### Architecture Overview

```mermaid
flowchart LR
    subgraph GCP["GCP IAM"]
        Dev["開發者帳號\n&lt;DEVELOPER_EMAIL&gt;"]
        SA["app-runtime-sa\n私鑰留在 GCP 內"]
        JWT["signed JWT\nsub=app-runtime-sa\nexp=..."]

        Dev -->|roles/iam.serviceAccountTokenCreator\n借用簽章能力，私鑰不外洩| SA
        SA -->|產生| JWT
    end

    subgraph Vault["Vault"]
        Auth["GCP Auth Backend"]
        Policy["developer-policy\nsecret/* CRUD\npki/* read/list"]
        Token["Vault Token\nTTL 1h，可 renew"]

        Auth -->|驗證通過| Policy
        Policy --> Token
    end

    JWT -->|送至 Vault| Auth
    Auth -->|查詢 SA 公鑰| GCP
```

---

### Developer Onboarding

**前置條件（Admin 需完成）**：

1. 將開發者 Google 帳號加入 `0-gcp-base/terraform.tfvars` 的 `developer_emails` 清單
2. 依序執行 `terraform apply`：先 Layer 0，再 Layer 3

**開發者每次連線步驟**：

1. 完成 gcloud 登入（每台機器只需執行一次）：

    ```bash
    gcloud auth login --no-launch-browser
    gcloud auth application-default login --no-launch-browser
    ```

    > [!WARNING]
    > 請勿使用 `--impersonate-service-account` 旗標登入 ADC，否則後續 Terraform 操作會以 SA 身份存取 GCS state bucket 而導致 403 錯誤。

2. 打開 IAP 隧道，將 Vault port 8200 轉到本機（背景執行）：

    ```bash
    gcloud compute start-iap-tunnel <VAULT_INSTANCE_ID> 8200 \
        --local-host-port=localhost:8200 \
        --zone=asia-east1-a \
        --project=<PROJECT_ID> &
    ```

    > `<VAULT_INSTANCE_ID>` 為 GCE instance name，定義於 `1-gcp-vault/resources.tf`，可透過以下指令查詢：
    >
    > ```bash
    > gcloud compute instances list --project=<PROJECT_ID>
    > ```

3. 設定 Vault 位址並用 GCP 身份登入：

    ```bash
    export VAULT_ADDR=http://localhost:8200

    vault login -method=gcp \
        role=developer-role \
        service_account=app-runtime-sa@<PROJECT_ID>.iam.gserviceaccount.com
    ```

4. 登入成功後 Vault Token 會自動儲存，有效期 1 小時。到期後重新執行步驟 3 即可（或執行 `vault token renew` 延長）。
