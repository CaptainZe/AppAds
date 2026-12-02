package com.igg.push.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.igg.common.core.enums.PlatformEnum;
import com.igg.common.core.utils.EnvUtils;
import com.igg.mybatis.domain.Cert;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.mybatis.mapper.CertMapper;
import com.igg.push.service.PackageConfigService;
import com.igg.redis.utils.ICMessageUtils;
import com.turo.pushy.apns.ApnsClient;
import com.turo.pushy.apns.ApnsClientBuilder;
import com.turo.pushy.apns.auth.ApnsSigningKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Firebase/APNS push credential cache.
 * <p>
 * Source: {@link PackageConfig} rows with non-blank {@code pushCertKey} (no status filter),
 * credentials from {@code biz_cert} where {@code cert_type = 2}.
 */
@Slf4j
@EnableScheduling
@RequiredArgsConstructor
@Component
public class FireBaseConfig {

    private static final int PUSH_CERT_TYPE = 2;
    private static volatile String DEF_PACKAGE_ID = "default";

    private final ICMessageUtils icMessageUtils;
    private final PackageConfigService packageConfigService;
    private final CertMapper certMapper;

    private final Map<String, FirebaseMessaging> firebaseMap = new ConcurrentHashMap<>();
    private final Map<String, ApnsClient> apnsClientMap = new ConcurrentHashMap<>();
    private final Map<String, PackageConfig> configMap = new ConcurrentHashMap<>();
    private final Map<String, FirebaseMessaging> firebaseInstanceCache = new ConcurrentHashMap<>();
    private final Map<String, ApnsClient> apnsInstanceCache = new ConcurrentHashMap<>();
    private final Map<String, Integer> certVersionCache = new ConcurrentHashMap<>();

    @PostConstruct
    private void init() {
        log.info("init push config start");
        updatePushConfig();
        log.info("init push config end");
    }

    @PreDestroy
    public void destroy() {
        apnsInstanceCache.values().forEach(this::closeApnsClient);
        apnsInstanceCache.clear();
        apnsClientMap.clear();
        firebaseInstanceCache.clear();
        firebaseMap.clear();
        FirebaseApp.getApps().forEach(this::deleteFirebaseApp);
    }

    @Scheduled(cron = "${task.cron.update-push-config:15 */3 * * * ?}")
    public void updatePushConfig() {
        // No PackageConfig.status filter — any row with push_cert_key is a push candidate.
        List<PackageConfig> pushConfigs = packageConfigService.list().stream()
                .filter(cfg -> StringUtils.isNotBlank(cfg.getPushCertKey()))
                .toList();
        Set<String> packageIds = pushConfigs.stream().map(PackageConfig::getPackageId).collect(Collectors.toSet());

        for (PackageConfig pushConfig : pushConfigs) {
            if (Objects.equals(pushConfig.getPlatform(), PlatformEnum.WEB.getCode())) {
                removePackageConfig(pushConfig.getPackageId());
                continue;
            }
            try {
                refreshOneConfig(pushConfig);
            } catch (Exception e) {
                log.error("refresh push config failed, packageId:{}", pushConfig.getPackageId(), e);
                icMessageUtils.asyncSendDefUserAndRoom("推送配置刷新失败：" + pushConfig.getPackageId());
            }
        }

        for (String packageId : configMap.keySet()) {
            if (!packageIds.contains(packageId)) {
                removePackageConfig(packageId);
            }
        }

        if (!firebaseMap.containsKey(DEF_PACKAGE_ID) && !firebaseMap.isEmpty()) {
            DEF_PACKAGE_ID = firebaseMap.keySet().iterator().next();
            log.info("push default FCM packageId set to {}", DEF_PACKAGE_ID);
        }

        packageConfigService.refreshCache();
        log.info("push config refresh success, firebaseMap:{}, apnsClientMap:{}", firebaseMap.size(), apnsClientMap.size());
    }

    private void refreshOneConfig(PackageConfig config) {
        String packageId = config.getPackageId();
        boolean isIos = Objects.equals(config.getPlatform(), PlatformEnum.IOS.getCode());

        Cert cert = certMapper.selectOne(Wrappers.<Cert>lambdaQuery()
                .eq(Cert::getCertKey, config.getPushCertKey())
                .eq(Cert::getCertType, PUSH_CERT_TYPE));
        if (cert == null) {
            log.warn("push cert not found, skip. packageId:{}, certKey:{}", packageId, config.getPushCertKey());
            removePackageConfig(packageId);
            return;
        }
        if (StringUtils.isBlank(cert.getCertContent())) {
            log.warn("push cert content blank, skip. packageId:{}, certKey:{}", packageId, config.getPushCertKey());
            removePackageConfig(packageId);
            return;
        }
        if (isIos && (StringUtils.isBlank(config.getApnsTeamId())
                || StringUtils.isBlank(config.getApnsBundleId())
                || StringUtils.isBlank(resolveApnsKeyId(config)))) {
            log.warn("APNS meta incomplete, skip. packageId:{}, teamId:{}, bundleId:{}, keyId:{}",
                    packageId, config.getApnsTeamId(), config.getApnsBundleId(), resolveApnsKeyId(config));
            removePackageConfig(packageId);
            return;
        }

        String certMapKey = buildCertMapKey(config, isIos);
        Integer cachedVersion = certVersionCache.get(certMapKey);
        boolean instanceMissing = isIos
                ? !apnsInstanceCache.containsKey(certMapKey)
                : !firebaseInstanceCache.containsKey(certMapKey);
        boolean certVersionChanged = !Objects.equals(cachedVersion, cert.getVersion());

        if (instanceMissing || certVersionChanged) {
            if (isIos) {
                buildApnsInstance(certMapKey, config, cert);
            } else {
                buildFirebaseInstance(certMapKey, cert);
            }
        }

        if (isIos) {
            ApnsClient apnsClient = apnsInstanceCache.get(certMapKey);
            if (apnsClient != null) {
                apnsClientMap.put(packageId, apnsClient);
            }
        } else {
            FirebaseMessaging messaging = firebaseInstanceCache.get(certMapKey);
            if (messaging != null) {
                firebaseMap.put(packageId, messaging);
            }
        }
        configMap.put(packageId, config);
    }

    private String buildCertMapKey(PackageConfig config, boolean isIos) {
        if (isIos) {
            return config.getApnsTeamId() + ":" + config.getApnsBundleId() + ":"
                    + resolveApnsKeyId(config) + ":" + config.getPushCertKey();
        }
        return config.getPushCertKey();
    }

    private String resolveApnsKeyId(PackageConfig config) {
        return StringUtils.defaultIfBlank(config.getApnsKeyId(), config.getPushCertKey());
    }

    private void buildFirebaseInstance(String certMapKey, Cert cert) {
        try (InputStream inputStream = new ByteArrayInputStream(cert.getCertContent().getBytes(StandardCharsets.UTF_8))) {
            FirebaseOptions optionsItem = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(inputStream))
                    .setDatabaseUrl("https://<DATABASE_NAME>.firebaseio.com/")
                    .build();

            FirebaseApp.getApps().stream()
                    .filter(firebaseApp -> firebaseApp.getName().equals(certMapKey))
                    .findFirst()
                    .ifPresent(this::deleteFirebaseApp);

            FirebaseApp firebaseApp = FirebaseApp.initializeApp(optionsItem, certMapKey);
            FirebaseMessaging firebaseMessaging = FirebaseMessaging.getInstance(firebaseApp);
            firebaseInstanceCache.put(certMapKey, firebaseMessaging);
            certVersionCache.put(certMapKey, cert.getVersion());
            log.info("Firebase instance built, certMapKey:{}, version:{}", certMapKey, cert.getVersion());
        } catch (Exception e) {
            log.error("Firebase instance build failed, certMapKey:{}", certMapKey, e);
            icMessageUtils.asyncSendDefUserAndRoom("Firebase初始化失败：" + certMapKey);
        }
    }

    private void buildApnsInstance(String certMapKey, PackageConfig config, Cert cert) {
        ApnsClient oldClient = apnsInstanceCache.get(certMapKey);
        try {
            String apnsHost = EnvUtils.isNotProd() ? "api.sandbox.push.apple.com" : ApnsClientBuilder.PRODUCTION_APNS_HOST;
            try (InputStream inputStream = new ByteArrayInputStream(cert.getCertContent().getBytes(StandardCharsets.UTF_8))) {
                ApnsClient apnsClient = new ApnsClientBuilder()
                        .setApnsServer(apnsHost)
                        .setSigningKey(ApnsSigningKey.loadFromInputStream(
                                inputStream, config.getApnsTeamId(), resolveApnsKeyId(config)))
                        .build();
                apnsInstanceCache.put(certMapKey, apnsClient);
                certVersionCache.put(certMapKey, cert.getVersion());
            }
            closeApnsClient(oldClient);
            log.info("APNS instance built, certMapKey:{}, version:{}", certMapKey, cert.getVersion());
        } catch (Exception e) {
            log.error("APNS instance build failed, certMapKey:{}", certMapKey, e);
            icMessageUtils.asyncSendDefUserAndRoom("APNS初始化失败：" + certMapKey);
        }
    }

    private void removePackageConfig(String packageId) {
        PackageConfig removed = configMap.remove(packageId);
        firebaseMap.remove(packageId);
        apnsClientMap.remove(packageId);
        if (removed != null) {
            log.info("push config removed, packageId:{}", packageId);
        }
        if (Objects.equals(DEF_PACKAGE_ID, packageId)) {
            DEF_PACKAGE_ID = "default";
        }
    }

    private void deleteFirebaseApp(FirebaseApp firebaseApp) {
        try {
            firebaseApp.delete();
        } catch (Exception e) {
            log.warn("delete FirebaseApp failed, appName:{}", firebaseApp.getName(), e);
        }
    }

    private void closeApnsClient(ApnsClient apnsClient) {
        if (apnsClient == null) {
            return;
        }
        try {
            apnsClient.close();
        } catch (Exception e) {
            log.warn("close ApnsClient failed", e);
        }
    }

    public FirebaseMessaging getFirebaseMessaging(String packageId) {
        if (StringUtils.isEmpty(packageId)) {
            return firebaseMap.get(DEF_PACKAGE_ID);
        }
        if (firebaseMap.containsKey(packageId)) {
            return firebaseMap.get(packageId);
        }
        log.info("firebaseMap get def {}, not contains packageId:{}", DEF_PACKAGE_ID, packageId);
        return firebaseMap.get(DEF_PACKAGE_ID);
    }

    public ApnsClient getApnsClient(String packageId) {
        if (StringUtils.isEmpty(packageId)) {
            return null;
        }
        return apnsClientMap.get(packageId);
    }

    public String getApnsBundleId(String packageId) {
        if (StringUtils.isEmpty(packageId)) {
            return null;
        }
        return Optional.ofNullable(configMap.get(packageId))
                .map(PackageConfig::getApnsBundleId)
                .orElse(null);
    }
}
