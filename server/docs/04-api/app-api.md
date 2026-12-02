# AppAds 客户端 API 文档

**HOST**: `http://127.0.0.1:8180`（以实际环境为准）

**Version**: v1

**约定**:

- 请求 Body / 响应 JSON 字段均为 **蛇形命名（snake_case）**
- 业务接口请求数据类型：`application/json`
- 统一响应：`code = 0` 成功，非 0 失败

**ServerKey**（写入对应包 `biz_package_config.server_key`，客户端验签使用）：

```text
AdsK9mQ2pX7wL4nR8vC3yH6tB1jF5uE0Za
```

[TOC]

---

# 请求头说明

所有业务接口通过 **HTTP Header** 传递公共参数与签名；Body 仅放业务入参。

## Header 一览

| Header | 必填 | 说明 |
|--------|------|------|
| `base` | 是 | JSON **字符串**（整段作为 Header 值），字段见下表 |
| `timestamp` | 是 | 时间戳字符串（参与验签） |
| `nonce` | 是 | 随机串（参与验签） |
| `sign` | 是 | 签名，见下方算法 |
| `token` | 见接口说明 | 登录态。仅 `POST /api/enter/init` **不需要**；其余业务接口 **需要**（使用 init / thirdLogin 返回的 `token`） |

## `base` JSON 字段（蛇形）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `device_id` | string | 是 | 设备 ID |
| `package_name` | string | 是 | 应用包名（须已配置且含 `server_key`） |
| `app_lang` | string | 是 | App 语言，如 `en`、`zh_CN` |
| `os` | int | 是 | 系统类型，不可为 `0` |
| `app_version` | string | 建议 | 内部版本号（数字串） |
| `version_name` | string | 建议 | 展示用版本名 |
| `device_model` | string | 否 | 设备型号 |
| `sys_lang` | string | 否 | 系统语言 |
| `sys_version` | string | 否 | 系统版本 |
| `channel` | string | 否 | 渠道 |
| `network_type` | string | 否 | 网络类型 |
| `guid` | string | 否 | |
| `time_zone` | string | 否 | 时区 |

**`base` 示例**（作为 Header 值时为一行 JSON 字符串）：

```json
{"device_id":"xxxxxxxx","os":1,"package_name":"com.example.appads","app_lang":"en","app_version":"100","version_name":"1.0.0","device_model":"Pixel 8"}
```

## 签名算法

```text
signStr = "base=" + base + "&nonce=" + nonce + "&timestamp=" + timestamp + serverKey
sign    = MD5(signStr).toUpperCase()
```

- `base` / `nonce` / `timestamp` 与请求 Header 中的值必须完全一致
- `serverKey` 为服务端该包配置的密钥（见文首 ServerKey）

## 统一响应结构

| 参数名称 | 参数说明 | 类型 |
| -------- | -------- | ----- |
| timestamp | 服务端时间戳 UTC 毫秒 | integer(int64) |
| code | 状态码（0-成功，非0-失败） | integer(int32) |
| msg | 返回信息 | string |
| data | 业务数据 | object |
| request_id | 请求 ID | string |

## 接口与 token 要求

| 模块 | 方法 | 路径 | 需要 token |
|------|------|------|------------|
| 进端 | POST | `/api/enter/init` | 否 |
| 鉴权 | POST | `/api/auth/thirdLogin` | 是 |
| 鉴权 | POST | `/api/auth/fcmToken` | 是 |
| 鉴权 | POST | `/api/auth/logout` | 是 |
| 通用 | POST | `/api/sys/checkAppVersion` | 是 |
| 通用 | POST | `/api/sys/appParams` | 是 |
| 通用 | POST | `/api/sys/shortcutBookmark/get` | 是 |
| 通用 | POST | `/api/sys/videoBlackList/get` | 是 |
| 用户 | POST | `/api/user/userFeedback` | 是 |
| 用户 | POST | `/api/user/userSearchHistory/report` | 是 |
| 用户 | POST | `/api/user/userSearchHistory/get` | 是 |
| 用户 | POST | `/api/user/userShortcutBookmark/report` | 是 |
| 用户 | POST | `/api/user/userShortcutBookmark/get` | 是 |
| 广告 | POST | `/api/ads/checkUserType` | 是 |
| 推送 | POST | `/api/push/edgingVideo` | 是 |
| 推送 | POST | `/api/push/hotVideo` | 是 |
| 文件 | POST | `/api/file/token` | 是 |
| 文件 | POST | `/api/file/success` | 是 |

---

# 进端初始化


## 初始化


**接口地址**:`/api/enter/init`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:初始化。需完整请求头验签，**不需要** `token`。


**请求示例**:


```javascript
{
  "type": 0
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userInitBo|用户初始化参数|body|true|UserInitBo|UserInitBo|
|&emsp;&emsp;type|用户类型 0游客 3谷歌||true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RUserInitVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||UserInitVo|UserInitVo|
|&emsp;&emsp;user_info||UserVo|UserVo|
|&emsp;&emsp;&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;user_type|用户类型|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;account_type|账号类型|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;device_id|设备ID|string||
|&emsp;&emsp;&emsp;&emsp;join_country|注册国家|string||
|&emsp;&emsp;&emsp;&emsp;last_country|最近活跃国家|string||
|&emsp;&emsp;&emsp;&emsp;city|城市|string||
|&emsp;&emsp;&emsp;&emsp;join_time|注册时间(秒)|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;last_time|最近活跃时间(秒)|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;app_lang|APP语言|string||
|&emsp;&emsp;&emsp;&emsp;lat|纬度|string||
|&emsp;&emsp;&emsp;&emsp;lon|经度|string||
|&emsp;&emsp;&emsp;&emsp;time_zone|时区|string||
|&emsp;&emsp;&emsp;&emsp;account_id|第三方账号ID|string||
|&emsp;&emsp;&emsp;&emsp;is_new_user|是否新用户|integer(int32)||
|&emsp;&emsp;token|后续 API 请求 token|string||
|&emsp;&emsp;dp_force|是否强制走 DP：0否 1是|integer(int32)||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"user_info": {
			"id": 0,
			"user_type": 0,
			"account_type": 0,
			"device_id": "",
			"join_country": "",
			"last_country": "",
			"city": "",
			"join_time": 0,
			"last_time": 0,
			"app_lang": "",
			"lat": "",
			"lon": "",
			"time_zone": "",
			"account_id": "",
			"is_new_user": 0
		},
		"token": "",
		"dp_force": 0
	},
	"request_id": ""
}
```


---

# 鉴权登录


## 第三方登录（仅 accountId）


**接口地址**:`/api/auth/thirdLogin`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`（先调用 init）。


**请求示例**:


```javascript
{
  "type": 0,
  "account_id": ""
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|thirdLoginBo|第三方登录|body|true|ThirdLoginBo|ThirdLoginBo|
|&emsp;&emsp;type|账号类型 AccountTypeEnum||true|integer(int32)||
|&emsp;&emsp;account_id|第三方账号id||true|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RThirdLoginVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ThirdLoginVo|ThirdLoginVo|
|&emsp;&emsp;user_info||UserVo|UserVo|
|&emsp;&emsp;&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;user_type|用户类型|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;account_type|账号类型|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;device_id|设备ID|string||
|&emsp;&emsp;&emsp;&emsp;join_country|注册国家|string||
|&emsp;&emsp;&emsp;&emsp;last_country|最近活跃国家|string||
|&emsp;&emsp;&emsp;&emsp;city|城市|string||
|&emsp;&emsp;&emsp;&emsp;join_time|注册时间(秒)|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;last_time|最近活跃时间(秒)|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;app_lang|APP语言|string||
|&emsp;&emsp;&emsp;&emsp;lat|纬度|string||
|&emsp;&emsp;&emsp;&emsp;lon|经度|string||
|&emsp;&emsp;&emsp;&emsp;time_zone|时区|string||
|&emsp;&emsp;&emsp;&emsp;account_id|第三方账号ID|string||
|&emsp;&emsp;&emsp;&emsp;is_new_user|是否新用户|integer(int32)||
|&emsp;&emsp;token|登录token|string||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"user_info": {
			"id": 0,
			"user_type": 0,
			"account_type": 0,
			"device_id": "",
			"join_country": "",
			"last_country": "",
			"city": "",
			"join_time": 0,
			"last_time": 0,
			"app_lang": "",
			"lat": "",
			"lon": "",
			"time_zone": "",
			"account_id": "",
			"is_new_user": 0
		},
		"token": ""
	},
	"request_id": ""
}
```


## 更新 FCM Token


**接口地址**:`/api/auth/fcmToken`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。


**请求示例**:


```javascript
{
  "token": ""
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|fcmTokenBo|FCM Token|body|true|FcmTokenBo|FcmTokenBo|
|&emsp;&emsp;token|FCM token||true|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RResultVoBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ResultVoBoolean|ResultVoBoolean|
|&emsp;&emsp;result|结果|boolean||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"result": true
	},
	"request_id": ""
}
```


## 账号注销


**接口地址**:`/api/auth/logout`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RResultVoBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ResultVoBoolean|ResultVoBoolean|
|&emsp;&emsp;result|结果|boolean||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"result": true
	},
	"request_id": ""
}
```


---

# 通用接口


## 版本检测


**接口地址**:`/api/sys/checkAppVersion`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RCheckVersionVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||CheckVersionVo|CheckVersionVo|
|&emsp;&emsp;update|更新结果(0-没更新 1-有更新),可用值:0,1|integer(int32)||
|&emsp;&emsp;info||UpdateVersionVo|UpdateVersionVo|
|&emsp;&emsp;&emsp;&emsp;remind_type|通知类型（应用在后台，在系统主界面弹窗）: 0: 跳转本体 1-跳转到指定地址（重定向地址）2-跳到gp详情|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;force_update|强制类型: 0: 不强制; 1: 强制; 2: 半强制|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;update_method|更新方式 1-优先应用商店（google play/appStore） 2-优先应用内（自定义弹框）|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;download_url|下载地址 跳到商店app上指定的应用页|string||
|&emsp;&emsp;&emsp;&emsp;redirect_url|跳转地址 通过浏览器跳到指定地址|string||
|&emsp;&emsp;&emsp;&emsp;title|标题|string||
|&emsp;&emsp;&emsp;&emsp;content|内容|string||
|&emsp;&emsp;&emsp;&emsp;client_version|客户端版本|string||
|&emsp;&emsp;&emsp;&emsp;app_version|内部版本号|integer(int64)||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"update": 0,
		"info": {
			"remind_type": 0,
			"force_update": 0,
			"update_method": 0,
			"download_url": "",
			"redirect_url": "",
			"title": "",
			"content": "",
			"client_version": "",
			"app_version": 0
		}
	},
	"request_id": ""
}
```


## 获取客户端参数


**接口地址**:`/api/sys/appParams`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RAppParamsVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||AppParamsVo|AppParamsVo|
|&emsp;&emsp;params|参数列表|array|AppParamItemVo|
|&emsp;&emsp;&emsp;&emsp;key|参数key|string||
|&emsp;&emsp;&emsp;&emsp;value|参数值|string||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"params": [
			{
				"key": "",
				"value": ""
			}
		]
	},
	"request_id": ""
}
```


## 获取系统快捷书签


**接口地址**:`/api/sys/shortcutBookmark/get`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RShortcutBookmarkVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ShortcutBookmarkVo|ShortcutBookmarkVo|
|&emsp;&emsp;list||array|ShortcutBookmarkDto|
|&emsp;&emsp;&emsp;&emsp;id|ID|string||
|&emsp;&emsp;&emsp;&emsp;name|名称|string||
|&emsp;&emsp;&emsp;&emsp;icon_url|图标URL|string||
|&emsp;&emsp;&emsp;&emsp;url|链接|string||
|&emsp;&emsp;&emsp;&emsp;desc|描述|string||
|&emsp;&emsp;&emsp;&emsp;index|排序|integer(int32)||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"list": [
			{
				"id": "",
				"name": "",
				"icon_url": "",
				"url": "",
				"desc": "",
				"index": 0
			}
		]
	},
	"request_id": ""
}
```


## 获取视频下载域名黑名单


**接口地址**:`/api/sys/videoBlackList/get`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RDomainBlacklistVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||DomainBlacklistVo|DomainBlacklistVo|
|&emsp;&emsp;list||array|DomainBlacklistDto|
|&emsp;&emsp;&emsp;&emsp;id|ID|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;domain|域名|string||
|&emsp;&emsp;&emsp;&emsp;name|名称|string||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"list": [
			{
				"id": 0,
				"domain": "",
				"name": ""
			}
		]
	},
	"request_id": ""
}
```


---

# 用户相关接口


## 用户反馈


**接口地址**:`/api/user/userFeedback`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。


**请求示例**:


```javascript
{
  "content": "",
  "files": "",
  "email": ""
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userFeedbackBo|用户反馈|body|true|UserFeedbackBo|UserFeedbackBo|
|&emsp;&emsp;content|反馈内容||true|string||
|&emsp;&emsp;files|附件（逗号或JSON）||false|string||
|&emsp;&emsp;email|邮箱||false|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RResultVoBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ResultVoBoolean|ResultVoBoolean|
|&emsp;&emsp;result|结果|boolean||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"result": true
	},
	"request_id": ""
}
```


## 上报用户搜索历史


**接口地址**:`/api/user/userSearchHistory/report`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。`list` 空表示清空；最多 20 条。


**请求示例**:


```javascript
{
  "start_time": 0,
  "list": [
    {
      "name": "",
      "create_time": 0
    }
  ]
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userSearchHistoryReportBo|上报用户搜索历史|body|true|UserSearchHistoryReportBo|UserSearchHistoryReportBo|
|&emsp;&emsp;start_time|客户端下次请求起始时间(ms)；从未请求过传0||true|integer(int64)||
|&emsp;&emsp;list|历史列表；空表示清空；最多20条||false|array|UserSearchHistoryDto|
|&emsp;&emsp;&emsp;&emsp;name|搜索内容||true|string||
|&emsp;&emsp;&emsp;&emsp;create_time|创建时间(ms)||false|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RResultVoBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ResultVoBoolean|ResultVoBoolean|
|&emsp;&emsp;result|结果|boolean||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"result": true
	},
	"request_id": ""
}
```


## 获取用户搜索历史


**接口地址**:`/api/user/userSearchHistory/get`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RUserSearchHistoryVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||UserSearchHistoryVo|UserSearchHistoryVo|
|&emsp;&emsp;list||array|UserSearchHistoryDto|
|&emsp;&emsp;&emsp;&emsp;name|搜索内容|string||
|&emsp;&emsp;&emsp;&emsp;create_time|创建时间(ms)|integer(int64)||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"list": [
			{
				"name": "",
				"create_time": 0
			}
		]
	},
	"request_id": ""
}
```


## 上报用户快捷书签


**接口地址**:`/api/user/userShortcutBookmark/report`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。`list` 空表示清空；最多 50 条。


**请求示例**:


```javascript
{
  "start_time": 0,
  "list": [
    {
      "id": "",
      "name": "",
      "icon_url": "",
      "url": "",
      "desc": "",
      "index": 0
    }
  ]
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userShortcutBookmarkReportBo|上报用户快捷书签|body|true|UserShortcutBookmarkReportBo|UserShortcutBookmarkReportBo|
|&emsp;&emsp;start_time|起始时间(ms)；从未请求过传0||true|integer(int64)||
|&emsp;&emsp;list|书签列表；空表示清空；最多50条||false|array|UserShortcutBookmarkDto|
|&emsp;&emsp;&emsp;&emsp;id|客户端自定义ID||false|string||
|&emsp;&emsp;&emsp;&emsp;name|名称||true|string||
|&emsp;&emsp;&emsp;&emsp;icon_url|图标||false|string||
|&emsp;&emsp;&emsp;&emsp;url|地址||true|string||
|&emsp;&emsp;&emsp;&emsp;desc|描述||false|string||
|&emsp;&emsp;&emsp;&emsp;index|排序||false|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RResultVoBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ResultVoBoolean|ResultVoBoolean|
|&emsp;&emsp;result|结果|boolean||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"result": true
	},
	"request_id": ""
}
```


## 获取用户快捷书签


**接口地址**:`/api/user/userShortcutBookmark/get`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。无 Body。


**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RUserShortcutBookmarkVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||UserShortcutBookmarkVo|UserShortcutBookmarkVo|
|&emsp;&emsp;list||array|UserShortcutBookmarkDto|
|&emsp;&emsp;&emsp;&emsp;id|客户端自定义ID|string||
|&emsp;&emsp;&emsp;&emsp;name|名称|string||
|&emsp;&emsp;&emsp;&emsp;icon_url|图标|string||
|&emsp;&emsp;&emsp;&emsp;url|地址|string||
|&emsp;&emsp;&emsp;&emsp;desc|描述|string||
|&emsp;&emsp;&emsp;&emsp;index|排序|integer(int32)||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"list": [
			{
				"id": "",
				"name": "",
				"icon_url": "",
				"url": "",
				"desc": "",
				"index": 0
			}
		]
	},
	"request_id": ""
}
```


---

# 广告相关接口


## 判定用户类型（广告-自然）


**接口地址**:`/api/ads/checkUserType`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。


**请求示例**:


```javascript
{
  "campaign": "",
  "af_status": ""
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|checkUserTypeBo|广告用户判定|body|true|CheckUserTypeBo|CheckUserTypeBo|
|&emsp;&emsp;campaign|AppsFlyer campaign||false|string||
|&emsp;&emsp;af_status|AppsFlyer af_status||false|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RCheckUserTypeVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||CheckUserTypeVo|CheckUserTypeVo|
|&emsp;&emsp;user_type|用户类型：0自然 1广告|integer(int32)||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"user_type": 0
	},
	"request_id": ""
}
```


---

# 推送数据


## 获取擦边视频推送数据


**接口地址**:`/api/push/edgingVideo`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。`scene`：1 解锁 / 2 Home；空按 0。


**请求示例**:


```javascript
{
  "scene": 0,
  "filter_copy_ids": [],
  "filter_video_ids": []
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|pushDataBo|推送素材请求|body|true|PushDataBo|PushDataBo|
|&emsp;&emsp;scene|场景：1解锁 2Home；空按0||false|integer(int32)||
|&emsp;&emsp;filter_copy_ids|需过滤的文案ID列表||false|array|string|
|&emsp;&emsp;filter_video_ids|需过滤的视频ID列表||false|array|string|


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RPushDataVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||PushDataVo|PushDataVo|
|&emsp;&emsp;data|推送素材；无可用素材时可能为空|PushDataDto|PushDataDto|
|&emsp;&emsp;&emsp;&emsp;title|标题|string||
|&emsp;&emsp;&emsp;&emsp;body|正文|string||
|&emsp;&emsp;&emsp;&emsp;image|封面图|string||
|&emsp;&emsp;&emsp;&emsp;type|类型（字符串）：热门1 / 擦边2|string||
|&emsp;&emsp;&emsp;&emsp;link_url|视频地址|string||
|&emsp;&emsp;&emsp;&emsp;copy_id|文案ID|string||
|&emsp;&emsp;&emsp;&emsp;video_id|视频ID|string||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"data": {
			"title": "",
			"body": "",
			"image": "",
			"type": "",
			"link_url": "",
			"copy_id": "",
			"video_id": ""
		}
	},
	"request_id": ""
}
```


## 获取热门视频推送数据


**接口地址**:`/api/push/hotVideo`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。入参/出参同擦边视频接口；`type` 为热门 `1`。


**请求示例**:


```javascript
{
  "scene": 0,
  "filter_copy_ids": [],
  "filter_video_ids": []
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|pushDataBo|推送素材请求|body|true|PushDataBo|PushDataBo|
|&emsp;&emsp;scene|场景：1解锁 2Home；空按0||false|integer(int32)||
|&emsp;&emsp;filter_copy_ids|需过滤的文案ID列表||false|array|string|
|&emsp;&emsp;filter_video_ids|需过滤的视频ID列表||false|array|string|


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RPushDataVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||PushDataVo|PushDataVo|
|&emsp;&emsp;data|推送素材；无可用素材时可能为空|PushDataDto|PushDataDto|
|&emsp;&emsp;&emsp;&emsp;title|标题|string||
|&emsp;&emsp;&emsp;&emsp;body|正文|string||
|&emsp;&emsp;&emsp;&emsp;image|封面图|string||
|&emsp;&emsp;&emsp;&emsp;type|类型（字符串）：热门1 / 擦边2|string||
|&emsp;&emsp;&emsp;&emsp;link_url|视频地址|string||
|&emsp;&emsp;&emsp;&emsp;copy_id|文案ID|string||
|&emsp;&emsp;&emsp;&emsp;video_id|视频ID|string||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"data": {
			"title": "",
			"body": "",
			"image": "",
			"type": "",
			"link_url": "",
			"copy_id": "",
			"video_id": ""
		}
	},
	"request_id": ""
}
```


---

# 文件上传


## 申请上传 token


**接口地址**:`/api/file/token`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。


**请求示例**:


```javascript
{
  "apply_token": 0,
  "file_key": "",
  "name": "",
  "file_type": 0
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|uploadTokenBo|申请上传 token|body|true|UploadTokenBo|UploadTokenBo|
|&emsp;&emsp;apply_token|是否申请 token：0-否 1-是||true|integer(int32)||
|&emsp;&emsp;file_key|文件唯一 hash||true|string||
|&emsp;&emsp;name|原始文件名（取后缀）||true|string||
|&emsp;&emsp;file_type|文件类型 FileTypeEnum||true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RUploadTokenVo|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||UploadTokenVo|UploadTokenVo|
|&emsp;&emsp;bucket|GCS bucket|string||
|&emsp;&emsp;exist|是否已上传：0-否 1-是|integer(int32)||
|&emsp;&emsp;server_time|服务器时间(秒)|integer(int32)||
|&emsp;&emsp;path|对象相对路径|string||
|&emsp;&emsp;expire|token 过期时间(ms)|integer(int64)||
|&emsp;&emsp;domain|文件域名|string||
|&emsp;&emsp;token|GCS OAuth token|string||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"bucket": "",
		"exist": 0,
		"server_time": 0,
		"path": "",
		"expire": 0,
		"domain": "",
		"token": ""
	},
	"request_id": ""
}
```


## 上传成功回调


**接口地址**:`/api/file/success`


**请求方式**:`POST`


**请求数据类型**:`application/json`


**响应数据类型**:`application/json`


**接口描述**:需要 `token`。


**请求示例**:


```javascript
{
  "content": [
    {
      "file_key": "",
      "path": ""
    }
  ]
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|uploadSuccessBo|上传成功回调|body|true|UploadSuccessBo|UploadSuccessBo|
|&emsp;&emsp;content|成功文件列表||true|array|UploadSuccessItemBo|
|&emsp;&emsp;&emsp;&emsp;file_key|文件唯一 hash||false|string||
|&emsp;&emsp;&emsp;&emsp;path|文件路径（相对或绝对）||false|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- |
|200|OK|RResultVoBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- |
|timestamp|服务端时间戳UTC毫秒|integer(int64)|integer(int64)|
|code|状态码(0-成功，1-失败),可用值:0,1|integer(int32)|integer(int32)|
|msg|返回信息|string||
|data||ResultVoBoolean|ResultVoBoolean|
|&emsp;&emsp;result|结果|boolean||
|request_id|请求ID|string||


**响应示例**:
```javascript
{
	"timestamp": 0,
	"code": 0,
	"msg": "",
	"data": {
		"result": true
	},
	"request_id": ""
}
```
