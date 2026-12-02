package com.igg.push.service;

import jakarta.annotation.Resource;
import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidFcmOptions;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.ApnsConfig;
import com.google.firebase.messaging.Aps;
import com.google.firebase.messaging.ApsAlert;
import com.google.firebase.messaging.BatchResponse;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MulticastMessage;
import com.google.firebase.messaging.Notification;
import com.google.firebase.messaging.SendResponse;
import com.google.firebase.messaging.TopicManagementResponse;
import com.igg.common.core.domain.push.PushMessage;
import com.igg.common.core.domain.push.SimpleUserInfo;
import com.igg.common.core.utils.DateUtils;
import com.igg.push.config.FireBaseConfig;
import com.igg.push.constant.BaseConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RDeque;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static com.igg.common.core.constant.RedisConstant.INVALID_DEVICE_LIST_KEY;

/**
 * FirebaseService
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FirebaseService {
    private final FireBaseConfig fireBaseConfig;
    private final PushStatService pushStatService;
    @Resource(name = "redisQueue")
    private RedissonClient redissonClient;
    @Value("${spring.profiles.active}")
    private String active;
    /** 本机小时内计数，整点 flush 到 Redis */
    private AtomicInteger sendCount;
    private AtomicInteger failCount;
    private AtomicInteger errCount;
    private AtomicInteger multipleSendCount;
    private AtomicLong multipleSendCost;

    @PostConstruct
    public void init() {
        sendCount = new AtomicInteger(0);
        failCount = new AtomicInteger(0);
        errCount = new AtomicInteger(0);
        multipleSendCount = new AtomicInteger(0);
        multipleSendCost = new AtomicLong(0L);
    }
    /**
     * 根据包获取对应配。
     */
    public FirebaseMessaging getFirebase(String packageId) {
        return fireBaseConfig.getFirebaseMessaging(packageId);
    }
    /**
     * FCM 通知
     */
    public int notification(PushMessage model) {
        String title = model.getTitle();
        String body = model.getBody();
        String image = model.getImgUrl();
        String token = model.getTokenList().getFirst();
        long ttl = model.getTtl();
        String priorityType = model.getPriorityType();
        Map<String, String> data = model.getData();
        String msgType = model.getMsgType();
        List<SimpleUserInfo> simpleUserInfos = model.getSimpleUserInfoList();

        String deviceInfo = "";
        if (!CollectionUtils.isEmpty(simpleUserInfos)) {
            deviceInfo = model.getPackageId() + "|" + simpleUserInfos.getFirst().getDeviceId() + "|" + simpleUserInfos.getFirst().getUin() + "|" + token;
        }

        int ret = this.send(this.getNotificationBuilder(title, body, image, token, msgType, ttl, priorityType, data),
                model.getPackageId(), token, model.getTaskId(), deviceInfo);
        if (ret == 0) {
            pushStatService.increasePushCount(model.getPackageId(),
                    PushStatService.resolveBizPushType(data), 1);
            log.info("FCM notification send OK, packageId:{}, deviceInfo: {}, title: {}, body:{}, data:{} ",
                    model.getPackageId(), deviceInfo, title, body, data);
        }

        return ret;
    }

    /**
     * GP官方文档: https://firebase.google.com/docs/reference/fcm/rest/v1/projects.messages?hl=zh-cn#AndroidNotification
     */
    private Message getNotificationBuilder(String title, String body, String image, String token, String msgType,
                                           long ttl, String priorityType, Map<String, String> datas) {
        if (datas == null) {
            datas = new HashMap<>();
        }
        Message message;
        String fcmOption = "normalPush";
        if (datas.get("fcmOption") != null) {
            fcmOption = datas.get("fcmOption");
        }

        if(ttl <= 0L){
            ttl = 6*3600 * 1000;
        }

        if (BaseConstant.MSG_TYPE_NOTIFICATION.equals(msgType)) {
            AndroidConfig.Priority priority = AndroidConfig.Priority.NORMAL;
            if(StringUtils.isNotEmpty(priorityType)){
                if(priorityType.equals("high")){
                    priority = AndroidConfig.Priority.HIGH;
                }
            }
            message = Message.builder()
                    .setNotification(Notification.builder()
                            .setTitle(title) // 可以不设。
                            .setBody(body) // 可以不设。
                            .setImage(image) // 三个都不设置、API调用成功，手机端没消。
                            .build())
                    .setAndroidConfig(AndroidConfig.builder()
                            .setTtl(ttl)
                            .setPriority(priority)
                            .setNotification(AndroidNotification.builder()
                                    .setTitle(title) // 可以不设。
                                    .setBody(body) // 可以不设。
                                    .setImage(image)
                                    //.setTicker("my ticker 222222") // 不知道什么用
                                    //.setClickAction("") // 自定义参数，可以不经过闪屏页直接到达指定页面，目前都是通过data来传递参数（需要经过闪屏页），基本没用
                                    //.setTag("tag2") // 设置相同的tag会覆盖之前那一。
                                    //.setSound("") // 指定提示。
                                    //.setIcon("img_coupons") // 本地的文件名
                                    //.setColor("#00FF00")  // 指定图标颜色（设置了icon，这个值就无效了）
                                    //.setBodyLocalizationKey("App_OffLineNews_PushContent") // 本地的文案ID，如果设置了body该参数不生效 如果本地没有这个ID就是空白
                                    //.addAllBodyLocalizationArgs(locArgs) // 本地的文案ID的动态参。
                                    //.setTitleLocalizationKey("App_OffLineNews_PushContent") // 。BodyLocalizationKey
                                    //.addAllTitleLocalizationArgs(locArgs) // 。BodyLocalizationKey
                                    //.setEventTimeInMillis(System.currentTimeMillis() - 86400*1000L) // 会改变标题后的时。
                                    //.setPriority(AndroidNotification.Priority.HIGH) // 没发现什么不。
                                    //.setVisibility(AndroidNotification.Visibility.SECRET) // 没发现什么不。
                                    //.setNotificationCount(0) // 可以控制未读角标，注意是在原来的数字基本上加上这个值。用户打开APP不会清空，只有是操作了通知清除才会清空角标
                                    //.setSticky(true) // 设置为true之后，用户点击这条消息打开APP，这条消息在列表不会消失
                                    .build())
                            .setFcmOptions(AndroidFcmOptions.withAnalyticsLabel(fcmOption))
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder().
                                    setAlert(ApsAlert.builder().setTitle(title).setBody(body).build())
                                    .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                                    .build())
                            .build())
                    .putAllData(datas)
                    .setToken(token)
                    .build();
        } else { // 安卓透传只要传自定义data部分
            if (datas != null) {
                if (!datas.containsKey("title") && StringUtils.isNotEmpty(title)) {
                    datas.put("title", title);
                }
                if (!datas.containsKey("body") && StringUtils.isNotEmpty(body)) {
                    datas.put("body", body);
                }
                if (!datas.containsKey("image") && StringUtils.isNotEmpty(image)) {
                    datas.put("image", image);
                }
            }
            AndroidConfig.Priority priority = AndroidConfig.Priority.HIGH;
            if(StringUtils.isNotEmpty(priorityType)){
                if(priorityType.equals("normal")){
                    priority = AndroidConfig.Priority.NORMAL;
                }
            }

            message = Message.builder()
                    .setAndroidConfig(AndroidConfig.builder()
                            .setTtl(ttl)
                            .setPriority(priority)
                            .setFcmOptions(AndroidFcmOptions.withAnalyticsLabel(fcmOption))
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder().
                                    setAlert(ApsAlert.builder().setTitle(title).setBody(body).build())
                                    .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                                    .build())
                            .build())
                    .putAllData(datas)
                    .setToken(token)
                    .build();
        }
        return message;
    }

    private int send(Message message, String packageId, String token, String taskId, String deviceInfo) {
        FirebaseMessaging messaging = getFirebase(packageId);
        if (messaging == null) {
            log.error("FCM send skipped, FirebaseMessaging is null, packageId:{}, device:{}", packageId, deviceInfo);
            errCount.addAndGet(1);
            return -1;
        }
        String response;
        try {
            sendCount.addAndGet(1);
            response = messaging.send(message);
            log.info("FCM->FirebaseMessaging.send, device: {}, token: {}, response:{} ", deviceInfo, token, response);
        } catch (FirebaseMessagingException e) {
            if (e.getMessagingErrorCode().name().equals("UNREGISTERED") ||
                    (e.getMessagingErrorCode().name().equals("INVALID_ARGUMENT") && e.getMessage().contains("registration token is not a valid"))) {
                log.error(" FCM > send failed UNREGISTERED, device: {}, token:{}, error: {}, {}",
                        deviceInfo, token, e.getMessagingErrorCode(), e.getMessage());
                if (StringUtils.isNotEmpty(deviceInfo)) {
                    RDeque<String> deque = redissonClient.getDeque(INVALID_DEVICE_LIST_KEY);
                    deque.addLast(deviceInfo);
                    int invalidSize = deque.size();
                    log.info(" FCM > redisTemplate rightPush({}) device: {}, invalidSize: {}",
                            INVALID_DEVICE_LIST_KEY, deviceInfo, invalidSize);
                }
                failCount.addAndGet(1);
            } else {
                log.error(" FCM > send failed OTHER, device: {}, token:{}, error: {}, {}",
                        deviceInfo, token, e.getMessagingErrorCode(), e.getMessage());
                errCount.addAndGet(1);
            }
            return -1;
        }
        return 0;
    }

    /**
     * 通用消息推。 向多个用户推。
     */
    public void messageToMultiple(PushMessage model) throws FirebaseMessagingException {
        String requestId = model.getRequestId();
        String title = model.getTitle();
        String body = model.getBody();
        String image = model.getImgUrl();
        String msgType = model.getMsgType();
        String priorityType = model.getPriorityType();
        String packageId = model.getPackageId();
        long ttl = model.getTtl();
        long beginTime = System.currentTimeMillis();
        List<String> registrationTokens = model.getTokenList();
        if (CollectionUtils.isEmpty(registrationTokens)) {
            log.error("FCM messageToMultiple fail. TokenList is empty. do nothing...");
            return;
        }

        Map<String, String> datas = model.getData();
        if (datas == null) {
            datas = new HashMap<>();
        }

        if (StringUtils.isEmpty(requestId)) {
            requestId = "Id" + System.currentTimeMillis();
        }

        List<String> sendTokens = new ArrayList<>();
        Map<String, SimpleUserInfo> simpleUserInfoMap = new HashMap<>();
        List<SimpleUserInfo> simpleUserInfos = model.getSimpleUserInfoList();
        if (!CollectionUtils.isEmpty(simpleUserInfos) && (registrationTokens.size()==simpleUserInfos.size())) {
            for (int i=0; i<registrationTokens.size(); i++) {
                String tokenTmp = registrationTokens.get(i);
                if (simpleUserInfoMap.get(tokenTmp)!=null) {
                    log.info("FCM messageToMultiple filter, pushUin:{}, filterUin:{}",
                            simpleUserInfoMap.get(tokenTmp).getUin(), simpleUserInfos.get(i).getUin());
                    continue;
                }
                sendTokens.add(tokenTmp);
                SimpleUserInfo simpleUserInfo = simpleUserInfos.get(i);
                simpleUserInfoMap.putIfAbsent(tokenTmp, simpleUserInfo);
            }
        }
        else {
            log.error("FCM messageToMultiple send, requestId:{}, packageId:{}, 请求数据异常. userSize: {}, tokenSize: {}",
                    requestId, model.getPackageId(), simpleUserInfos==null?0:simpleUserInfos.size(), registrationTokens.size());
        }

        if (sendTokens.isEmpty()) {
            log.error("FCM messageToMultiple send sendTokens is empty! userSize: {}", simpleUserInfos==null?0:simpleUserInfos.size());
            return;
        }

        String fcmOption = "";
        if (!CollectionUtils.isEmpty(datas)) {
            if (datas.get("fcmOption") != null) {
                fcmOption = datas.get("fcmOption");
            }
        }

        MulticastMessage message = this.getMulticastBuilder(title, body, image, msgType, ttl, priorityType, datas)
                .addAllTokens(sendTokens)
                .build();

        log.info("FCM messageToMultiple send, requestId:{}, packageId:{}, reqTokenSize: {}, sendTokenSize:{}, title: {}, body:{}, data:{} ",
                requestId, model.getPackageId(), registrationTokens.size(), sendTokens.size(), title, body, datas);

        int failedTokenCount = 0;
        int pushStatCount = 0;

        FirebaseMessaging messaging = getFirebase(model.getPackageId());
        if (messaging == null) {
            log.error("FCM messageToMultiple skipped, FirebaseMessaging is null, packageId:{}, tokenSize:{}",
                    model.getPackageId(), sendTokens.size());
            errCount.addAndGet(sendTokens.size());
            return;
        }
        sendCount.addAndGet(sendTokens.size());
        BatchResponse response;
        try {
            response = messaging.sendEachForMulticast(message);
        } catch (Exception e) {
            log.error("messageToMultiple tokenSize: {}, Exception: {}", sendTokens.size(), e.getMessage());
            errCount.addAndGet(sendTokens.size());
            return;
        }

        if (response == null) {
            log.error("messageToMultiple tokenSize: {}, response is nullptr.", sendTokens.size());
            errCount.addAndGet(sendTokens.size());
            return;
        }

        List<SendResponse> responses = response.getResponses();
        for (int i = 0; i < responses.size(); i++) {
            String token = sendTokens.get(i);
            SimpleUserInfo simpleUserInfo = simpleUserInfoMap.get(token);

            if (!responses.get(i).isSuccessful()) {
                failedTokenCount++;

                FirebaseMessagingException e = responses.get(i).getException();

                String deviceInfo = "";
                if (simpleUserInfo!=null) {
                    String deviceId = simpleUserInfo.getDeviceId();
                    Integer uin = simpleUserInfo.getUin();
                    deviceInfo = packageId + "|" + deviceId + "|" + uin + "|" + token;
                }

                boolean isBadToken = false;
                if (e.getMessagingErrorCode() != null) {
                    if ("UNREGISTERED".equals(e.getMessagingErrorCode().name())) {
                        isBadToken = true;
                    } else if ("INVALID_ARGUMENT".equals(e.getMessagingErrorCode().name())
                            && (e.getMessage() != null)
                            && e.getMessage().contains("registration token is not a valid")) {
                        isBadToken = true;
                    }
                }

                if (isBadToken) {
                    log.error("(Multiple)  FCM send failed , requestId:{}, device: {}, token:{}, error: {}, {}",
                            requestId, deviceInfo, token, e.getMessagingErrorCode(), e.getMessage());
                    if (StringUtils.isNotEmpty(deviceInfo)) {
                        RDeque<String> deque = redissonClient.getDeque(INVALID_DEVICE_LIST_KEY);
                        deque.addLast(deviceInfo);
                        int invalidSize = deque.size();
                        log.info(" FCM > redisTemplate rightPush({}) device: {}, invalidSize: {}",
                                INVALID_DEVICE_LIST_KEY, deviceInfo, invalidSize);
                    }
                    failCount.addAndGet(1);
                } else {
                    log.error("(Multiple)  FCM send failed OTHER, requestId:{}, device: {}, token:{}, error: {}, {}",
                            requestId, deviceInfo, token, e.getMessagingErrorCode(), e.getMessage());
                    errCount.addAndGet(1);
                }
            } else if (model.needReport()) {
                pushStatCount++;
                if (!"prod".equals(active)) {
                    if (simpleUserInfo != null) {
                        log.info("FCM messageToMultiple requestId:{} notice success, uin:{}. deviceId:{}, token:{}",
                                requestId, simpleUserInfo.getUin(), simpleUserInfo.getDeviceId(), token);
                    } else {
                        log.info("FCM messageToMultiple requestId:{} notice success, token:{} but simpleUserInfo is null",
                                requestId, token);
                    }
                }
            }
        }

        long cost = System.currentTimeMillis() - beginTime;
        multipleSendCount.addAndGet(1);
        multipleSendCost.addAndGet(cost);

        if (response.getSuccessCount() > 0) {
            pushStatService.increasePushCount(packageId,
                    PushStatService.resolveBizPushType(datas), response.getSuccessCount());
        }

        log.info("FCM messageToMultiple packageId:{}, requestId:{}, fcmOption:{}, sendTokenSize:{}, SuccessCount:{}, FailureCount:{}, pushStatCount:{}, failedTokenCount:{}, runTime:{}ms",
                packageId, requestId, fcmOption, sendTokens.size(), response.getSuccessCount(), response.getFailureCount(), pushStatCount,
                failedTokenCount, cost);
    }

    private MulticastMessage.Builder getMulticastBuilder(String title, String body, String image, String msgType,
                                                         long ttl, String priorityType, Map<String, String> datas) {
        String fcmOption = "normalMultiPush";
        if (!CollectionUtils.isEmpty(datas)) {
            if (datas.get("fcmOption") != null) {
                fcmOption = datas.get("fcmOption");
            }
        }

        if(ttl <= 0L){
            ttl = 6*3600 * 1000;
        }

        AndroidConfig.Priority priority = AndroidConfig.Priority.HIGH;
        if(StringUtils.isNotEmpty(priorityType)){
            if(priorityType.equals("normal")){
                priority = AndroidConfig.Priority.NORMAL;
            }
        }

        if (BaseConstant.MSG_TYPE_NOTIFICATION.equals(msgType)) {
            return MulticastMessage.builder()
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .setAndroidConfig(AndroidConfig.builder()
                            .setTtl(ttl)
                            .setPriority(priority)
                            .setNotification(AndroidNotification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .setImage(image)
                                    .build())
                            .setFcmOptions(AndroidFcmOptions.withAnalyticsLabel(fcmOption))
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .putHeader("apns-priority", "10")
                            .setAps(Aps.builder().setAlert(ApsAlert.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .build())
                                    .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                                    .build())
                            .build())
                    .putAllData(datas);
        } else { // 安卓透传只要传自定义data部分
            if (datas != null) {
                if (!datas.containsKey("title") && StringUtils.isNotEmpty(title)) {
                    datas.put("title", title);
                }
                if (!datas.containsKey("body") && StringUtils.isNotEmpty(body)) {
                    datas.put("body", body);
                }
                if (!datas.containsKey("image") && StringUtils.isNotEmpty(image)) {
                    datas.put("image", image);
                }
            }
            return MulticastMessage.builder()
                    .setAndroidConfig(AndroidConfig.builder()
                            .setTtl(ttl)
                            .setPriority(priority)
                            .setFcmOptions(AndroidFcmOptions.withAnalyticsLabel(fcmOption))
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder()
                                    .setAlert(ApsAlert.builder().setTitle(title).setBody(body).build())
                                    .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                                    .build())
                            .build())
                    .putAllData(datas);
        }
    }

    /**
     * 指定主题推。
     */
    public void topic(String packageId, String topic, String title, String body, Map<String, String> datas) {
        String fcmOption = "normalTopic";
        if (!CollectionUtils.isEmpty(datas)) {
            if (datas.get("fcmOption") != null) {
                fcmOption = datas.get("fcmOption");
            }
        }

        Message message = Message.builder()
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setAndroidConfig(AndroidConfig.builder()
                        .setTtl(3600 * 1000)
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setNotification(AndroidNotification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .setFcmOptions(AndroidFcmOptions.withAnalyticsLabel(fcmOption))
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .setAps(Aps.builder().
                                setAlert(ApsAlert.builder().setTitle(title).setBody(body).build())
                                .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                                .build())
                        .build()).putAllData(datas)
                .setTopic(topic)
                .build();
        this.send(packageId, message);
    }

    /**
     * 指定主题条件推。
     *
     * @param topicCondition 指令格式。"'TopicA' in topics && ('TopicB' in topics || 'TopicC' in topics)"
     */
    public void topicCondition(String packageId, String topicCondition, String title, String body, Map<String, String> datas) {
        String fcmOption = "normalTopicCondition";
        if (!CollectionUtils.isEmpty(datas)) {
            if (datas.get("fcmOption") != null) {
                fcmOption = datas.get("fcmOption");
            }
        }

        Message message = Message.builder()
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setAndroidConfig(AndroidConfig.builder()
                        .setTtl(3600 * 1000)
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setNotification(AndroidNotification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .setFcmOptions(AndroidFcmOptions.withAnalyticsLabel(fcmOption))
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .setAps(Aps.builder().
                                setAlert(ApsAlert.builder().setTitle(title).setBody(body).build())
                                .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                                .build())
                        .build()).putAllData(datas)
                .setCondition(topicCondition)
                .build();
        this.send(packageId, message);
    }

    private String send(String packageId, Message message) {
        FirebaseMessaging messaging = getFirebase(packageId);
        if (messaging == null) {
            log.error("FCM send skipped, FirebaseMessaging is null, packageId:{}", packageId);
            return null;
        }
        String response = null;
        try {
            response = messaging.send(message);
            log.info(" FCM > send successful: " + response);
        } catch (FirebaseMessagingException e) {
            log.error("FCM send failed, packageId:{}", packageId, e);
        }
        return response;
    }

    /**
     * FCM Android Push
     */
    public Message getAndroidBuilder(String title, String body, String token, Map<String, String> datas) {
        AndroidConfig androidConfig = AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.NORMAL)
                .setTtl(0)
                .setNotification(AndroidNotification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .build();
        return Message.builder()
                .putAllData(datas)
                .setAndroidConfig(androidConfig)
                .setToken(token)
                .build();
    }

    /**
     * FCM IOS Push
     */
    public Message getApnsBuilder(String title, String body, String token, Map<String, String> datas) {
        ApnsConfig apnsConfig = ApnsConfig.builder()
                .putHeader("apns-priority", "10")
                .setAps(Aps.builder()
                        .setAlert(ApsAlert.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .setBadge(Integer.parseInt(datas.getOrDefault("badge", "0")))
                        .setMutableContent(true)
                        .setContentAvailable(true)
                        .build())
                .build();
        return Message.builder()
                .putAllData(datas)
                .setApnsConfig(apnsConfig)
                .setToken(token)
                .build();
    }

    private String sendAsync(String packageId, Message message) {
        FirebaseMessaging messaging = getFirebase(packageId);
        if (messaging == null) {
            log.error("FCM sendAsync skipped, FirebaseMessaging is null, packageId:{}", packageId);
            return null;
        }
        String response = null;
        try {
            response = messaging.sendAsync(message).get();
            log.info(" FCM > send successful: " + response);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("FCM sendAsync interrupted, packageId:{}", packageId, e);
        } catch (ExecutionException e) {
            log.error("FCM sendAsync failed, packageId:{}", packageId, e);
        }
        return response;
    }

    /**
     * 通用消息推。 单条消息  向单个用户推。
     *
     * @param title
     * @param body
     * @param registrationToken 用户设备令牌
     * @param collapseKey       消息标识。
     * @param datas             额外参数 k-v
     */
    public String sendMsgToToken(String packageId, String title, String body, String registrationToken, String collapseKey, Map<String, String> datas) {
        Message message = getBuilder(title, body, collapseKey, datas)
                .setToken(registrationToken)
                .build();
        return this.send(packageId, message);
    }

    /*----------------------------------关于anps的headers配置说明---------------------------------------*/
    /*  authorization
        授权APN发送指定主题的推送通知的提供者令牌。令牌采用Base64URL编码的JWT格式，指定为bearer <provider token>。
        使用提供程序证书建立连接时，将忽略此请求标头。
        apns-id
        标识通知的规范UUID。如果发送通知时出错，则APN使用此值来标识通知您的服务器。
        规范形式。2个小写十六进制数字，显示在由8-4-4-4-12形式的连字符分隔的五个组中。示例UUID如下。
        123e4567-e89b-12d3-a456-42665544000
        如果省略此标头，则APN会创建一个新的UUID并在响应中返回。
        apns-expiration
        以星期（UTC）表示的UNIX纪元日期。此标头标识通知不再有效的日期，可以将其丢弃。
        如果此值非零，则APN会存储通知并尝试至少传递一次，如果第一次无法传递通知，则会根据需要重复尝试。如果值为0，则APN将通知视为立即过期，并且不存储通知或尝试重新发送通知。
        apns-priority
        通知的优先级。指定以下值之一。
        10 - 立即发送推送消息。具有此优先级的通知必须在目标设备上触发警报，声音或徽章。将此优先级用于仅包含content-available密钥的推送通知是错误的。
        5 - 在考虑设备功率考虑因素的时间发送推送消息。具有此优先级的通知可能会分组并以突发方式传递。它们受到限制，在某些情况下不会被交付。
        如果省略此标头，则APNs服务器将优先级设置为10。
        apns-topic
        远程通知的主题，通常是应用程序的软件包ID。您在开发人员帐户中创建的证书必须包含此主题的功能。
        如果您的证书包含多个主题，则必须为此标题指定值。
        如果省略此请求标头，并且您的APNs证书未指定多个主题，则APNs服务器将证书的主题用作默认主题。
        如果使用提供者令牌而不是证书，则必须为此请求标头指定值。您应该为开发人员帐户中指定的团队配置您提供的主题。
        apns-collapse-id
        具有相同折叠标识符的多个通知作为单个通知显示给用户。该密钥的值不得超。4个字节。有关更多信息，请参阅服务质量，存储转发和合并通知。/

    /**
     * 通用消息推。 主题消息  订阅该主题的用户全部可以接收。
     *
     * @param collapseKey 一组消息的标识符，这组消息可以折叠，以便当恢复传送时只发送最后一条消息。在任意给定时间最多允。4 个不同的折叠键。
     * @param topic       要将消息发送至的主题名称。该主题名称不能包含 /topics/ 前缀。
     * @param datas       额外参数 k-v
     */
    public void sendTopicMsg(String packageId, String collapseKey, String topic, String title, String body, Map<String, String> datas) {
        Message message = getBuilder(title, body, collapseKey, datas)
                .setTopic(topic)
                .build();
        this.send(packageId, message);
    }

    /**
     * 安卓消息推。 主题订阅模式
     *
     * @param collapseKey 一组消息的标识符，这组消息可以折叠，以便当恢复传送时只发送最后一条消息。在任意给定时间最多允。4 个不同的折叠键。
     * @param topic       要将消息发送至的主题名称。该主题名称不能包含 /topics/ 前缀。
     * @param title
     * @param body
     */
    public void sendMsgByAndroid(String packageId, String collapseKey, String topic, String title, String body) {
        Message message = Message.builder()
                .setAndroidConfig(AndroidConfig.builder()
                        .setTtl(3600 * 1000)//消息的生存时。
                        .setCollapseKey(collapseKey)
                        .setPriority(AndroidConfig.Priority.HIGH)//消息优先级。必须是 normal 。high 中的一个。
                        .setNotification(AndroidNotification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .build())
                .setTopic(topic)
                .build();
        this.send(packageId, message);
    }


    /**
     * IOS推。 主题订阅模式
     *
     * @param collapseKey 一组消息的标识符，这组消息可以折叠，以便当恢复传送时只发送最后一条消息。在任意给定时间最多允。4 个不同的折叠键。
     * @param topic       要将消息发送至的主题名称。该主题名称不能包含 /topics/ 前缀。
     * @param title
     * @param body
     */
    public void sendMsgByIOS(String packageId, String collapseKey, String topic, String title, String body) {
        Message message = Message.builder()
                .setApnsConfig(ApnsConfig.builder()
                        .putHeader("apns-priority", "10")
                        .putHeader("apns-collapse-id", collapseKey)
                        .setAps(Aps.builder()
                                .setAlert(ApsAlert.builder()
                                        .setTitle(title)
                                        .setBody(body)
                                        .build())
                                .setBadge(42)
                                .build())
                        .build())
                .setTopic(topic)
                .build();
        this.send(packageId, message);
    }

    public void subscribeToTopic(String packageId, List<String> registrationTokens, String topic) throws
            FirebaseMessagingException {
        FirebaseMessaging messaging = getFirebase(packageId);
        if (messaging == null) {
            log.error("subscribeToTopic skipped, FirebaseMessaging is null, packageId:{}", packageId);
            return;
        }
        List<List<String>> lists = splitList(registrationTokens, 1000);
        for (List<String> tokens : lists) {
            TopicManagementResponse response = messaging.subscribeToTopic(tokens, topic);
            log.info("{} tokens were subscribed successfully", response.getSuccessCount());
        }
    }

    public void unsubscribeFromTopic(String packageId, List<String> registrationTokens, String topic) throws
            FirebaseMessagingException {
        FirebaseMessaging messaging = getFirebase(packageId);
        if (messaging == null) {
            log.error("unsubscribeFromTopic skipped, FirebaseMessaging is null, packageId:{}", packageId);
            return;
        }
        List<List<String>> lists = splitList(registrationTokens, 1000);
        for (List<String> tokens : lists) {
            TopicManagementResponse response = messaging.unsubscribeFromTopic(tokens, topic);
            log.info("{} tokens were unsubscribed successfully", response.getSuccessCount());
        }
    }

    private List<List<String>> splitList(List<String> list, int groupSize) {
        int length = list.size();
        int num = (length + groupSize - 1) / groupSize;
        List<List<String>> newList = new ArrayList<>(num);
        for (int i = 0; i < num; i++) {
            int fromIndex = i * groupSize;
            int toIndex = Math.min((i + 1) * groupSize, length);
            newList.add(list.subList(fromIndex, toIndex));
        }
        return newList;
    }

    private Message.Builder getBuilder(String title, String body, String collapseKey, Map<String, String> map) {
        return Message.builder()
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setAndroidConfig(AndroidConfig.builder()
                        .setTtl(3600 * 1000)
                        .setCollapseKey(collapseKey)
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setNotification(AndroidNotification.builder()
                                .setTitle(title)
                                .setBody(body)
                                .build())
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .putHeader("apns-priority", "10")
                        .putHeader("apns-collapse-id", collapseKey)
                        .setAps(Aps.builder()
                                .setBadge(42)
                                .build())
                        .build()).putAllData(map);
    }

    @Scheduled(cron = "5 0 * * * ?")
    protected void pushMonitor() {
        try {
            int sendSize = sendCount.getAndSet(0);
            int failSize = failCount.getAndSet(0);
            int errSize = errCount.getAndSet(0);
            int mSendCount = multipleSendCount.getAndSet(0);
            long mSendCost = multipleSendCost.getAndSet(0L);

            String timeIdx = DateUtils.getDateHourIndex(-1);
            pushStatService.incrFcmSendCount(timeIdx, sendSize);
            pushStatService.incrFcmFailedCount(timeIdx, failSize);
            pushStatService.incrFcmErrorCount(timeIdx, errSize);
            pushStatService.incrFcmMultiSendCount(timeIdx, mSendCount);
            pushStatService.incrFcmMultiSendCost(timeIdx, mSendCost);

            int avgCost = mSendCount > 0 ? (int) (mSendCost / mSendCount) : 0;
            String message = String.format(
                    "FCM推送监控，本机上一小时推送 %d 条，失败 %d 条, 异常 %d 条, 大批量 %d次 平均耗时 %dms. timeIdx: %s",
                    sendSize, failSize, errSize, mSendCount, avgCost, timeIdx);
            if (errSize > 0) {
                log.error("pushMonitor FCM > {}", message);
            } else {
                log.info("pushMonitor FCM > {}", message);
            }
        } catch (Exception e) {
            log.error("FCM pushMonitor Exception: {}", e.getMessage(), e);
        }
    }
}
