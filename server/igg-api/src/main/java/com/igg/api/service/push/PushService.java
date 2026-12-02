package com.igg.api.service.push;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.push.UserQueryRedisReq;
import com.igg.api.domain.vo.push.NoticeEventVo;
import com.igg.api.domain.vo.push.PushContext;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.user.UserEsService;
import com.igg.api.utils.DomainUtil;
import com.igg.api.utils.PushUtils;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.domain.push.SimpleUserInfo;
import com.igg.common.core.enums.PlatformEnum;
import com.igg.common.core.enums.YesOrNoEnum;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.enums.push.PushNoticeTypeEnum;
import com.igg.common.core.exception.IGGException;
import com.igg.common.core.exception.IGGExceptionCode;
import com.igg.common.core.utils.PushMessageUtils;
import com.igg.common.core.utils.ToolUtils;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.mybatis.domain.push.NoticeConf;
import com.igg.mybatis.domain.push.NoticeContent;
import com.igg.mybatis.domain.push.NoticeVideo;
import com.igg.redis.utils.ICMessageUtils;
import com.igg.redis.utils.PushQueueUtils;
import com.igg.redis.utils.QueueUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 业务推送：事件入队 / doPush / HOT·EDGING·RECALL（对齐 app-vd 裁剪）
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class PushService {

    private static final int BATCH_TOKEN_SIZE = 95;
    /** 试推固定间隔（对齐 AVM PushTools） */
    private static final int TEST_SEND_INTERVAL = 100;
    /** 召回：固定只推约 1 天未活跃用户（lastTime 毫秒） */
    private static final long RECALL_INACTIVE_MS = 86_400_000L;
    private static final DateTimeFormatter DAYTH_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PackageConfigService packageConfigService;
    private final NoticeContentService noticeContentService;
    private final NoticeVideoService noticeVideoService;
    private final NoticeConfService noticeConfService;
    private final PushUserService pushUserService;
    private final UserEsService userEsService;
    private final PushStatService pushStatService;
    private final ICMessageUtils icMessageUtils;

    public void pushNoticeEventToQueue(NoticeEventVo event) {
        if (event == null || event.getNoticeConf() == null) {
            return;
        }
        if (event.getCreateTime() == null) {
            event.setCreateTime(ToolUtils.getCurrentTime());
        }
        boolean ok = QueueUtils.addQueueObject(RedisConstant.PUSH_NOTICE_EVENT_LIST, event);
        if (!ok) {
            log.error("[push] event enqueue failed packageId={}", event.getNoticeConf().getPackageId());
        }
    }

    public NoticeEventVo popNoticeEventFromQueue() {
        NoticeEventVo event = QueueUtils.getQueueObject(RedisConstant.PUSH_NOTICE_EVENT_LIST);
        if (event != null) {
            event.setPopTime(System.currentTimeMillis());
        }
        return event;
    }

    public long getNoticeEventQueueLen() {
        try {
            return QueueUtils.getClient().getBlockingQueue(RedisConstant.PUSH_NOTICE_EVENT_LIST).size();
        } catch (Exception e) {
            log.warn("[push] event queue len error: {}", e.getMessage());
            return 0L;
        }
    }

    public void doPush(NoticeEventVo event) {
        if (event == null || event.getNoticeConf() == null) {
            return;
        }
        NoticeConf conf = event.getNoticeConf();
        String packageId = conf.getPackageId();
        PushDataTypeEnum dataType = PushDataTypeEnum.getByCode(conf.getPushDataType());
        if (dataType == null) {
            log.error("[push] doPush unknown pushDataType packageId={} type={}", packageId, conf.getPushDataType());
            return;
        }

        long targetUserSize = pushUserService.getQueueLength(packageId);
        if (targetUserSize <= 0) {
            log.warn("[push] doPush empty user queue packageId={} type={}", packageId, dataType.getMessage());
            return;
        }

        UserQueryRedisReq query = PushUtils.buildUserQueryRedisReq(conf);
        query.setQueueKey(pushUserService.getQueueKey(packageId));
        applyRecallUserFilter(dataType, query);
        PushContext ctx = buildPushContext(conf, targetUserSize);

        switch (dataType) {
            case HOT -> pushForHot(ctx, query);
            case EDGING -> pushForEdging(ctx, query);
            case RECALL -> pushForRecall(ctx, query);
            default -> log.error("[push] doPush unsupported type packageId={} type={}",
                packageId, dataType.getMessage());
        }
        log.info("[push] doPush done packageId={} type={}", packageId, dataType.getMessage());
    }

    /**
     * 指定用户试推（不查 notice_conf；isTest 直查用户；按 pushDataType 走分支）
     *
     * @param noticeType 可选，默认通知
     */
    public int pushToUser(Long userId, Integer pushDataType, Integer noticeType) {
        if (userId == null || userId <= 0) {
            throw new IGGException(IGGExceptionCode.REQUEST_PARAM_ERROR, "userId 无效");
        }
        PushDataTypeEnum dataType = PushDataTypeEnum.getByCode(pushDataType);
        if (dataType == null) {
            throw new IGGException(IGGExceptionCode.REQUEST_PARAM_ERROR, "pushDataType 无效");
        }

        UserEsEntity user = userEsService.findById(userId);
        if (user == null) {
            throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND, "用户不存在");
        }
        if (StrUtil.isBlank(user.getFcmToken())) {
            throw new IGGException(IGGExceptionCode.REQUEST_PARAM_ERROR, "用户无 fcmToken");
        }

        PushContext ctx = buildTestPushContext(user, dataType, noticeType);
        UserQueryRedisReq query = UserQueryRedisReq.builder()
            .pushDataType(dataType.getCode())
            .isTest(YesOrNoEnum.YES.getCode())
            .testUserId(String.valueOf(userId))
            .pageSize(1)
            .build();

        int sent = switch (dataType) {
            case HOT -> pushForHot(ctx, query);
            case EDGING -> pushForEdging(ctx, query);
            case RECALL -> pushForRecall(ctx, query);
        };
        if (sent <= 0) {
            throw new IGGException(IGGExceptionCode.REQUEST_PARAM_ERROR,
                "试推未入队：无可用文案/视频或选人失败");
        }
        return sent;
    }

    /** 热门视频：文案 + 强制视频 */
    public int pushForHot(PushContext ctx, UserQueryRedisReq query) {
        return pushWithRequiredVideo(ctx, query, PushDataTypeEnum.HOT);
    }

    /** 擦边视频：文案 + 强制视频 */
    public int pushForEdging(PushContext ctx, UserQueryRedisReq query) {
        return pushWithRequiredVideo(ctx, query, PushDataTypeEnum.EDGING);
    }

    /**
     * 召回推送：仅文案；图用 content.image；不读视频池。
     * 选人固定 maxLastTime = now - 1d（毫秒），不用 active_days。
     */
    public int pushForRecall(PushContext ctx, UserQueryRedisReq query) {
        long start = System.currentTimeMillis();
        String packageId = ctx.getPackageId();
        PushDataTypeEnum dataType = PushDataTypeEnum.RECALL;
        List<NoticeContent> contentPool = noticeContentService.queryList(packageId, dataType.getCode());
        if (CollUtil.isEmpty(contentPool)) {
            log.warn("[push] recall empty content packageId={}", packageId);
            return 0;
        }

        String requestId = PushUtils.getRequestId(dataType);
        int sendUserCount = 0;
        while (true) {
            List<UserEsEntity> users = pushUserService.queryTargetUsers(query);
            if (CollUtil.isEmpty(users)) {
                break;
            }
            Map<String, List<UserEsEntity>> byLang = groupByAppLang(users);
            for (Map.Entry<String, List<UserEsEntity>> entry : byLang.entrySet()) {
                String lang = entry.getKey();
                List<UserEsEntity> group = entry.getValue();
                NoticeContent content = randomContent(contentPool);
                String title = resolveLangText(content.getTitle(), lang);
                String body = resolveLangText(content.getBody(), lang);
                if (StrUtil.isBlank(title) || StrUtil.isBlank(body)) {
                    continue;
                }
                String imageUrl = "";
                if (StrUtil.isNotBlank(content.getImage())) {
                    imageUrl = DomainUtil.replaceGcsDomain(content.getImage(), ctx.getGcsDomain());
                }
                Map<String, String> data = buildBizData(ctx, content, null, false);
                batchSendPush(requestId, packageId, title, body, imageUrl, data,
                    ctx.getMsgChannel(), ctx.getMsgType(), ctx.getSendInterval(), group);
                sendUserCount += group.size();
            }
            if (YesOrNoEnum.YES.getCode().equals(query.getIsTest())
                || users.size() < query.getPageSize()) {
                break;
            }
        }
        if (sendUserCount > 0) {
            pushStatService.increaseUserCount(packageId, dataType.getCode(), sendUserCount);
        }
        log.info("[push] recall done packageId={} target={} sent={} costMs={}",
            packageId, ctx.getTargetUserSize(), sendUserCount, System.currentTimeMillis() - start);
        return sendUserCount;
    }

    /**
     * HOT / EDGING：文案池 + 视频池均必需；图与 link_url 来自视频。
     */
    private int pushWithRequiredVideo(PushContext ctx, UserQueryRedisReq query, PushDataTypeEnum dataType) {
        long start = System.currentTimeMillis();
        String packageId = ctx.getPackageId();
        List<NoticeContent> contentPool = noticeContentService.queryList(packageId, dataType.getCode());
        if (CollUtil.isEmpty(contentPool)) {
            log.warn("[push] empty content packageId={} type={}", packageId, dataType.getMessage());
            return 0;
        }
        List<NoticeVideo> videoPool = noticeVideoService.queryList(packageId, dataType.getCode());
        if (CollUtil.isEmpty(videoPool)) {
            log.warn("[push] empty video packageId={} type={}", packageId, dataType.getMessage());
            return 0;
        }

        String requestId = PushUtils.getRequestId(dataType);
        int sendUserCount = 0;
        while (true) {
            List<UserEsEntity> users = pushUserService.queryTargetUsers(query);
            if (CollUtil.isEmpty(users)) {
                break;
            }
            Map<String, List<UserEsEntity>> byLang = groupByAppLang(users);
            for (Map.Entry<String, List<UserEsEntity>> entry : byLang.entrySet()) {
                String lang = entry.getKey();
                List<UserEsEntity> group = entry.getValue();
                NoticeContent content = randomContent(contentPool);
                NoticeVideo video = randomVideo(videoPool);
                String title = resolveLangText(content.getTitle(), lang);
                String body = resolveLangText(content.getBody(), lang);
                if (StrUtil.isBlank(title) || StrUtil.isBlank(body)) {
                    continue;
                }
                String imageUrl = "";
                if (StrUtil.isNotBlank(video.getImageUrl())) {
                    imageUrl = DomainUtil.replaceGcsDomain(video.getImageUrl(), ctx.getGcsDomain());
                }
                Map<String, String> data = buildBizData(ctx, content, video, true);
                batchSendPush(requestId, packageId, title, body, imageUrl, data,
                    ctx.getMsgChannel(), ctx.getMsgType(), ctx.getSendInterval(), group);
                sendUserCount += group.size();
            }
            if (YesOrNoEnum.YES.getCode().equals(query.getIsTest())
                || users.size() < query.getPageSize()) {
                break;
            }
        }
        if (sendUserCount > 0) {
            pushStatService.increaseUserCount(packageId, dataType.getCode(), sendUserCount);
        }
        log.info("[push] {} done packageId={} target={} sent={} costMs={}",
            dataType.name(), packageId, ctx.getTargetUserSize(), sendUserCount,
            System.currentTimeMillis() - start);
        return sendUserCount;
    }

    private static void applyRecallUserFilter(PushDataTypeEnum dataType, UserQueryRedisReq query) {
        if (dataType != PushDataTypeEnum.RECALL || query == null) {
            return;
        }
        // 固定：约 1 天未活跃（ES lastTime 为毫秒）
        query.setMaxLastTime(System.currentTimeMillis() - RECALL_INACTIVE_MS);
    }

    private static NoticeContent randomContent(List<NoticeContent> pool) {
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    private static NoticeVideo randomVideo(List<NoticeVideo> pool) {
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    private static String resolveLangText(String multiLangJson, String lang) {
        String text = ToolUtils.getMutiLangText(multiLangJson, lang);
        if (StrUtil.isBlank(text)) {
            text = ToolUtils.getMutiLangText(multiLangJson, BaseConstant.APP_LANG_DEFAULT);
        }
        return text;
    }

    /**
     * 业务推送日统计汇总（按包 × PushDataType；读 Redis 昨日日统计并发 IC）
     */
    public void bizPushMonitor() {
        int dayth = PushStatService.yesterdayDayth();
        Map<String, String> packageLabels = listPackageLabels();
        if (packageLabels.isEmpty()) {
            log.info("[push-stats] no packageId, skip dayth={}", dayth);
            return;
        }
        StringBuilder all = new StringBuilder();
        all.append("### [业务推送日统计] ").append(formatDaythDate(dayth)).append(" ###\n");
        boolean any = false;
        for (Map.Entry<String, String> entry : packageLabels.entrySet()) {
            String packageId = entry.getKey();
            StringBuilder pkgBlock = new StringBuilder();
            for (PushDataTypeEnum type : PushDataTypeEnum.values()) {
                Map<String, Integer> stat = pushStatService.getDailyStat(packageId, type.getCode(), dayth);
                int userCount = pushStatService.getField(stat, PushStatService.FIELD_USER_COUNT);
                int pushCount = pushStatService.getField(stat, PushStatService.FIELD_PUSH_COUNT);
                if (userCount + pushCount <= 0) {
                    continue;
                }
                any = true;
                pkgBlock.append(String.format(
                    "业务类型: %s, 入队用户: %d, 通道下发: %d\n",
                    type.getMessage(), userCount, pushCount));
            }
            if (!pkgBlock.isEmpty()) {
                all.append("\n[").append(entry.getValue()).append("]\n").append(pkgBlock);
            }
        }
        if (!any) {
            all.append("昨日无业务推送统计数据\n");
        }
        String msg = all.toString();
        log.info("[push-stats] {}", msg.replace('\n', ' '));
        icMessageUtils.asyncSendDefUserAndRoom(msg);
    }

    /**
     * dayth = (ts+86399)/86400 与日历日差 1；展示用 dayth-1 的 epoch day。
     */
    private static String formatDaythDate(int dayth) {
        return LocalDate.ofEpochDay(Math.max(dayth - 1L, 0L)).format(DAYTH_DATE_FMT);
    }

    /**
     * packageId → 展示名（有别名则「别名(id)」，否则 id）
     */
    private Map<String, String> listPackageLabels() {
        Map<String, String> labels = new HashMap<>();
        List<PackageConfig> list = packageConfigService.list();
        if (CollUtil.isEmpty(list)) {
            return labels;
        }
        for (PackageConfig cfg : list) {
            if (cfg == null || StrUtil.isBlank(cfg.getPackageId())) {
                continue;
            }
            String packageId = cfg.getPackageId().trim();
            String alias = StrUtil.trim(cfg.getPackageAlias());
            labels.put(packageId, StrUtil.isNotBlank(alias) ? alias + "(" + packageId + ")" : packageId);
        }
        return labels;
    }

    public void batchSendPush(String requestId, String packageId,
                              String title, String body, String image, Map<String, String> data,
                              String msgChannel, String msgType, Integer sendInterval,
                              List<UserEsEntity> users) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        Map<String, String> payload = data == null ? new HashMap<>() : new HashMap<>(data);
        enrichTitleBody(payload, msgChannel, title, body, image);

        int interval = sendInterval == null ? 0 : sendInterval;
        for (int i = 0; i < users.size(); i += BATCH_TOKEN_SIZE) {
            List<UserEsEntity> batch = users.subList(i, Math.min(i + BATCH_TOKEN_SIZE, users.size()));
            sendPush(requestId, packageId, title, body, image, payload, batch, msgChannel, msgType);
            if (interval > 0 && i + BATCH_TOKEN_SIZE < users.size()) {
                PushUtils.threadSleep(interval);
            }
        }
    }

    private void sendPush(String requestId, String packageId,
                          String title, String body, String image, Map<String, String> data,
                          List<UserEsEntity> users, String msgChannel, String msgType) {
        PushMessage message = new PushMessage();
        message.setRequestId(StrUtil.blankToDefault(requestId,
            PushUtils.getRequestId(PushDataTypeEnum.HOT)));
        message.setChannel(msgChannel);
        message.setPushType(PushMessageUtils.MSG_PUSH_TYPE_MULTI);
        message.setMsgType(StrUtil.blankToDefault(msgType, PushMessageUtils.MSG_TYPE_NOTIFICATION));
        message.setPackageId(packageId);
        message.setTimestamp(System.currentTimeMillis());
        message.setTtl(6L * 3600 * 1000);
        message.setPriorityType("high");
        message.setTitle(title);
        message.setBody(body);
        message.setImgUrl(image);
        message.setData(new HashMap<>(data));
        message.setReportFlag(1);

        if (PushMessageUtils.MSG_CHANNEL_APNS.equals(msgChannel)) {
            message.setContentAvailable(false);
            message.setInterruptionLevel("1");
            message.setSound("default");
        }

        List<String> tokens = new ArrayList<>(users.size());
        List<SimpleUserInfo> infos = new ArrayList<>(users.size());
        for (UserEsEntity user : users) {
            if (user == null || StrUtil.isBlank(user.getFcmToken())) {
                continue;
            }
            tokens.add(user.getFcmToken());
            infos.add(toSimpleUserInfo(user));
        }
        if (tokens.isEmpty()) {
            return;
        }
        message.setTokenList(tokens);
        message.setSimpleUserInfoList(infos);
        PushQueueUtils.sendPush(message);
    }

    private PushContext buildPushContext(NoticeConf conf, long targetUserSize) {
        String packageId = conf.getPackageId();
        String packageName = packageConfigService.getPackageName(packageId);
        PackageConfig packageConfig = StrUtil.isBlank(packageName)
            ? null : packageConfigService.getPackageConfig(packageName);
        String gcsDomain = packageConfig == null ? "" : StrUtil.blankToDefault(packageConfig.getGcsDomain(), "");

        String msgType = PushMessageUtils.MSG_TYPE_NOTIFICATION;
        if (PushNoticeTypeEnum.TRANSMISSION.getCode().equals(conf.getNoticeType())) {
            msgType = PushMessageUtils.MSG_TYPE_TRANSMISSION;
        }
        String msgChannel = PushMessageUtils.MSG_CHANNEL_FCM;
        if (packageConfig != null && Objects.equals(packageConfig.getPlatform(), PlatformEnum.IOS.getCode())) {
            msgChannel = PushMessageUtils.MSG_CHANNEL_APNS;
        }

        PushContext ctx = new PushContext();
        ctx.setPackageId(packageId);
        ctx.setGcsDomain(gcsDomain);
        ctx.setTargetUserSize(targetUserSize);
        ctx.setMsgType(msgType);
        ctx.setMsgChannel(msgChannel);
        ctx.setSendInterval(conf.getSendInterval() == null ? 0 : conf.getSendInterval());
        ctx.setNoticeType(conf.getNoticeType());
        ctx.setPushDataType(conf.getPushDataType());
        return ctx;
    }

    /**
     * 试推上下文（对齐 AVM PushTools#buildPushContext，不依赖 notice_conf）
     */
    private PushContext buildTestPushContext(UserEsEntity user, PushDataTypeEnum dataType, Integer noticeType) {
        Integer notice = noticeType != null ? noticeType : PushNoticeTypeEnum.NOTIFICATION.getCode();

        String packageName = user.getPackageName();
        PackageConfig packageConfig = StrUtil.isBlank(packageName)
            ? null : packageConfigService.getPackageConfig(packageName);
        String packageId = StrUtil.blankToDefault(user.getPackageId(),
            packageConfig == null ? "" : StrUtil.blankToDefault(packageConfig.getPackageId(), ""));
        if (StrUtil.isBlank(packageId) && StrUtil.isNotBlank(packageName)) {
            packageId = StrUtil.blankToDefault(packageConfigService.getPackageId(packageName), "");
        }
        if (StrUtil.isBlank(packageId)) {
            throw new IGGException(IGGExceptionCode.PACKAGE_NAME_ERROR, "无法反推用户 packageId");
        }
        if (packageConfig == null) {
            String name = packageConfigService.getPackageName(packageId);
            packageConfig = StrUtil.isBlank(name) ? null : packageConfigService.getPackageConfig(name);
        }
        String gcsDomain = packageConfig == null ? "" : StrUtil.blankToDefault(packageConfig.getGcsDomain(), "");

        String msgType = PushMessageUtils.MSG_TYPE_NOTIFICATION;
        if (PushNoticeTypeEnum.TRANSMISSION.getCode().equals(notice)) {
            msgType = PushMessageUtils.MSG_TYPE_TRANSMISSION;
        }
        String msgChannel = PushMessageUtils.MSG_CHANNEL_FCM;
        if (packageConfig != null && Objects.equals(packageConfig.getPlatform(), PlatformEnum.IOS.getCode())) {
            msgChannel = PushMessageUtils.MSG_CHANNEL_APNS;
        }

        PushContext ctx = new PushContext();
        ctx.setPackageId(packageId);
        ctx.setGcsDomain(gcsDomain);
        ctx.setTargetUserSize(1L);
        ctx.setMsgType(msgType);
        ctx.setMsgChannel(msgChannel);
        ctx.setSendInterval(TEST_SEND_INTERVAL);
        ctx.setNoticeType(notice);
        ctx.setPushDataType(dataType.getCode());
        return ctx;
    }

    /**
     * @param withVideoLink HOT/EDGING 写 link_url + video_id；RECALL 不写
     */
    private Map<String, String> buildBizData(PushContext ctx, NoticeContent content,
                                             NoticeVideo video, boolean withVideoLink) {
        PushDataTypeEnum dataType = resolveDataType(ctx);
        Map<String, String> data = new HashMap<>(12);
        data.put(PushMessageUtils.PUSH_COMMON_TYPE, PushMessageUtils.PUSH_MSG_NOTICE);
        data.put(PushMessageUtils.PUSH_COMMON_SERVER_TIME, String.valueOf(System.currentTimeMillis()));
        data.put("type", String.valueOf(dataType.getCode()));
        data.put("push_type", dataType.name());
        data.put("copy_id", content.getId() == null ? "0" : String.valueOf(content.getId()));
        data.put("push_id", content.getId() == null ? "0" : String.valueOf(content.getId()));
        data.put("notice_type", ctx.getNoticeType() == null ? "0" : String.valueOf(ctx.getNoticeType()));
        if (withVideoLink && video != null) {
            data.put("link_url", StrUtil.blankToDefault(video.getUrl(), ""));
            data.put("video_id", video.getId() == null ? "0" : String.valueOf(video.getId()));
        }
        return data;
    }

    private static PushDataTypeEnum resolveDataType(PushContext ctx) {
        if (ctx != null && ctx.getPushDataType() != null) {
            PushDataTypeEnum type = PushDataTypeEnum.getByCode(ctx.getPushDataType());
            if (type != null) {
                return type;
            }
        }
        return PushDataTypeEnum.HOT;
    }

    private static void enrichTitleBody(Map<String, String> data, String channel,
                                        String title, String body, String image) {
        data.put("title", title);
        if (PushMessageUtils.MSG_CHANNEL_APNS.equals(channel)) {
            data.put("content", body);
            if (StrUtil.isNotBlank(image)) {
                data.put("image_url", image);
            }
        } else {
            data.put("body", body);
            if (StrUtil.isNotBlank(image)) {
                data.put("image", image);
            }
        }
    }

    private static Map<String, List<UserEsEntity>> groupByAppLang(List<UserEsEntity> users) {
        Map<String, List<UserEsEntity>> map = new HashMap<>();
        for (UserEsEntity user : users) {
            String lang = StrUtil.blankToDefault(user.getAppLang(), BaseConstant.APP_LANG_DEFAULT);
            map.computeIfAbsent(lang, k -> new ArrayList<>()).add(user);
        }
        return map;
    }

    private static SimpleUserInfo toSimpleUserInfo(UserEsEntity user) {
        SimpleUserInfo info = new SimpleUserInfo();
        info.setDeviceId(user.getDeviceId());
        try {
            info.setUin(user.getId() == null ? 0 : Integer.parseInt(user.getId()));
        } catch (NumberFormatException e) {
            info.setUin(0);
        }
        info.setOs(user.getPlatform());
        info.setAppLang(user.getAppLang());
        info.setSysVersion(user.getSysVersion());
        info.setAppVersion(PushUtils.parseAppVersion(user.getAppVersion()));
        return info;
    }
}
