package com.igg.api.manager.user;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.user.DeviceToUidEsService;
import com.igg.api.service.user.UserEsService;
import com.igg.api.service.user.UserService;
import com.igg.api.utils.AllocIdUtils;
import com.igg.api.utils.UserConvert;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.domain.model.LocationInfo;
import com.igg.common.core.enums.AccountTypeEnum;
import com.igg.common.core.enums.UserTypeEnum;
import com.igg.common.core.enums.YesOrNoEnum;
import com.igg.common.core.exception.IGGException;
import com.igg.common.core.exception.IGGExceptionCode;
import com.igg.common.core.utils.ip.GeoIPUtils;
import com.igg.es.entity.DeviceToUidEntity;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.mybatis.domain.User;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;

/**
 * 设备/用户映射与建号
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceManager {

    private final PackageConfigService packageConfigService;
    private final DeviceToUidEsService deviceToUidEsService;
    private final UserEsService userEsService;
    private final UserService userService;
    @Resource(name = "redisCached")
    private RedissonClient redissonClient;

    @Transactional
    public Long getUserId(HeaderRequest headerRequest) {
        RBucket<DeviceToUidEntity> bucket = redissonClient.getBucket(String.format(RedisConstant.DEVICE_KEY,
                headerRequest.getDeviceId(), headerRequest.getAppId()));
        DeviceToUidEntity deviceToUidEntity = bucket.get();
        if (ObjUtil.isNotNull(deviceToUidEntity)) {
            return deviceToUidEntity.getUserId();
        }

        deviceToUidEntity = deviceToUidEsService.findLatestByDevice(
            headerRequest.getDeviceId(), headerRequest.getAppId());
        if (ObjUtil.isNotNull(deviceToUidEntity)) {
            bucket.set(deviceToUidEntity, Duration.ofMinutes(30L));
            return deviceToUidEntity.getUserId();
        }

        return getUserOrCreateUser(headerRequest, bucket);
    }

    public Long getUserOrCreateUser(HeaderRequest headerRequest, RBucket<DeviceToUidEntity> bucket) {
        RLock lock = redissonClient.getLock(String.format(RedisConstant.CREATE_USER_LOCK,
                headerRequest.getDeviceId(), headerRequest.getAppId()));
        lock.lock();

        try {
            DeviceToUidEntity deviceToUidEntity = bucket.get();
            if (ObjUtil.isNotNull(deviceToUidEntity)) {
                return deviceToUidEntity.getUserId();
            }
            deviceToUidEntity = deviceToUidEsService.findLatestByDevice(
                headerRequest.getDeviceId(), headerRequest.getAppId());
            if (ObjUtil.isNotNull(deviceToUidEntity)) {
                bucket.set(deviceToUidEntity, Duration.ofMinutes(30L));
                return deviceToUidEntity.getUserId();
            }

            User user = createNewUser(headerRequest);
            Long userId = user.getId();
            deviceToUidEntity = createDeviceToUid(headerRequest);
            headerRequest.setIsNewUser(YesOrNoEnum.YES.getCode());
            bucket.set(deviceToUidEntity, Duration.ofMinutes(30L));
            return userId;
        } finally {
            if (lock.isHeldByCurrentThread() && lock.isLocked()) {
                lock.unlock();
            }
        }
    }

    @SneakyThrows
    private User createNewUser(HeaderRequest headerRequest) {
        PackageConfig packageConfig = packageConfigService.getPackageConfig(headerRequest.getPackageName());
        if (packageConfig == null) {
            log.error("createNewUser, 无效包名: {}", headerRequest.getPackageName());
            throw new IGGException(IGGExceptionCode.PACKAGE_NAME_ERROR);
        }

        String ip = headerRequest.getIp();
        long nowSec = System.currentTimeMillis() / 1000;

        User user = new User();
        user.setUserType(UserTypeEnum.NATURE.getCode());
        user.setAccountType(AccountTypeEnum.VISITOR.getCode());
        user.setDeviceId(headerRequest.getDeviceId());
        user.setPackageName(headerRequest.getPackageName());
        user.setPlatform(headerRequest.getOs());
        user.setJoinIp(ip);
        user.setLastIp(ip);
        user.setJoinTime(nowSec);
        user.setLastTime(nowSec);
        user.setAppLang(headerRequest.getAppLang());
        user.setSysLang(headerRequest.getSysLang());
        user.setAppVersion(headerRequest.getAppVersion());
        user.setSysVersion(headerRequest.getSysVersion());
        user.setVersionName(headerRequest.getVersionName());
        user.setDeviceModel(headerRequest.getDeviceModel());
        user.setChannel(StrUtil.EMPTY);
        user.setGuid(headerRequest.getGuid());
        user.setFcmToken(StrUtil.EMPTY);
        user.setAccountId(StrUtil.EMPTY);
        user.setTimeZone(headerRequest.getTimeZone());

        // 定位相关信息
        LocationInfo locationInfo = GeoIPUtils.doParseIP2LocationInfo(ip);
        if (locationInfo != null) {
            user.setJoinCountry(locationInfo.getCountry());
            user.setLastCountry(locationInfo.getCountry());
            user.setCity(StrUtil.blankToDefault(locationInfo.getCityName(), StrUtil.EMPTY));
            user.setLat(locationInfo.getLat() == null ? StrUtil.EMPTY : locationInfo.getLat().toString());
            user.setLon(locationInfo.getLon() == null ? StrUtil.EMPTY : locationInfo.getLon().toString());
        } else {
            String country = GeoIPUtils.doParseIP2Country(ip);
            user.setJoinCountry(country);
            user.setLastCountry(country);
            user.setCity(StrUtil.EMPTY);
            user.setLat(StrUtil.EMPTY);
            user.setLon(StrUtil.EMPTY);
        }

        user.setId(AllocIdUtils.genUserId());
        userService.saveWithShard(user);

        headerRequest.setUserId(user.getId());

        UserEsEntity userEsEntity = UserConvert.INSTANCE.toEsUser(user);
        userEsEntity.setHaveToken(0);
        userEsEntity.setPackageId(packageConfigService.getPackageId(headerRequest.getPackageName()));
        userEsService.insert(userEsEntity);
        return user;
    }

    public DeviceToUidEntity createDeviceToUid(HeaderRequest headerRequest) {
        DeviceToUidEntity esDeviceIdToUid = new DeviceToUidEntity();
        esDeviceIdToUid.setDeviceId(headerRequest.getDeviceId());
        esDeviceIdToUid.setAppId(headerRequest.getAppId());
        esDeviceIdToUid.setUserId(headerRequest.getUserId());
        esDeviceIdToUid.setCreateTime(System.currentTimeMillis());
        deviceToUidEsService.insert(esDeviceIdToUid);
        return esDeviceIdToUid;
    }

    public void clearDevice(Object deviceId, Object appId) {
        redissonClient.getBucket(String.format(RedisConstant.DEVICE_KEY, deviceId, appId)).delete();
    }
}
