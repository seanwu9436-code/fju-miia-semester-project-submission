# Layer 1: Secrets Management Layer

本目錄包含本專案在 GCP 上的 HashiCorp Vault VM 部署宣告，採用安全隔離設計，服務無公網 IP，並透過 GCP KMS 進行雲端原生的 Vault unseal 機制

## Resource Architecture

1.  **Vault 私有虛擬機 (`fju-miia-vault-vm`)** 會佈署在 Layer 0 建立的 `private-subnet` 中

2.  在雲端環境中，虛擬機應該被視為可以隨時重建的拋棄式資源。如果將 Vault 的 Raft 儲存引擎資料直接放在虛擬機的系統硬碟中，一旦虛擬機因為作業系統安全性修補、組態變更或底層硬體故障而需要重建，所有加密檔案與系統狀態都會隨之消失。所以要獨立設定 Persistent volume disk `fju-miia-vault-data-disk` 並且套用 `on_delete = "keep"` 來儲存 Vault 的 Raft 儲存引擎資料，確保資料不會遺失

3.  外部網路無法連線只是第一步，內部網路也必須進行隔離。所以這邊只允許 VPC 內部網段（`10.0.0.0/16`）呼叫 Vault 的 API 服務（Port `8200`）與 Raft 節點同步通訊（Port `8201`）只對 VPC 內部的指定網段開放，確保只有位於同一個虛擬網路內、且受信任的應用程式（例如 Keycloak、Spring 後端服務）能夠發起請求，防止內部其他不相關的業務網路進行未授權的探測

4.  傳統維運為了維修位於私有網路的機器，通常需要對外開放 Port `22`，或是另外架設一台擁有公開 IP 的 Bastion Host 作為中轉站。但 bastion 本身就是一個容易受到外部攻擊的目標，且會增加系統維護的複雜度。在 GCP 上，管理員不需要透過公開網路的 IP 連線，而是將連線請求發送給 Google 的 IAP 閘道，由 Google 驗證管理員的雲端 IAM 權限後，再透過內部網路將 SSH 封包轉送至 Vault 虛擬機的 Port `22`

---

## Deployment and Initialization

1. 在這目錄建立 `terraform.tfvars` 檔案，填入 GCP 的 Project ID，這檔案不會提交到 `git` 上面

    ```hcl
    project_id = "YOUR_GCP_PROJECT_ID"
    ```

    可以參考 `terraform.tfvars.example`

2. 依序執行以下指令以完成底層基礎設施之部署：

    ```bash
    terraform init -upgrade
    terraform plan
    terraform apply -auto-approve
    ```

## Vault Initialization

由於虛擬機無公網 IP，必須透過 Google Cloud IAP 安全隧道進行登入與初始化：

1. 透過 IAP 安全隧道登入實例

    ```bash
    gcloud compute ssh fju-miia-vault-vm \
        --zone=asia-east1-a \
        --tunnel-through-iap \
        --project="YOUR_GCP_PROJECT_ID"
    ```

2. 檢查 Startup Script 日誌，確認硬碟掛載、套件安裝與 KMS 對接已無誤完成

    ```bash
    sudo cat /var/log/vault-startup.log
    ```

    **預期輸出紀錄** 最後應包含 `==> Vault bootstrap completed successfully!`

3. 設定 Vault 本地環境變數

    ```bash
    export VAULT_ADDR="http://127.0.0.1:8200"
    ```

4. 因為已經設定 KMS 自動解鎖，因此 **請勿使用傳統的 `-key-shares` 旗標**，必須改為宣告 **`-recovery`** 系列參數：

    ```bash
    vault operator init -recovery-shares=1 -recovery-threshold=1
    ```

    - **預期輸出**：系統會生成並顯示 **`Recovery Key 1`** 與 **`Initial Root Token`**

5. 確認自動解鎖狀態

    ```bash
    vault status
    ```

    - **預期輸出結果**：
        - `Initialized` 變為 `true`
        - `Sealed` 自動變為 `false`，因為 KMS 會自動處理
        - `Storage Type` 為 `raft`

> [!TIP]
> 請務必將這兩個值妥善備份保存於安全位置，否則將永遠無法重新取得 Root Token
