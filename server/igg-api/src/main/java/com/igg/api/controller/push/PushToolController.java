package com.igg.api.controller.push;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.push.PushToolRefreshBo;
import com.igg.api.domain.bo.push.PushToolTestBo;
import com.igg.api.domain.vo.push.PushToolQueueVo;
import com.igg.api.domain.vo.push.PushToolResultVo;
import com.igg.api.domain.vo.push.PushToolUserQueueItemVo;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.push.NoticeUserConfService;
import com.igg.api.service.push.PushService;
import com.igg.api.service.push.PushUserService;
import com.igg.common.core.domain.R;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.mybatis.domain.push.NoticeUserConf;
import com.igg.redis.utils.PushQueueUtils;
import com.igg.redis.utils.QueueUtils;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 业务推送 QA 工具（无鉴权；供 admin 转发调用）
 */
@Hidden
@Slf4j
@RestController
@RequestMapping("/api/push/tool")
@RequiredArgsConstructor
public class PushToolController {

    private final PushUserService pushUserService;
    private final PushService pushService;
    private final NoticeUserConfService noticeUserConfService;
    private final PackageConfigService packageConfigService;

    @SaIgnore
    @Operation(summary = "刷新指定包用户推送队列")
    @PostMapping("/refreshUserCache")
    public R<PushToolResultVo> refreshUserCache(@Validated @RequestBody PushToolRefreshBo bo) {
        long size = pushUserService.buildUserQueueCache(bo.getPackageId().trim());
        return R.ok(PushToolResultVo.builder()
            .action("refreshUserCache")
            .packageId(bo.getPackageId().trim())
            .count(size)
            .message("ok")
            .build());
    }

    @SaIgnore
    @Operation(summary = "指定用户试推（按 pushDataType 分发，isTest 直查用户）")
    @PostMapping("/testPush")
    public R<PushToolResultVo> testPush(@Validated @RequestBody PushToolTestBo bo) {
        int sent = pushService.pushToUser(bo.getUserId(), bo.getPushDataType(), bo.getNoticeType());
        return R.ok(PushToolResultVo.builder()
            .action("testPush")
            .userId(bo.getUserId())
            .count((long) sent)
            .message("ok")
            .build());
    }

    @SaIgnore
    @Operation(summary = "队列监控：全局事件/设备队列 + 启用 user_conf 各包用户队列")
    @GetMapping("/queueLen")
    public R<PushToolQueueVo> queueLen() {
        long eventLen = pushService.getNoticeEventQueueLen();
        long msgLen = 0L;
        try {
            msgLen = QueueUtils.getClient()
                .getBlockingQueue(PushQueueUtils.PUSH_MESSAGE_LIST_KEY)
                .size();
        } catch (Exception e) {
            log.warn("[push-tool] push_message_list len error: {}", e.getMessage());
        }

        List<PushToolUserQueueItemVo> userQueues = new ArrayList<>();
        List<NoticeUserConf> enabled = noticeUserConfService.listEnabled();
        if (CollUtil.isNotEmpty(enabled)) {
            for (NoticeUserConf conf : enabled) {
                if (conf == null || StrUtil.isBlank(conf.getPackageId())) {
                    continue;
                }
                String packageId = conf.getPackageId().trim();
                long len = pushUserService.getQueueLength(packageId);
                userQueues.add(PushToolUserQueueItemVo.builder()
                    .packageId(packageId)
                    .packageAlias(resolvePackageAlias(packageId))
                    .length(len)
                    .build());
            }
            userQueues.sort(Comparator.comparing(PushToolUserQueueItemVo::getPackageId,
                Comparator.nullsLast(String::compareTo)));
        }

        return R.ok(PushToolQueueVo.builder()
            .noticeEventLen(eventLen)
            .pushMessageLen(msgLen)
            .userQueues(userQueues)
            .build());
    }

    private String resolvePackageAlias(String packageId) {
        PackageConfig cfg = packageConfigService.getPackageConfig(packageId);
        if (cfg != null && StrUtil.isNotBlank(cfg.getPackageAlias())) {
            return cfg.getPackageAlias();
        }
        return packageId;
    }
}
