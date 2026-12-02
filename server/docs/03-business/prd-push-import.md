# 推送文案 / 视频 · 导入导出与 VD 迁移

> 环境：个人 GCP · GCS `anlan-appads-gcs` · CDN `https://static.anlan.ink`  
> 业务表见 [prd-push.md](prd-push.md) · SQL [`sql/v1-notice.sql`](sql/v1-notice.sql)

两条链路 **分开**，不要混用表头/契约。

---

## 1. 原生导入导出（本项目日常）

| 模块 | 状态 | 说明 |
|------|------|------|
| 推送文案 | 已有 | `/business/noticeContent` export / import / 模板 |
| 推送视频 | 待补 | 对齐文案：Excel VO + Listener + 菜单 import/export + UI |

- 字段里的图/视频均为 **URL 字符串**；原生导入 **不下载、不上传文件**。  
- 新资源：管理端 OSS 上传拿到 `https://static.anlan.ink/...` 再填表或 Excel。  
- 同环境导出再导入：URL 原样即可。  
- 文案多语言：Excel 按 `app_multi_language` 拆列；入库为 object JSON。  
- 封面压缩/转存见 §3（运维任务，不是原生 Excel 的职责）。

---

## 2. 工具箱（app-vd → AppAds）

独立菜单（建议「工具箱 / 数据迁移」），与原生 Excel **权限、接口分离**。  
app-vd **文案 / 视频分开导出**；AppAds **分开导入**。

### 2.1 app-vd 导出契约（无 id；顶层为数组）

**文案**（`vd_push_copy`）— `title` / `body` 为 **字符串**，内容是 lang 数组的 JSON：

```json
[
  {
    "type": 1,
    "title": "[{\"lang\":\"default\",\"text\":\"...\"}]",
    "body": "[{\"lang\":\"default\",\"text\":\"...\"}]"
  }
]
```

**视频**（`vd_push_video_pool`）：

```json
[
  {
    "type": 1,
    "image_url": "https://...",
    "url": "https://...",
    "order_num": 100
  }
]
```

说明：

- 不含 `id`、不含统计；视频无 `language`（导出前按需去重）。  
- 文案导出通常无 `image` / `status`：导入时 `image` 可空，`status` 默认启用。  
- 视频导出通常无 `org_image_url` / `status`：导入不写 `org_image_url`；`status` 默认启用。

### 2.2 多语言补全（导入前 · 离线）

**导入接口不做翻译**（不接 Cloud Translation / 不在服务端补语言）。

流程：

1. 从 app-vd 导出文案 JSON（§2.1）。  
2. 把 JSON 交给 Agent / 人工：对照字典 **`app_multi_language`**，补全缺失语言。  
3. 得到「语言已齐」的 JSON 后再走工具箱导入。

补全约定：

- 源文优先 `en`，否则 `default`，再否则任意非空。  
- `default` 若缺：可用 `en` 文本拷贝。  
- 目标语言集合以本项目字典为准（含 `zh_CN`、`zh_TW`、`jp`、`kr`、`vn`、`arb` 等）。  
- 补全后仍可保持 VD 形态（`title`/`body` 为字符串化 lang 数组）；由导入端转成 AppAds **object** 入库。也可直接改成 object，导入端需兼容一种约定（实现时定一种即可，推荐导入端统一：入参仍为 VD 字符串数组，内部转 object）。

### 2.3 AppAds 工具箱导入

| 步骤 | 文案 | 视频 |
|------|------|------|
| 入参 | **已补全语言**的 JSON 数组 + 目标 `package_id`（可用 `"0"`） | JSON 数组 + **必填** `package_id` |
| 多语言 | `title`/`body` 字符串 parse → 数组 → Map → **object** 入库；**不再翻译** | 无 |
| 媒体 | 若有 `image`：**仅转存**本站 GCS（不压缩） | **`image_url` 仅转存**（下载原图 → GCS）；**不压缩**；**`url` 原样入库** |
| `org_image_url` | — | 导入**不写**原链；空串。压缩成功前若空，压缩任务再记压缩前 URL |
| 写入 | 只 insert；有图且转存失败 → **整条跳过** | 只 insert；有封面且转存失败 → **整条跳过**（不留外链） |
| 缓存 | 删 `notice_content_map` | 删 `notice_video_map` |

`ToolUtils.mutiLangText` **只认 object**，工具箱必须完成「字符串数组 JSON → object」转换。

可选：导入时若发现相对字典仍缺语言，仅 **告警/记日志**，不自动补译。

导入失败策略：单条跳过并汇总（含封面转存失败）。封面转存需限流。

**转存只发生在导入时**；日常不再做外链转存。

---

## 3. 封面压缩（工具箱 · 与转存分开）

### 3.1 行为

1. 可选 `assignId`：只处理一条；否则扫 `biz_notice_video`。  
2. 下载当前 `image_url`（应为已转存的本站图）→ 按横/竖压缩（横约 550 宽、竖约 315 宽；&gt;~20KB 才压）→ 上传 GCS。  
3. 若 `org_image_url` 为空，将压缩前的 `image_url` 写入 `org_image_url`。  
4. 回写 `image_url` 为压缩后 CDN。  
5. **异步**执行；进度日志 `compressImage`。  
6. **不做**外链转存（转存只在 §2.3 导入）。

### 3.2 接口

```text
POST /toolbox/migrate/compressImage
Body: { "assignId": 可选 }
```

- 权限：`toolbox:migrate:compressImage`  
- `CoverImageTransferService.compressUpload` / 导入用 `transferUpload`

---

## 4. 对比

| | 原生 Excel | 工具箱 VD JSON |
|--|------------|----------------|
| 用途 | 本项目维护 | 从 app-vd 迁入 |
| id | 可更新 | 无，只新增 |
| 文案多语言 | AppAds 多语言列 / object | 导入前 Agent/人工补全；导入只转 object |
| 封面 | 已是本站 URL 则不动 | 导入 **转存**到 `image_url`（失败整条跳过、不写 org）；压缩用工具箱单独入口 |
| 视频地址 `url` | 原样 | **原样**（不转存） |

---

## 5. 实现清单

- [x] 推送视频原生 Excel 导入导出（`/business/noticeVideo`）  
- [x] 工具箱：文案 JSON 导入（不翻译；图仅转存）  
- [x] 工具箱：视频 JSON 导入（`image_url` **仅转存**；`url` 原样）  
- [x] 工具箱：封面异步 **压缩**（`/toolbox/migrate/compressImage`）  
- [x] 菜单 SQL：[`sql/v1-toolbox.sql`](sql/v1-toolbox.sql)  
- [ ] app-vd：文案 / 视频分开 JSON 导出（契约见 §2.1，在 VD 仓做）  
- [ ] （流程）导出后把文案 JSON 交 Agent 按 `app_multi_language` 补全，再导入  

部署与 OSS 现网约定见 [personal-gcp](../02-deploy/personal-gcp/README.md)。
