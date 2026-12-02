# 00-init · AppAds 本机初始化

本目录 = **AppAds 专用**初始化文档与脚本（与公司内外网机 / KC Deploy 脱钩）。

| 与 KC 脚手架差异 | 本项目做法 |
|------------------|------------|
| 内网部署机 / Jenkins | **不做**；本机 IDE 启动 debug |
| debug / dev | **同端口、同中间件** |
| 现网 prod | **个人 GCP**，见 [02-deploy/personal-gcp](../02-deploy/personal-gcp/README.md) |
| IC 通知 | **禁用** → `ICMessageUtils` 仅打日志 |

通用换皮原理仍见 [01-project-init](../01-project-init/README.md)；**本项目取值以本目录 intake 为准**，勿再填 `01-project-init/new-project-intake.txt`（该文件保留为 KC 样例）。

---

## 文件

| 文件 | 用途 |
|------|------|
| [appads-local-intake.txt](appads-local-intake.txt) | AppAds 取值表 |
| [apply_appads_local_init.py](apply_appads_local_init.py) | 按 intake 批量改仓（默认 dry-run） |

---

## 已定取值（摘要）

| 项 | 值 |
|----|-----|
| 产品 | AppAds / 前缀 `ads` / `ads_` |
| Maven | `com.igg.appads` / `appads-boot` |
| 本机 MySQL | 见 intake（库可用 `video_downloader_bak`）；**现网库 `app_ads`** |
| 本机 Redis | 见 intake（key-prefix `ads_`） |
| 端口（debug=dev） | admin **8181** / api **8180** / push **8182** |
| 现网端口 | admin **8083** / api **8080** / push **8082** |
| admin-ui | Vite **99**；代理 `http://127.0.0.1:8181` |
| IC | 禁用 |

---

## 怎么用

```powershell
cd server\docs\00-init

python apply_appads_local_init.py --dry-run
python apply_appads_local_init.py --apply
```

可选：`--skip-ic`；`--nlb-token <串>`。

### 推荐顺序

1. 确认 [appads-local-intake.txt](appads-local-intake.txt)
2. `--dry-run` → `--apply`
3. 手工确认本机库并按需导入 SQL（脚本不连库）
4. 本机启动：`igg-admin`（`-Denv=debug`，8181）+ `admin-ui`（`npm run dev`，99）
5. 验收登录：`admin` / `admin123`（现网请改密）

现网部署 / GCS / 域名：**[personal-gcp](../02-deploy/personal-gcp/README.md)**。

---

## 脚本会改什么

- 全仓 `pom.xml`、各模块 yml、前缀常量、admin-ui env、`ICMessageUtils` 等  
- **不会做**：SSH、GCP 建资源、自动建库、改业务 PRD  
