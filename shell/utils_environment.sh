#!/bin/bash

# 💡 【DevOps 修正】偵測當前作業系統，解決 macOS 與 Linux 之間指令的相容性問題
OS_TYPE=$(uname)

# Function: Scans project directories to find all Terraform layers.
iac_layer_discoverer() {
  log_print "STEP" "Discovering Terraform layers..."
  cd "${SCRIPT_DIR}" || return 1

  # Discover Terraform Layers
  local terraform_layers_str=""
  if [ -d "terraform/layers" ]; then
    # 🔒 【DevOps 修正】將不相容 Mac 的 -printf '%f\n' 換成跨平台通用的 basename 處理方式
    terraform_layers_str=$(find "terraform/layers" -mindepth 1 -maxdepth 1 -type d | \
      xargs -I {} basename "{}" | \
      sort | \
      tr '\n' ' ')
  fi
  env_var_mutator "ALL_TERRAFORM_LAYERS" "${terraform_layers_str% }"

  log_print "INFO" "Layer discovery complete."
}

env_file_bootstrapper() {
  local detected_root="$1"
  local env_path="${detected_root}/.env"

  local current_uid=$(id -u)
  local current_gid=$(id -g)
  local current_uname=$(whoami)

  if [[ ! -f "$env_path" ]]; then
    log_print "INFO" "Creating new .env file..."

    cat > "$env_path" <<EOF
# Project Root
PROJECT_ROOT="${detected_root}"

# Discovered Layers
ALL_TERRAFORM_LAYERS=""

# Vault Configuration
DEV_VAULT_ADDR="https://127.0.0.1:8201"
DEV_VAULT_CACERT="\${PROJECT_ROOT}/vault/tls/ca.pem"
VAULT_TOKEN=""

# Container Runtime
HOST_UID=${current_uid}
HOST_GID=${current_gid}
UNAME=${current_uname}
UHOME=\${HOME}
EOF
  else
    # Update critical host info
    env_var_mutator "HOST_UID" "${current_uid}"
    env_var_mutator "HOST_GID" "${current_gid}"
    env_var_mutator "PROJECT_ROOT" "${detected_root}"
  fi

  iac_layer_discoverer
}

# Function to update a specific variable in the .env file (Adds if not exists)
env_var_mutator() {
  local key="$1"
  local value="$2"
  local env_file="${SCRIPT_DIR}/.env"

  if grep -q "^${key}[[:space:]]*=" "$env_file"; then
    # 🔒 【DevOps 修正】根據作業系統判斷使用正確的 sed -i 語法
    if [ "${OS_TYPE}" = "Darwin" ]; then
      # macOS (BSD sed) 必須帶空字串 '' 作為不備份的參數
      sed -i '' "s|^\\(${key}\\s*=\\s*\\).*|\\1\"${value}\"|" "$env_file"
    else
      # Linux (GNU sed) 標準語法
      sed -i "s|^\\(${key}\\s*=\\s*\\).*|\\1\"${value}\"|" "$env_file"
    fi
  else
    echo "${key}=\"${value}\"" >> "$env_file"
  fi
}
