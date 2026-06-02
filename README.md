# FJU MIIA Semester Project

## Getting Started

### Prerequisites

1.  正確安裝好 Docker 或 Podman
2.  有安裝 Java 21。雖然已容器化，但 Host 機仍需要 Java 21 進行編譯與本機測試。強烈建議使用 [SDKMAN!](https://sdkman.io/) 安裝並且管理相容的 JDK 21：

        ```bash
        # 安裝 SDKMAN!
        curl -s "https://get.sdkman.io" | bash
        source "$HOME/.sdkman/bin/sdkman-init.sh"

        # 安裝 Temurin JDK 21
        sdk install java 21.0.3-tem
        ```

3.  有安裝 HashiCorp Terraform
4.  點擊 VSCode / Antigravity 側邊欄的 Extensions 標籤，搜尋 `@recommended` 安裝所有專案所需的外掛套件
5.  在 Host 機上安裝 gcloud CLI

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

6.  執行 `gcloud auth application-default login`，按照瀏覽器的流程完成登入

### Podman Settings under WSL2 Fedora

在 WSL2 (例如 Fedora WSL) 環境下使用 Podman，可能會遇到 `nftables` 相關的網路錯誤導致容器無法啟動。主要是要透過設定會繞過 WSL2 kernel 不支援的 `nftables` 規則

1.  在 WSL2 中建立或編輯 `~/.config/containers/containers.conf` 檔案：

    ```toml
    [network]
    firewall_driver = "none"
    ```

2.  存檔後即可正常執行 `podman compose up`

3.  如果要清空專案的 Infrastructure 到 clean states
    1.  需要先刪除 Postgres 的 volume 檔案

        ```bash
        sudo rm -rf ./data
        ```

    2.  再執行 BLOB 刪除與重建

        ```bash
        podman compose down --rmi all -v && podman compose up --build
        ```

### How to Start

1.  執行 `podman compose up -d`
2.  開網頁，分為
    - 後端 Spring Boot 的 SSR：`http://localhost:8081`
    - 前端 Vue TypeScript 的 CSR：`http://localhost:5173`
    - Vault Server：`http://localhost:8200` （要先執行 gcloud compute start-iap-tunnel fju-miia-vault-vm 8200 --local-host-port=localhost:8200 --zone=asia-east1-a --project="GCP_PROJECT_ID"）

### GCP Cloud Storage

> [!WARNING]
> 以下操作已經完成執行，只是進行紀錄，切勿覆寫以免出現狀態混亂

- SQL 相關檔案存放在 `fju-miia-sql-file` 中
    1. 使用 `gcloud storage cp` 指令將專案的 SQL 檔案上傳到此 Bucket

        ```shell
        gcloud storage cp /path/to/local/file.sql gs://<BUCKET_NAME>/sql-imports/file.sql
        ```

    2. 使用 `gcloud sql import sql` 指令調用 Cloud SQL 引擎去讀取 GCS 上的 SQL 檔案並寫入指定的資料庫

        ```shell
        gcloud sql import sql <INSTANCE_NAME> gs://<BUCKET_NAME>/sql-imports/file.sql \
            --database=<DATABASE_NAME> \
            --user=<POSTGRES_USER>
        ```

    3. 後續連線需要透過以下方式

        ```shell
        cloud-sql-proxy <PROJECT_ID>:asia-east1:<INSTANCE_NAME>
        ```

- States 檔案存放在 `fju-miia-terraform-states` 中，提供給 Terraform 讀取

### Note

1. 後續會將後端的 `*.jsp` 逐步搬移到 `*.vue` 裡面
2. 每一次執行 `podman compose up -d` 時，需要確保執行 `entry.sh` 中選項 3 進行 Vault 解鎖

> [!NOTE]
> 如果出現需要重建 Vault 的情況，請確保 `vault/data` 與 `vault/keys` 路徑被刪除掉

## Reference

### Documentation

For further reference, please consider the following sections:

- [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
- [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/docs/3.2.2/maven-plugin/reference/html/)
- [Create an OCI image](https://docs.spring.io/spring-boot/docs/3.2.2/maven-plugin/reference/html/#build-image)
- [Spring Web](https://docs.spring.io/spring-boot/docs/3.2.2/reference/htmlsingle/index.html#web)
- [Spring Boot DevTools](https://docs.spring.io/spring-boot/docs/3.2.2/reference/htmlsingle/index.html#using.devtools)
- [Spring Data JDBC](https://docs.spring.io/spring-boot/docs/3.2.2/reference/htmlsingle/index.html#data.sql.jdbc)

### Guides

The following guides illustrate how to use some features concretely:

- [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
- [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
- [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
- [Using Spring Data JDBC](https://github.com/spring-projects/spring-data-examples/tree/master/jdbc/basics)
- [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
- [Using Spring Data JDBC](https://github.com/spring-projects/spring-data-examples/tree/master/jdbc/basics)

### Frontend Setup

因為近期導入了 PrimeVue v4 升級與路由重構，請務必按照以下步驟啟動，避免吃到舊的 Cache 導致畫面跑版：

1.  **本地端啟動 (Local Development)**: 請先確保已進入 frontend 資料夾：`cd frontend`，然後執行
    1. 安裝/更新依賴套件：`bun install`
    2. 啟動開發伺服器：`bun run dev`
    3. 開啟瀏覽器訪問：`http://localhost:5173/` (將會自動導向登入頁面)

2.  **容器化啟動 (Podman Compose)**: 若使用容器啟動，因前端套件有異動，**請務必加上 `--build` 參數強制重新構建映像檔**：

    ```bash
    podman compose down -v
    podman compose up -d --build
    ```
