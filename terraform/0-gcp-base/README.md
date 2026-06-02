# Deploy GCP Foundation Infrastructure

本目錄包含本專案在 Google Cloud Platform (GCP) 上的底層 infra 宣告，主要是在建立安全的網路邊界、KMS 加密資源，以及專屬的 IAM 服務帳戶等相關內容

## Resource Architecture

這個 Layer 主要是設定以下內容：

1.  **VPC Network and Subnets**：GCP 的預設網路（Default VPC）為了方便開發者快速上手，其預設的防火牆規則較為寬鬆（例如允許外部存取某些通訊埠）。直接使用會暴露不必要的攻擊面。自建 VPC 如 `fju-miia-vpc` 代表要採取 **預設全阻斷（Default Deny）** 的策略，所有進出流量都必須明確宣告才能通過先設定。這樣會包含
    - **Private: `fju-miia-private-subnet = 10.0.1.0/24`** Vault 本身和其 Raft 資料庫不需要被網際網路上的任何人直接連線，所以可以放在私有 subnet 中
    - **Public: `fju-miia-public-subnet = 10.0.2.0/24`** 即便沒有公開 IP，Vault 在運作時仍需要呼叫 GCP 的 KMS 服務進行加解密。所以開啟 _私有 Google 存取（Private Google Access）」_ 後，這段呼叫流量會直接在 Google 的機房內部骨幹網路完成傳輸，完全不經過公開網際網路

2.  **Cloud Router & NAT**：Private subnet 的機器雖然安全，但還是會有下載系統安全性更新（如 `apt-get`）或下載 HashiCorp 官方套件的需求。如果直接給機器配發公開 IP 來上網，就會打破防禦邊界。透過 Cloud NAT，可以做到單向出網（Egress-only）：允許內部機器主動向外發起連線去下載更新，但外部網路的任何流量都絕對無法主動穿透 NAT 連入內部機器。因此設定 `fju-miia-router` 與 `fju-miia-nat` 作為 **單向出網轉換網關**

3.  **Cloud Key Management System (KMS)**：Vault 為了安全起見，在重啟或故障轉移時會處於加密鎖定狀態（Sealed）。早期的做法會需要多位管理員在場，分別輸入各自保管的金鑰片段才能解鎖（Unseal），這在自動化維運（如雲端機器自動重啟）的場景下會造成服務中斷，且人工經手金鑰也存在外洩風險。因此要在 KMS 中設定 `vault-keyring` 保管 `vault-unseal-key` 用來解鎖 Vault

4.  **IAM & Service Accounts**：通常執行後端應用程式（Keyclock 或 App）的 VM，本身不需要具備操作底層 KMS 的權限。如果將所有服務混用同一個帳戶，一旦後端應用程式因為程式碼漏洞（例如 SQL Injection 或遠端代碼執行）被駭客攻破，駭客就會立刻繼承該帳戶的所有權限，進而控制整個 KMS 金鑰環。將應用程式執行階段（Runtime）與金鑰管理階段（Vault）的服務帳戶完全抽離，並對 vault-gce-sa 嚴格限制僅能進行特定金鑰的加解密，能確保即使前端應用層失守，核心的金鑰防線依然完好。在這案例中捨定
    - `vault-gce-sa` 為 Vault 專屬的 GCE 服務帳戶，綁定該 VM 僅需的 KMS 加解密（`roles/cloudkms.cryptoKeyEncrypterDecrypter`）與查閱 metadata（`roles/cloudkms.viewer`）的權限
    - `app-runtime-sa` 為 Keycloak 與後端應用程式執行階段之服務帳戶

---

## Deployment and Initialization

1. 在 Host 機上安裝 gcloud CLI

    ```bash
    sudo tee /etc/yum.repos.d/google-cloud-cli.repo <<EOF
    [google-cloud-cli]
    name=Google Cloud CLI
    baseurl=https://packages.cloud.google.com/yum/repos/google-cloud-cli-el8-x86_64
    enabled=1
    gpgcheck=1
    repo_gpgcheck=1
    gpgkey=https://packages.cloud.google.com/yum/doc/rpm-package-key.gpg
    EOF

    sudo dnf install -y google-cloud-cli
    ```

2. 執行以下指令完成登入（`--no-launch-browser` 適用於 WSL2 / 無 GUI 環境，手動將產生的 URL 貼到瀏覽器）：

    ```bash
    gcloud auth login --no-launch-browser
    gcloud auth application-default login --no-launch-browser
    ```

3. 在這目錄建立 `terraform.tfvars` 檔案，填入必要變數，這檔案不會提交到 `git` 上面

    ```hcl
    project_id = "YOUR_GCP_PROJECT_ID"
    developer_emails = [
      "developer1@example.com",
      "developer2@example.com",
    ]
    ```

    可以參考 `terraform.tfvars.example`

4. 接下來開發者都需要執行以下登入取得 GCP 身份

    ```bash
    gcloud auth application-default login
    ```

    隨後根據 OAuth 流程完成登入

5. `fju-miia-terraform-states` 與 `fju-miia-sql-file` 這兩個 GCS Bucket 是手動建立的 bootstrap 資源，需要先 import 才受 Terraform 管理：

    > [!WARNING]
    > 以下 import 指令已完成執行，只是進行紀錄，切勿重複執行以免狀態混亂

    ```bash
    terraform import google_storage_bucket.terraform_states fju-miia-terraform-states
    terraform import google_storage_bucket.sql_files fju-miia-sql-file
    ```

    如果 GCP 上面還沒有建立這資源，那就不需要進行 import

6. 依序執行以下指令以完成底層基礎設施之部署：

    ```bash
    terraform init -upgrade
    terraform plan
    terraform apply -auto-approve
    ```

## Terraform Outputs

部署完成後，會拋出以下輸出供 L1 (`1-gcp-vault`) 與後續層級動態讀取

- `network_name`：VPC 網路名稱
- `private_subnet_id`：Proivate subnet 的資源識別碼
- `vault_service_account_email`：Vault 服務帳戶的電子郵件
- `kms_key_ring_name`：KMS 金鑰環短名稱
- `kms_crypto_key_name`：KMS 對稱金鑰短名稱
- `terraform_states_bucket_name`：Terraform remote state 用的 GCS Bucket 名稱
- `sql_files_bucket_name`：Cloud SQL schema import 用的 GCS Bucket 名稱
- `app_service_account_email`：應用程式執行階段服務帳戶的電子郵件

---

## Cloud SQL Connection on Local Podman

本機透過 `cloud-sql-proxy` 容器連線 GCP Cloud SQL，且這個 Layer 已經針對開發者設定 `roles/iam.serviceAccountTokenCreator`，可以直接用 `app-runtime-sa` 的身份取得 token，不需要 SA key

**首次設定**（每台開發機器只需執行一次）：

1. 以個人帳號登入 ADC（若尚未登入）：

    ```bash
    gcloud auth application-default login
    ```

    > [!WARNING]
    > 請勿使用 `--impersonate-service-account` 旗標登入 ADC。
    > 一旦 ADC 被設為 SA 模擬身份，後續所有 Terraform 操作都會以 `app-runtime-sa` 身份存取 GCS state bucket，導致 403 權限錯誤。
    > 若 ADC 已被覆蓋，請重新執行上方指令還原。

2. 建立 Podman Secret（讓 `cloud-sql-proxy` 容器讀取 credentials）：

    ```bash
    podman secret create gcp-adc ~/.config/gcloud/application_default_credentials.json
    ```

3. 啟動服務時，透過環境變數指定 SA 模擬，**不影響 ADC 全域設定**：

    ```bash
    CLOUDSDK_AUTH_IMPERSONATE_SERVICE_ACCOUNT=app-runtime-sa@<PROJECT_ID>.iam.gserviceaccount.com \
        podman compose up
    ```

    > 環境變數只在當前 shell session 生效，不會覆蓋 `~/.config/gcloud/application_default_credentials.json`

完成後 `cloud-sql-proxy` 會自動啟動並將 `cloud-sql-proxy:5432` 轉接至 Cloud SQL
