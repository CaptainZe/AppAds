# 本地环境部署与启动

> 本文只讲**本机怎么跑起来**。产品取值见 [00-init](../00-init/README.md)；通用换皮见 [01](../01-project-init/README.md)。  
> **现网个人 GCP** 见 [personal-gcp](personal-gcp/README.md)。本节不含 Nginx。

AppAds 本机联调端口（与文中旧样例数字不一致时 **以 00-init 为准**）：admin **8181** / api **8180** / push **8182**，admin-ui Vite **99**。  
本地管理端联调**不强制**启动 api / push。

**原则：软件安装前先检查；已安装且版本符合则跳过。**

---

## 0. 总览

| 步骤 | 内容 | 验收 |
|------|------|------|
| 1 | 安装 / 确认 JDK 21、Maven ≥3.9、Node v20.19.4 | 命令可用且版本符合 |
| 2 | 确认可连 MySQL / Redis（ES 按需） | 与 `application-debug.yml` 一致 |
| 3 | 建库并导入 SQL | 库 `clean` 可登录查询 |
| 4 | 启动 `igg-admin`，profile=`debug` | 监听 **8023** |
| 5 | 安装并启动 `admin-ui` | `http://localhost:97/` |
| 6 | 浏览器登录 | `admin` / `admin123`；无代理 `ECONNREFUSED 8023` |

端口约定（脚手架）：

| 端 | 端口 | 说明 |
|----|------|------|
| admin-ui（Vite） | **98** | `.env.development` → `VITE_APP_PORT` |
| igg-admin | **8023** | `application-debug.yml`；前端 `VITE_APP_BASE_URL` |
| igg-api（可选） | **8090** | 本地仅测 App 接口时再启 |
| igg-push（可选） | **8091** | FCM/APNS 消费；需先配 Cert + PackageConfig |

---

## 1. 软件清单

| 软件 | 目标版本 / 说明 | 用途 |
|------|-----------------|------|
| JDK | **21**（勿用系统默认 JDK 8 编译本项目） | 后端 |
| Maven | **≥ 3.9**（示例：3.9.1） | 后端构建 |
| Node.js | **v20.19.4**（x64） | admin-ui |
| MySQL | 与 debug 配置一致（示例库名 `clean`） | 管理端数据 |
| Redis | 与 debug 配置一致（Cached / Saved 等实例） | 缓存、会话等 |
| Elasticsearch | debug 中为 ES 8 地址；连不上时可临时关闭（见 §8） | 用户/设备检索等 |

依赖地址以仓库内配置为准，不要写死本机盘符：

- `server/igg-admin/src/main/resources/application-debug.yml`
- `admin-ui/.env.development`

---

## 2. 本机安装 Node.js v20.19.4

对齐公司统一安装说明风格（检查 → 安装 → 验收）。路径用占位符 **`<NODE_HOME>`**（示例：`D:\Ace\Develop\Kit\nodejs`，以实际规划为准）。

### 2.1 安装前检查（必做）

在 **PowerShell** 中：

```powershell
Get-Command node -ErrorAction SilentlyContinue | Select-Object Source
Get-Command npm -ErrorAction SilentlyContinue | Select-Object Source
node -v
npm -v
```

| 检查结果 | 处理 |
|----------|------|
| `node -v` 为 `v20.19.4`，且路径在选定的 `<NODE_HOME>` | **已符合，跳过安装** |
| 已安装但版本/路径不符 | 按需卸载旧版，或安装到 `<NODE_HOME>` |
| `node` / `npm` 命令不存在 | 执行下方安装步骤 |

### 2.2 安装步骤（仅当不符合时）

1. 双击运行 `node-v20.19.4-x64.msi`
2. 自定义安装路径为 `<NODE_HOME>`
3. 将 `<NODE_HOME>` 加入用户环境变量 **Path**（若安装程序未自动加入）
4. **完全退出并重开** PowerShell；若在 **VS Code / Cursor** 集成终端里仍找不到命令，须**退出整个编辑器进程**再打开（改 Path 后旧进程不会刷新环境变量）

临时生效（当前终端）：

```powershell
$env:Path = "<NODE_HOME>;" + $env:Path
node -v
npm -v
```

或直接调用：

```powershell
& "<NODE_HOME>\npm.cmd" -v
```

### 2.3 验收

- [ ] `node -v` = `v20.19.4`
- [ ] `npm` 可用（随包版本，如 10.8.2）
- [ ] `Get-Command node` / `npm` 的 Source 落在 `<NODE_HOME>`

---

## 3. Java / Maven（会话级切换）

本机可同时保留 JDK 8 与全局旧 Maven；**编译 / 运行本项目时**将当前会话切到 Java 21 + Maven 3.9+。

PowerShell 示例（路径按本机 Kit 目录调整）：

```powershell
$env:JAVA_HOME = "D:\Ace\Develop\Kit\Java21"   # 示例
$env:Path = "$env:JAVA_HOME\bin;D:\Ace\Develop\Kit\apache-maven-3.9.1\bin;" + $env:Path
java -version    # 应为 21.x
mvn -v           # Maven 3.9.x，且 Java version 为 21
```

IDE 中为 `igg-admin` / `igg-api` / `igg-push` 运行配置单独指定 **JDK 21**，勿依赖系统默认 JDK 8。

首次构建建议在 `server/` 下：

```powershell
# 若 BOM 尚未装入本地仓库，可先单独 install BOM，再装全仓
mvn -pl igg-common/igg-common-bom -am clean install -DskipTests
mvn clean install -DskipTests
```

---

## 4. 数据库初始化

1. 确认能连通 `application-debug.yml` 中的 MySQL（库名脚手架为 `clean`）。
2. 按 [SQL 导入说明](../01-project-init/sql/README.md) 顺序执行：

```sql
CREATE DATABASE IF NOT EXISTS clean DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE clean;
-- 再导入 ddl.sql、dml-seed.sql
```

3. 默认管理员：`admin` / `admin123`。

---

## 5. 启动后端 `igg-admin`

- 主类：`com.igg.AdminApplication`
- 模块：`server/igg-admin`
- Profile：主配置为 `spring.profiles.active: ${env}`，本地使用 **`debug`**

### IDE

1. 运行配置使用 **JDK 21**
2. 设置环境变量或 VM options，使 `env=debug`，例如：
   - Environment：`env=debug`
   - 或 VM options：`-Denv=debug`
3. 启动后日志出现 admin 启动成功，且端口 **8023**

### 命令行（示例）

在已设置 Java21 / Maven 的终端中，于 `server/` 目录：

```powershell
mvn -pl igg-admin -am spring-boot:run "-Dspring-boot.run.jvmArguments=-Denv=debug"
```

（若团队惯用其他传参方式，以能加载 `application-debug.yml` 为准。）

### 验收

- [ ] 进程监听 `8023`（如 `netstat` / 日志 `Tomcat started on port(s): 8023`）
- [ ] 本机可访问（或至少端口已打开）；IC 占位未配时仍可启动，告警发送会失败属预期

本地只做管理端联调时，**不必**启动 `igg-api` / `igg-push`。需要测 App 接口时再启 `com.igg.ApiApplication`（debug / **8090**），接口文档路径以实际配置为准。

命令行示例（`server/igg-api`，JDK 21）：

```powershell
java -Denv=debug -jar target\igg-api-1.0.0-RELEASE.jar
```

### 5.1 可选：启动推送 `igg-push`

仅在需要验证 FCM/APNS 消费时启动。

| 项 | 说明 |
|----|------|
| 主类 | `com.igg.PushApplication` |
| 模块 | `server/igg-push` |
| Profile | `debug` → 端口 **8091** |
| 配置 | `application-debug.yml`（库 / Redis 与 admin 对齐；须含 `redisQueue`） |

**管理端先配好凭证再启推送：**

1. **凭证管理**（`biz_cert`）：类型选「推送」(2)；`cert_key` 自定义；内容贴 FCM 服务账号 JSON，或 APNS `.p8` 文本  
2. **分包配置**（`biz_package_config`）：填写 `push_cert_key`（= 上一步 `cert_key`）  
   - Android：一般只需 `push_cert_key`  
   - iOS：再填 `apns_team_id` / `apns_bundle_id` / `apns_key_id`  
3. 启动后日志应有 `push config refresh success`；`push_cert_key` 非空即加载（**不过滤**分包 `status`）  
4. 消费 Redis 队列键：`push_message_list`（经 `redisQueue`；带 `igg.key-prefix` 时以实际 Redisson 前缀为准）  
5. **禁止**把 FCM/APNS 私钥放进仓库；只存 `biz_cert`

```powershell
mvn -pl igg-push -am spring-boot:run "-Dspring-boot.run.jvmArguments=-Denv=debug"
```

NLB 探活（进程健康）：`GET http://127.0.0.1:8091/api/nlb/ping`

---

## 6. 启动前端 `admin-ui`

目录：`admin-ui/`。代理：`/dev-api` → `VITE_APP_BASE_URL`（默认 `http://127.0.0.1:8023`）。

### 6.1 安装依赖

本仓库脚手架可能**无** `package-lock.json`。若出现  
`Cannot read properties of null (reading 'edgesOut')`（npm arborist / peer 依赖问题），使用：

```powershell
cd admin-ui
npm install --legacy-peer-deps --registry=https://registry.npmmirror.com
```

`npm` 不在 PATH 时：

```powershell
& "<NODE_HOME>\npm.cmd" install --legacy-peer-deps --registry=https://registry.npmmirror.com
```

说明：参数是两个短横线 `--registry`，不要用弯引号破折号 `—registry`。

### 6.2 开发服务

```powershell
npm run dev
```

期望输出类似：

```text
VITE v6.x  ready
➜  Local:   http://localhost:97/
```

### 6.3 验收

- [ ] 浏览器打开 `http://localhost:97/`
- [ ] 登录页能加载验证码/接口（debug 下验证码可关闭，以实际配置为准）
- [ ] 终端**无** `http proxy error` / `connect ECONNREFUSED 127.0.0.1:8023`

---

## 7. 联调验收清单

- [ ] Node / Java / Maven 版本符合 §1
- [ ] SQL 已导入；库名与 yml 一致
- [ ] `igg-admin`（debug）监听 8023
- [ ] `admin-ui` 监听 98，代理指向 8023
- [ ] 使用 `admin` / `admin123` 可登录管理端
- [ ]（可选）推送：Cert type=2 + PackageConfig.`push_cert_key` 已绑；`igg-push` 8091 日志有 refresh

---

## 8. 常见问题

| 现象 | 原因 / 处理 |
|------|-------------|
| `npm` 不是内部或外部命令 | Path 未含 `<NODE_HOME>`，或 IDE 未重启；用临时 `$env:Path=...` 或全路径 `npm.cmd` |
| `Cannot read properties of null (reading 'edgesOut')` | `npm install --legacy-peer-deps`；必要时 `npm cache clean --force` 后重装 |
| `http proxy error` / `ECONNREFUSED 127.0.0.1:8023` | 后端未启或 profile/端口不对；先确认 8023 |
| Maven：`invalid target release: 21` | 当前 `JAVA_HOME` 仍是 8；切换到 Java 21 后再编 |
| ES 连接失败导致启动慢/失败 | debug 中 `easy-es.enable: true`；临时改为 `false` 可先跑通登录（检索相关功能不可用） |
| GCS / IC 告警相关 WARN | 证书或 IC 占位未配；一般不阻断本地登录 |
| 前端能开但接口 404 | 确认请求走 `/dev-api` 代理，且后端 context 与网关路径一致 |
| `igg-push` 启动后 firebaseMap/apns 为 0 | 未绑 `push_cert_key`，或 `biz_cert` 无 type=2 / 内容空；iOS 还需 team/bundle/keyId |
| 入队后不消费 | 确认生产者与 `MessageRunner` 都用 `redisQueue`，且 key 为 `push_message_list`（含 key-prefix） |

---

## 9. 相关文档

- [02 部署索引](README.md)
- [01 项目初始化（改必要值）](../01-project-init/README.md)
- [初始化清单](../01-project-init/checklist.md)
- [SQL 导入](../01-project-init/sql/README.md)
