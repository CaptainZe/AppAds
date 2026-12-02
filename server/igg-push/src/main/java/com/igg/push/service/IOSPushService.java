package com.igg.push.service;

import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.domain.push.SimpleUserInfo;
import com.igg.common.core.utils.DateUtils;
import com.igg.push.config.FireBaseConfig;
import com.igg.push.manager.ApnsMessageManager;
import com.turo.pushy.apns.ApnsClient;
import com.turo.pushy.apns.DeliveryPriority;
import com.turo.pushy.apns.PushNotificationResponse;
import com.turo.pushy.apns.util.SimpleApnsPushNotification;
import com.turo.pushy.apns.util.TokenUtil;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RDeque;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static com.igg.common.core.constant.RedisConstant.INVALID_DEVICE_LIST_KEY;

/**
 * APNS 发送。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IOSPushService {
    private final FireBaseConfig fireBaseConfig;
    private final PushStatService pushStatService;

    /** 打破与 ApnsMessageManager 的构造循环 */
    @Lazy
    @Resource
    private ApnsMessageManager apnsMessageManager;

    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;

    private AtomicInteger sendCount;
    private AtomicInteger failCount;
    private AtomicInteger errCount;
    private AtomicLong sendCost;

    private static final Semaphore semaphore = new Semaphore(10000);

    @PostConstruct
    public void init() {
        sendCount = new AtomicInteger(0);
        failCount = new AtomicInteger(0);
        errCount = new AtomicInteger(0);
        sendCost = new AtomicLong(0L);
    }

    public void push(PushMessage messageModel) throws Exception {
        long startTime = System.currentTimeMillis();
        final String packageId = messageModel.getPackageId();
        final List<String> deviceTokens = messageModel.getTokenList();
        final List<SimpleUserInfo> simpleUserInfoList = messageModel.getSimpleUserInfoList();
        Map<String, String> data = messageModel.getData();

        if (deviceTokens == null || deviceTokens.isEmpty()) {
            log.error("APNS push skipped, tokenList empty, packageId:{}", packageId);
            return;
        }

        ApnsClient apnsClient = fireBaseConfig.getApnsClient(packageId);
        if (apnsClient == null) {
            log.error("APNS getApnsClient is null, packageId:{}", packageId);
            return;
        }
        String bundleId = fireBaseConfig.getApnsBundleId(packageId);
        if (StringUtils.isEmpty(bundleId)) {
            log.error("APNS getApnsBundleId is null, packageId:{}", packageId);
            return;
        }

        boolean multiUser = simpleUserInfoList != null && simpleUserInfoList.size() > 1;
        String sharedPayload = multiUser ? null : apnsMessageManager.genPayload(messageModel);

        long total = deviceTokens.size();
        final CountDownLatch latch = new CountDownLatch(deviceTokens.size());
        final AtomicLong successCnt = new AtomicLong(0);
        long startPushTime = System.currentTimeMillis();
        int index = 0;

        boolean silent = Boolean.TRUE.equals(messageModel.getContentAvailable())
                || (data != null && data.containsKey("content-available"));

        for (String deviceToken : deviceTokens) {
            SimpleUserInfo simpleUserInfo = null;
            if (simpleUserInfoList != null && simpleUserInfoList.size() > index) {
                simpleUserInfo = simpleUserInfoList.get(index);
            }
            final int tokenIndex = index;
            index++;

            final String deviceId = simpleUserInfo != null ? simpleUserInfo.getDeviceId() : "";
            final Integer uin = simpleUserInfo != null ? simpleUserInfo.getUin() : 0;
            final Integer os = simpleUserInfo != null ? simpleUserInfo.getOs() : 0;
            final String appLang = simpleUserInfo != null ? simpleUserInfo.getAppLang() : "";
            final Long appVersion = simpleUserInfo != null ? simpleUserInfo.getAppVersion() : 0L;
            final String sysVersion = simpleUserInfo != null ? simpleUserInfo.getSysVersion() : "";

            final String payload;
            if (multiUser) {
                payload = apnsMessageManager.genPayload(messageModel, simpleUserInfo, tokenIndex);
            } else {
                payload = sharedPayload;
            }
            if (StringUtils.isBlank(payload)) {
                latch.countDown();
                continue;
            }

            final String token = TokenUtil.sanitizeTokenString(deviceToken);
            DeliveryPriority priority = silent ? DeliveryPriority.CONSERVE_POWER : DeliveryPriority.IMMEDIATE;
            SimpleApnsPushNotification pushNotification;
            if (StringUtils.isEmpty(messageModel.getCollapseId())) {
                pushNotification = new SimpleApnsPushNotification(
                        token, bundleId, payload,
                        new Date(System.currentTimeMillis() + SimpleApnsPushNotification.DEFAULT_EXPIRATION_PERIOD_MILLIS),
                        priority);
            } else {
                pushNotification = new SimpleApnsPushNotification(
                        token, bundleId, payload,
                        new Date(System.currentTimeMillis() + SimpleApnsPushNotification.DEFAULT_EXPIRATION_PERIOD_MILLIS),
                        priority, messageModel.getCollapseId());
            }

            try {
                semaphore.acquire();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("ios push get semaphore failed, deviceToken:{}", deviceToken, e);
            }

            final Future<PushNotificationResponse<SimpleApnsPushNotification>> future =
                    apnsClient.sendNotification(pushNotification);

            sendCount.addAndGet(1);

            future.addListener((GenericFutureListener<Future<PushNotificationResponse>>) pushNotificationResponseFuture -> {
                if (future.isSuccess()) {
                    final PushNotificationResponse<SimpleApnsPushNotification> response = future.getNow();
                    if (response.isAccepted()) {
                        successCnt.incrementAndGet();
                        pushStatService.increasePushCount(packageId,
                                PushStatService.resolveBizPushType(messageModel), 1);
                        log.info("APNS > apnsPush ok! deviceId:{}, uin:{}, token:{}, payload:{}",
                                deviceId, uin, deviceToken, payload);
                    } else {
                        Date invalidTime = response.getTokenInvalidationTimestamp();
                        String deviceInfo = packageId + "|" + deviceId + "|" + uin + "|" + deviceToken;
                        String getRejectionReason = response.getRejectionReason();
                        log.error("APNS > Notification rejected by the APNs gateway: {}, pushToken:{}, device: {}, payload:{}, payload.size:{}",
                                getRejectionReason, deviceToken, deviceInfo, payload, payload.length());
                        if (invalidTime != null) {
                            log.error("APNS > and the token is invalid as of {}", response.getTokenInvalidationTimestamp());
                        }

                        if ("Unregistered".equals(getRejectionReason) || "BadDeviceToken".equals(getRejectionReason)) {
                            if (!deviceToken.isEmpty()) {
                                RDeque<String> deque = redissonClient.getDeque(INVALID_DEVICE_LIST_KEY);
                                deque.addLast(deviceInfo);
                                int invalidSize = deque.size();
                                log.info("APNS > redisTemplate rightPush({}) device: {}, invalidSize: {}",
                                        INVALID_DEVICE_LIST_KEY, deviceInfo, invalidSize);
                            }
                            failCount.addAndGet(1);
                        } else {
                            errCount.addAndGet(1);
                        }
                    }
                } else {
                    errCount.addAndGet(1);
                    log.error("APNS > send notification deviceId:{}, uin:{}, token:{} is failed {} ",
                            deviceId, uin, token, future.cause().getMessage());
                }
                latch.countDown();
                semaphore.release();
            });
        }

        try {
            latch.await(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("APNS > ios push latch await failed!", e);
        }

        long endPushTime = System.currentTimeMillis();
        long totalCost = endPushTime - startTime;
        sendCost.addAndGet(totalCost);
        log.info("APNS > apnsPush done. total:{}, success:{}, totalCost:{}ms, pushCost:{}ms",
                total, successCnt.get(), totalCost, endPushTime - startPushTime);
    }

    @Scheduled(cron = "13 0 * * * ?")
    protected void pushMonitor() {
        try {
            int sendSize = sendCount.getAndSet(0);
            int failSize = failCount.getAndSet(0);
            int errSize = errCount.getAndSet(0);
            long totalCost = sendCost.getAndSet(0L);

            String timeIdx = DateUtils.getDateHourIndex(-1);
            pushStatService.incrApnsSendCount(timeIdx, sendSize);
            pushStatService.incrApnsFailedCount(timeIdx, failSize);
            pushStatService.incrApnsErrorCount(timeIdx, errSize);
            pushStatService.incrApnsSendCost(timeIdx, totalCost);

            int avgCost = sendSize > 0 ? (int) (totalCost / sendSize) : 0;
            String message = String.format(
                    "APNS推送监控，本机上一小时推送 %d 条，失败 %d 条, 异常 %d 条, 平均耗时 %dms. timeIdx: %s",
                    sendSize, failSize, errSize, avgCost, timeIdx);
            if (errSize > 0) {
                log.error("pushMonitor APNS > {}", message);
            } else {
                log.info("pushMonitor APNS > {}", message);
            }
        } catch (Exception e) {
            log.error("APNS pushMonitor Exception: {}", e.getMessage(), e);
        }
    }
}
