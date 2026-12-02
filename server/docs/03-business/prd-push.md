# PRD · 业务推送（prd-push）

> 给人快速读懂链路；给 AI coding 的包路径 / 枚举 / 分步顺序。  
> 脚手架通道（FCM/APNS/队列/统计）已齐；本文覆盖 **运营配置 → 选人 → 业务入队**。  
> **AppAds**：对齐 app-vd 的 HOT / EDGING / RECALL（裁剪），入口走本仓 conf/事件队列模式。

---

## 1. 一句话

按包配置「何时推、推谁、推什么文案/视频」，定时把任务打进 Redis 事件队列，消费后批量组装 `PushMessage`，经 `PushQueueUtils` → `igg-push` 真正下发。

本期业务场景：**热门视频** / **擦边视频** / **召回推送**（逻辑对齐 app-vd `pushForHot` / `pushForEdging` / `pushForRecall`，调度入口用本仓 `biz_notice_conf`）。

---

## 2. 端到端链路

```text
biz_notice_user_conf ──► PushUserCacheScheduler（建议每小时；**仅 prod**）
                           按 packageId 刷「待推用户」Redis 队列（无 scene）

biz_notice_conf      ──► NoticeScheduler.checkNotice（建议每 10 分钟；**仅 prod**）
                           按 trigger_time 窗口捞启用任务
                           ──► pushNoticeEventToQueue（事件队列）

                         NoticeScheduler 工作线程 pop 事件
                           ──► PushService.doPush
                                 ├─ 读用户缓存队列
                                 ├─ HOT/EDGING：biz_notice_content + biz_notice_video（均必需）
                                 ├─ RECALL：仅 biz_notice_content（图用 content.image；不读视频）
                                 ├─ 按 appLang 分组 → 随机文案(/视频) → 多语言解析
                                 └─ batchSendPush → PushQueueUtils → igg-push

PushStatsScheduler（建议每日；**仅 prod**）──► 业务日统计 / 日志（IC 已禁用）
                           入队用户 userCount + 通道下发 pushCount；**无** ES 推送记录

admin「推送管理」──► CRUD（任务/文案/视频/用户队列）+ QA 推送工具
```

---

## 3. 相对 app-vd 的裁剪（必须遵守）

| 项 | app-vd | AppAds |
|----|--------|--------|
| 入口 | 调度直接 `pushForHot(packageName)` + 字典版本/时段 | **`biz_notice_conf` 事件 → doPush** |
| 推送类型 | 十余种 | **仅 HOT(1) / EDGING(2) / RECALL(3)** |
| 文案表 | `vd_push_copy`（无 package；有统计列） | **`biz_notice_content` 结构不变**（有 package；无统计） |
| 视频表 | `vd_push_video_pool`（含 language + 统计） | **`biz_notice_video`：无 language、无统计** |
| 缓存 | 内存 Map + 定时 flush | **Redis**：`notice_content_map` / `notice_video_map`；admin 写后删 key |
| HOT/EDGING | 文案+视频；按语言筛视频 | 文案+**强制视频**；视频按 `packageId+type` 随机（无 language） |
| RECALL | 文案必需；视频可选作封面 | **不读视频**；图用 **文案 `image`** |
| 召回选人 | `maxLastTime = now-86400` | **固定** `maxLastTime = nowMs - 86400000`；**不用** `active_days` |
| ES 推送记录 | `addPushSendRecord` | **不要** |
| IC 告警 | 有 | **日志**（IC 已禁用） |

---

## 4. 表模型

### 4.1 `biz_notice_conf` / `biz_notice_user_conf`

同脚手架约定（版本窗、trigger_time 槽位、assign_hours、一包一条 user_conf）。  
`push_data_type`：`1`热门 / `2`擦边 / `3`召回。

### 4.2 `biz_notice_content` — 文案池（结构不变）

| 字段 | 说明 |
|------|------|
| `package_id` | 本包；`"0"`=ALL，取文案可回退 |
| `type` | 1/2/3 |
| `title` / `body` | 多语言 JSON |
| `image` | 可选；**RECALL 用作推送图** |
| `status` | 1 启用 |

### 4.3 `biz_notice_video` — 视频池（新建）

| 字段 | 说明 |
|------|------|
| `type` | 1/2/3（业务上 HOT/EDGING 使用） |
| `package_id` | 归属包（无 ALL 回退） |
| `image_url` / `org_image_url` | 封面 / 原图 |
| `url` | 视频地址 → HOT/EDGING 的 `data.link_url` |
| `order_num` / `status` | 排序 / 启用 |

SQL：`sql/v1-notice.sql`（含 `biz_notice_video` 与三类型字典）。

---

## 5. 枚举与 data 约定

```text
PushDataTypeEnum.HOT(1, "热门视频")
PushDataTypeEnum.EDGING(2, "擦边视频")
PushDataTypeEnum.RECALL(3, "召回推送")
```

`PushMessage.data`（业务）：

| key | HOT/EDGING | RECALL |
|-----|------------|--------|
| `type` | code | code |
| `push_type` | 枚举 name | 枚举 name |
| `copy_id` / `push_id` | 文案 id | 文案 id |
| `notice_type` | conf | conf |
| `link_url` | video.url | **无** |
| `video_id` | video.id | **无** |

推送图：HOT/EDGING ← `video.image_url`；RECALL ← `content.image`。

---

## 6. Redis

| Key | 说明 |
|-----|------|
| `notice_content_map` | `packageId-type` → List；TTL 1 天；admin 写删 |
| `notice_video_map` | `packageId-type` → List；TTL 1 天；admin 写删 |
| `notice_conf_list` / `notice_user_conf_map` | 同前 |
| `push_notice_event_list` / `push_user_queue_*` | 同前 |

---

## 7. 代码落点

| 端 | 包 / 类 |
|----|---------|
| 枚举 | `PushDataTypeEnum` |
| mybatis | `NoticeConf` / `NoticeContent` / `NoticeVideo` / `NoticeUserConf` |
| api | `PushService.pushForHot|Edging|Recall`；`NoticeContentService`；`NoticeVideoService` |
| admin | `controller/service.push.NoticeVideo*` |
| admin-ui | `views/business/push/noticeVideo` |

调度仍仅 **prod**；QA 走推送工具。

---

## 8. 管理端

| 页 | 权限前缀 |
|----|----------|
| 推送任务 | `business:noticeConf:*` |
| 推送文案 | `business:noticeContent:*` |
| 推送视频 | `business:noticeVideo:*` |
| 用户队列配置 | `business:noticeUserConf:*` |
| 推送工具 | `business:pushTool:*` |

---

## 9. AI coding 检查清单

- [x] `PushDataType`：HOT / EDGING / RECALL + 字典（v2）
- [x] `biz_notice_content` 结构不变；语义改 type
- [x] `biz_notice_video` 无 language、无统计；Redis 缓存
- [x] HOT/EDGING 强制视频；RECALL 不用视频、用文案图
- [x] 召回选人固定 1 天未活跃；不用 active_days
- [x] 无 ES 推送记录；IC → 日志
- [x] 入口仍为 conf 事件队列，不搬 VD 按 packageName 字典调度

---

## 10. 参考

- SQL：[sql/v1-notice.sql](sql/v1-notice.sql)
- 导入 / VD 迁移：[prd-push-import.md](prd-push-import.md)
- 个人 GCP 部署：[../02-deploy/personal-gcp/README.md](../02-deploy/personal-gcp/README.md)
- app-vd：`PushServiceImpl.pushForHot|Edging|Recall`
