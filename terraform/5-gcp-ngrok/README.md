# Layer 5: Ngrok VM

本層部署一台 GCE VM，負責在 GCP 私有網路內執行 Ngrok，為 LINE Bot Webhook 提供穩定的 HTTPS tunnel 入口。

## 架構

```text
LINE Platform
    │  HTTPS POST /callback
    ▼
https://<subdomain>.ngrok-free.dev   ← Ngrok Cloud
    │
    │  ngrok tunnel（持久連線）
    ▼
fju-miia-ngrok-vm（private subnet）
    │  http://localhost:8080
    ▼
Backend（Podman / GKE）
```

VM 位於私有子網路，對外流量經由 Cloud NAT 送出，不需要 Public IP。SSH 存取透過 IAP 隧道。

---

## 為何在 Layer 5

Startup script 在每次開機時會向 Vault 進行 GCE identity 認證（`ngrok-gce-role`），而這個 auth role 由 Layer 3 建立。因此本層必須在 Layer 3 apply 完成後才能部署。

```text
Layer 0 apply → app-runtime-sa 建立
Layer 1 apply → Vault VM 啟動
Layer 3 apply → ngrok-gce-role 建立
Layer 5 apply → Ngrok VM 建立 → 開機 → GCE auth → 取得 secrets → Ngrok 啟動
```

---

## 開機流程（Startup Script）

VM 每次開機時，`/var/log/ngrok-startup.log` 會記錄完整執行過程：

```text
1. 安裝 Vault CLI（gpg keyring + apt）
2. 安裝 Ngrok（apt）
3. 等待 Vault 健康（http://10.0.1.9:8200）
4. 以 GCE identity token 登入 Vault（ngrok-gce-role）
5. 從 secret/app/ngrok 讀取 auth_token 與 tunnel_target
6. 立即 revoke Vault token
7. 設定 ngrok authtoken（寫入 /root/.config/ngrok/ngrok.yml）
8. 寫入並啟動 systemd service（ngrok.service）
```

---

## 前置條件

Layer 0、1、3 均已 apply 完成，且 Ngrok secrets 已存入 Vault：

```bash
# 開 IAP tunnel 到 Vault
gcloud compute start-iap-tunnel fju-miia-vault-vm 8200 \
    --local-host-port=localhost:18200 \
    --zone=asia-east1-a \
    --project=<PROJECT_ID> &

export VAULT_ADDR=http://localhost:18200

# 登入 Vault（developer 身份）
vault login -method=gcp role=developer-role \
    service_account=app-runtime-sa@<PROJECT_ID>.iam.gserviceaccount.com

# 寫入 Ngrok secrets
vault kv put secret/app/ngrok \
    auth_token=<ngrok_auth_token> \
    tunnel_target=localhost:8080
```

---

## 部署

建立 `terraform.tfvars`（參考 `terraform.tfvars.example`）：

```hcl
project_id = "YOUR_GCP_PROJECT_ID"
```

初始化並部署：

```bash
terraform init -upgrade
terraform plan
terraform apply -auto-approve
```

---

## 驗證

VM 建立後等約 2 分鐘讓 startup script 跑完，再透過 IAP SSH 進入確認：

```bash
gcloud compute ssh fju-miia-ngrok-vm \
    --zone=asia-east1-a \
    --tunnel-through-iap \
    --project=<PROJECT_ID>
```

確認 startup script 完成：

```bash
tail -20 /var/log/ngrok-startup.log
# 最後一行應為：==> Ngrok bootstrap completed successfully!
```

確認 Ngrok service 狀態與 tunnel URL：

```bash
systemctl status ngrok

journalctl -u ngrok --no-pager | grep "started tunnel"
# 範例輸出：
# msg="started tunnel" ... url=https://giggly-yo-yo-cahoots.ngrok-free.dev
```

LINE webhook URL 填入：

```text
https://<subdomain>.ngrok-free.dev/callback
```

---

## 更新 Tunnel Target

切換 backend 位址（例如從 Podman 改到 GKE）時，**不需要重新 apply Terraform**，只需更新 Vault 並重開 VM：

```bash
# 更新 Vault（只改 tunnel_target，auth_token 不受影響）
vault kv patch secret/app/ngrok tunnel_target=<new-backend-ip>:8080

# 重開 VM 觸發 startup script 重跑
gcloud compute instances reset fju-miia-ngrok-vm \
    --zone=asia-east1-a --project=<PROJECT_ID>
```

---

## Vault 設計

| 資源                                             | Layer | 說明                                                                                    |
| ------------------------------------------------ | ----- | --------------------------------------------------------------------------------------- |
| `google_project_iam_member.vault_compute_viewer` | 0     | `vault-gce-sa` 需要 `roles/compute.viewer` 才能呼叫 Compute API 驗證 GCE identity token |
| `vault_policy.ngrok`                             | 3     | 只允許讀取 `secret/data/app/ngrok`，最小權限                                            |
| `vault_gcp_auth_backend_role.ngrok_vm`           | 3     | `gce` 類型，bound 到 `app-runtime-sa`、zone `asia-east1-a`                              |

Vault token 在取完 secrets 後立即 revoke，不在記憶體中長期保留。
