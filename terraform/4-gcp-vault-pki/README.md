# Layer 1 (PKI): PKI & TLS Certificates Provision Layer (1-pki)

本目錄負責在 HashiCorp Vault 中建立底層 PKI 安全憑證中心（Root CA 與 Intermediate CA），並為後續應用（Keycloak OIDC 等）簽發與分發所需的 SSL/TLS 憑證

## Resources Architecture

1.  **Root CA** (`vault_mount.pki`)：有效期 10 年
2.  **Intermediate CA** (`vault_mount.pki_int`)：有效期 5 年
3.  **憑證簽發 Role** (`vault_pki_secret_backend_role.infrastructure`)：定義憑證允許的網域（`localhost`、`keycloak` 等）與最大 TTL（30 天）
4.  **Keycloak 憑證簽發** (`vault_pki_secret_backend_cert.keycloak`)：簽發專屬 TLS 憑證
5.  **本地寫入**：自動將簽發的公鑰（`keycloak.pem`）、私鑰（`keycloak-key.pem`）及信任鏈（`trust-bundle.pem`）輸出至本地的 `/keycloak/certs/` 目錄，供後續容器直接掛載讀取

## Deployment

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

    - **預期輸出**：Terraform 會成功透過 IAP 隧道連線 GCP Vault，建立 Root/Intermediate CA
