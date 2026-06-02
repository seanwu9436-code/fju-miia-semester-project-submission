# Layer 3: AppRole & Security Policy Bootstrap Layer

這 Layer 主要負責在 GCP Vault 初始化後，進行首次管理員安全授權（Bootstrap），建立受限的 Terraform 管理員政策（ACL）並啟用 AppRole 認證機制，以避免後續日常 IaC 部署直接暴露並使用權限最大的 Initial Root Token

---

## Resource Architecture

本層級宣告並建立以下 Vault 主要安全資源：

1.  **管理員安全政策** (`vault_policy.terraform_admin`)：綁定符合最小權限原則之權限（ACL Rules），限制僅能存取 Auth、Mounts、PKI 及 Secret 引擎
2.  **AppRole 驗證模組** (`vault_auth_backend.approle`)：啟用 AppRole 連線埠
3.  **管理員 AppRole 角色** (`vault_approle_auth_backend_role.terraform_admin`)：綁定管理員政策
4.  **自動掛載 KV 引擎** (`vault_mount.secret`)：在 fresh GCP Vault 上自動掛載 KV Version 2 儲存引擎，用以保存憑證
5.  **憑證密鑰保存** (`vault_kv_secret_v2.terraform_bootstrap_creds`)：安全保存 AppRole 的 `role_id` 與 `secret_id` 作為後續機器自動化連線的 robot account

## Deployment

> [!IMPORTANT]
> **防火牆前置條件（Port `8200` 開放）**：
> 在開啟 IAP 隧道前要先確保 GCP VPC 防火牆規則（於 `1-gcp-vault` 層級中定義的 `allow_iap_ssh`）**已經允許 Port `8200`** 從 Google IAP 專屬網段（`35.235.240.0/20`）連入 Vault VM；若防火牆沒有允許 `8200`，啟動隧道時將會噴出 `Error while connecting [4003: 'failed to connect to backend']` 錯誤

1. 在獨立終端機視窗執行以下指令啟動 GCP IAP 連接埠轉發隧道

    ```bash
    gcloud compute start-iap-tunnel fju-miia-vault-vm 8200 \
        --local-host-port=localhost:8200 \
        --zone=asia-east1-a \
        --project="YOUR_GCP_PROJECT_ID"
    ```

2. 在執行 Terraform 的終端機視窗中設定本地環境變數

    ```bash
    export VAULT_ADDR="http://127.0.0.1:8200"
    export VAULT_TOKEN="YOUR_GCP_VAULT_INITIAL_ROOT_TOKEN"
    ```

3. 進行佈署

    ```bash
    terraform init -upgrade
    terraform validate
    terraform apply -auto-approve
    ```

    部署完成後，會輸出 `role_id` 與 `secret_id`，並同步安全儲存於 Vault 內部的 `secret/data/terraform/bootstrap` 路徑中

---

## FAQ

### Q: Initial Root Token 如何從 GCP 上看到？

1. **GCP 主控制台「無法」直接看到 Initial Root Token**。因為 Vault 是一套獨立運行的第三方軟體，而 Root Token 是在 GCE VM 內部執行 `vault operator init` 時，於記憶體中動態生成並直接輸出到 SSH 終端機畫面中。Google Cloud 平台不具備（也不應具備）讀取 VM 內安全記憶體與機敏輸出的權限

2. 若 Root Token 遺失，如何利用 Recovery Key 重新生成？

    在有設定 **GCP KMS Auto-Unseal** 的 cloud native 機制，在初始化時就已經有 **`Recovery Key`**。因此若 Root Token 遺失或失效就可以直接透過以下標準復原程序在數秒內重新取得 Root Token：
    1. 登入 GCE VM

        ```bash
        gcloud compute ssh fju-miia-vault-vm \
            --zone=asia-east1-a \
            --tunnel-through-iap
        ```

    2. 宣告本地端點並發起 Token 重建請求

        ```bash
        export VAULT_ADDR="http://127.0.0.1:8200"
        vault operator generate-root -init
        ```

        **需要複製這指令產生的 _`OTP`_ 與 _`Nonce`_ 等資訊**

    3. 輸入 Recovery Key 進行身分驗證

        ```bash
        vault operator generate-root
        ```

        - 依照提示輸入 **`Recovery Key`** (例如：`qAs...sU=`)
        - 輸入步驟 B 產生的 **`Nonce`**
        - 系統完成後會輸出一段加密的 **`Encoded Payload`**

    4. 解密取得全新 Root Token

        ```bash
        vault operator generate-root \
            -decode="Encoded_Payload_in_step_c" \
            -otp="OTP_in_step_b"
        ```

        終端機會直接輸出全新的 `Initial Root Token`
