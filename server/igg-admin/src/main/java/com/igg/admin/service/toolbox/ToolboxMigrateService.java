package com.igg.admin.service.toolbox;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.igg.admin.service.push.NoticeContentService;
import com.igg.admin.service.push.NoticeVideoService;
import com.igg.common.core.enums.push.NoticeEnableStatusEnum;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.domain.push.NoticeContent;
import com.igg.mybatis.domain.push.NoticeVideo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * app-vd JSON 迁移导入（不做翻译）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolboxMigrateService {

    private final NoticeContentService noticeContentService;
    private final NoticeVideoService noticeVideoService;
    private final CoverImageTransferService coverImageTransferService;

    public String importVdContents(String packageId, String jsonBody) {
        if (StrUtil.isBlank(packageId)) {
            throw new BaseException("packageId 不能为空");
        }
        JSONArray arr = parseArray(jsonBody);
        int success = 0;
        int fail = 0;
        StringBuilder msg = new StringBuilder();
        for (int i = 0; i < arr.size(); i++) {
            JSONObject row = arr.getJSONObject(i);
            try {
                String titleObj = vdLangStringToObjectJson(row.getStr("title"));
                String bodyObj = vdLangStringToObjectJson(row.getStr("body"));
                if (StrUtil.isBlank(titleObj) || StrUtil.isBlank(bodyObj) || "{}".equals(titleObj) || "{}".equals(bodyObj)) {
                    fail++;
                    msg.append("<br/>").append(fail).append("、第").append(i + 1).append("条 title/body 无效");
                    continue;
                }
                NoticeContent entity = new NoticeContent();
                entity.setPackageId(packageId.trim());
                entity.setType(row.getInt("type", PushDataTypeEnum.HOT.getCode()));
                entity.setStatus(row.getInt("status", NoticeEnableStatusEnum.ENABLE.getCode()));
                entity.setTitle(titleObj);
                entity.setBody(bodyObj);
                String image = row.getStr("image");
                if (StrUtil.isNotBlank(image)) {
                    // 文案图：导入时仅转存，不压缩；失败整条不入库
                    String uploaded = coverImageTransferService.transferUpload(image);
                    if (StrUtil.isBlank(uploaded)) {
                        fail++;
                        msg.append("<br/>").append(fail).append("、第").append(i + 1).append("条封面转存失败");
                        log.warn("importVdContents cover transfer fail, skip row={}", i);
                        continue;
                    }
                    entity.setImage(uploaded);
                } else {
                    entity.setImage("");
                }
                noticeContentService.insertOrUpdate(entity);
                success++;
            } catch (Exception e) {
                fail++;
                msg.append("<br/>").append(fail).append("、第").append(i + 1).append("条失败：").append(e.getMessage());
                log.error("importVdContents row={}", i, e);
            }
        }
        return "文案导入完成：成功 " + success + "，失败 " + fail + msg;
    }

    public String importVdVideos(String packageId, String jsonBody) {
        if (StrUtil.isBlank(packageId)) {
            throw new BaseException("packageId 不能为空");
        }
        JSONArray arr = parseArray(jsonBody);
        int success = 0;
        int fail = 0;
        StringBuilder msg = new StringBuilder();
        for (int i = 0; i < arr.size(); i++) {
            JSONObject row = arr.getJSONObject(i);
            try {
                String url = row.getStr("url");
                if (StrUtil.isBlank(url)) {
                    fail++;
                    msg.append("<br/>").append(fail).append("、第").append(i + 1).append("条 url 为空");
                    continue;
                }
                NoticeVideo entity = new NoticeVideo();
                entity.setPackageId(packageId.trim());
                entity.setType(row.getInt("type", PushDataTypeEnum.HOT.getCode()));
                entity.setStatus(row.getInt("status", NoticeEnableStatusEnum.ENABLE.getCode()));
                entity.setUrl(url.trim());
                entity.setOrderNum(row.getInt("order_num", row.getInt("orderNum", 0)));
                String imageUrl = row.getStr("image_url");
                if (StrUtil.isBlank(imageUrl)) {
                    imageUrl = row.getStr("imageUrl");
                }
                // 转存成功只写 image_url；不写 org；失败整条不入库
                entity.setOrgImageUrl("");
                if (StrUtil.isNotBlank(imageUrl)) {
                    String uploaded = coverImageTransferService.transferUpload(imageUrl);
                    if (StrUtil.isBlank(uploaded)) {
                        fail++;
                        msg.append("<br/>").append(fail).append("、第").append(i + 1).append("条封面转存失败");
                        log.warn("importVdVideos cover transfer fail, skip row={}", i);
                        continue;
                    }
                    entity.setImageUrl(uploaded);
                } else {
                    entity.setImageUrl("");
                }
                noticeVideoService.insertOrUpdate(entity);
                success++;
            } catch (Exception e) {
                fail++;
                msg.append("<br/>").append(fail).append("、第").append(i + 1).append("条失败：").append(e.getMessage());
                log.error("importVdVideos row={}", i, e);
            }
        }
        return "视频导入完成：成功 " + success + "，失败 " + fail + msg;
    }

    private static JSONArray parseArray(String jsonBody) {
        if (StrUtil.isBlank(jsonBody)) {
            throw new BaseException("JSON 不能为空");
        }
        try {
            return JSONUtil.parseArray(jsonBody.trim());
        } catch (Exception e) {
            throw new BaseException("JSON 必须是数组");
        }
    }

    /**
     * VD: title 为字符串，内容是 [{"lang":"default","text":"..."}]
     * → AppAds object {"default":"..."}
     */
    static String vdLangStringToObjectJson(String raw) {
        if (StrUtil.isBlank(raw)) {
            return "{}";
        }
        String s = raw.trim();
        JSONArray arr;
        try {
            if (s.startsWith("[")) {
                arr = JSONUtil.parseArray(s);
            } else if (s.startsWith("{")) {
                // 已是 object
                return s;
            } else {
                arr = JSONUtil.parseArray(s);
            }
        } catch (Exception e) {
            log.warn("vdLangStringToObjectJson parse fail", e);
            return "{}";
        }
        JSONObject obj = new JSONObject();
        for (int i = 0; i < arr.size(); i++) {
            JSONObject item = arr.getJSONObject(i);
            if (item == null) {
                continue;
            }
            String lang = item.getStr("lang");
            String text = item.getStr("text");
            if (StrUtil.isNotBlank(lang) && text != null) {
                obj.set(lang, text);
            }
        }
        return obj.toString();
    }
}
