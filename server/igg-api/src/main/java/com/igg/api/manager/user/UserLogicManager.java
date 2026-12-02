package com.igg.api.manager.user;

import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.user.UserInitBo;
import com.igg.api.domain.vo.user.UserInitVo;
import com.igg.api.domain.vo.user.UserVo;
import com.igg.api.service.ads.AdsUserControlService;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.sys.BizTokenService;
import com.igg.api.service.user.UserEsService;
import com.igg.api.service.user.UserService;
import com.igg.api.utils.UserConvert;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.domain.model.LocationInfo;
import com.igg.common.core.enums.AccountTypeEnum;
import com.igg.common.core.enums.YesOrNoEnum;
import com.igg.common.core.exception.IGGException;
import com.igg.common.core.exception.IGGExceptionCode;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.JwtUtils;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.ip.GeoIPUtils;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.User;
import com.igg.mybatis.domain.ads.AdsUserControl;
import com.igg.redis.utils.AdsMarkRedisHelper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 用户业务编排（init）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserLogicManager {

    private static final int DEFAULT_DP_THRESHOLD = 20;

    private final DeviceManager deviceManager;
    private final UserService userService;
    private final UserEsService userEsService;
    private final BizTokenService tokenService;
    private final PackageConfigService packageConfigService;
    private final AdsUserControlService adsUserControlService;
    private final AdsMarkRedisHelper adsMarkRedisHelper;

    @SneakyThrows
    public UserInitVo appInit(UserInitBo bo) {
        HeaderRequest headerRequest = LoginApiHelper.getHeaderRequest();
        Long userId = deviceManager.getUserId(headerRequest);
        if (userId == null) {
            log.error("init user | deviceId: {} | system error", headerRequest.getDeviceId());
            throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND);
        }
        headerRequest.setUserId(userId);

        String logPre = "init userId: " + userId;
        User user = userService.getUserInfo(userId);
        if (user == null) {
            log.error("{} 无效用户ID", logPre);
            throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND);
        }

        if (!YesOrNoEnum.YES.getCode().equals(headerRequest.getIsNewUser())) {
            String ip = headerRequest.getIp();

            user.setLastIp(ip);
            user.setLastTime(System.currentTimeMillis() / 1000);
            user.setAppLang(headerRequest.getAppLang());
            user.setSysLang(headerRequest.getSysLang());
            user.setAppVersion(headerRequest.getAppVersion());
            user.setSysVersion(headerRequest.getSysVersion());
            user.setVersionName(headerRequest.getVersionName());
            user.setDeviceModel(headerRequest.getDeviceModel());
            user.setTimeZone(headerRequest.getTimeZone());

            LocationInfo locationInfo = GeoIPUtils.doParseIP2LocationInfo(ip);
            if (locationInfo != null) {
                user.setCity(StrUtil.blankToDefault(locationInfo.getCityName(), user.getCity()));
                user.setLastCountry(locationInfo.getCountry());
                if (locationInfo.getLat() != null) {
                    user.setLat(locationInfo.getLat().toString());
                }
                if (locationInfo.getLon() != null) {
                    user.setLon(locationInfo.getLon().toString());
                }
            } else {
                String country = GeoIPUtils.doParseIP2Country(ip);
                if (!("UNKNOWN".equalsIgnoreCase(country) && StrUtil.isNotBlank(user.getLastCountry()))) {
                    user.setLastCountry(country);
                }
            }

            // 老用户按 body.type 同步账号类型；游客身份清空残留 accountId
            if (bo.getType() != null && !bo.getType().equals(user.getAccountType())) {
                user.setAccountType(bo.getType());
            }
            if (AccountTypeEnum.VISITOR.getCode().equals(user.getAccountType())
                    && StrUtil.isNotBlank(user.getAccountId())) {
                user.setAccountId(StrUtil.EMPTY);
            }

            // 更新用户DB数据
            userService.updateByIdWithShard(user);
            // 同时更新ES数据
            UserEsEntity userEsEntity = UserConvert.INSTANCE.toEsUser(user);
            userEsService.updateById(userEsEntity);
            userService.clearUserInfo(userId);
        }

        // 防审核：非广告 Redis 标记（与 user_type 库字段无关）
        markNonAdsUser(headerRequest, userId);

        UserInitVo response = buildUserInfo(headerRequest, user);
        fillDpForce(response, headerRequest, userId);
        log.info("{} init ok, isNewUser={}", logPre,
            response.getUserInfo() == null ? null : response.getUserInfo().getIsNewUser());
        return response;
    }

    /**
     * 测试设备强制走 DP：启用包配置中的 dp_force_device_ids（换行）命中则 dpForce=1
     */
    private void fillDpForce(UserInitVo response, HeaderRequest header, Long userId) {
        response.setDpForce(YesOrNoEnum.NO.getCode());
        String deviceId = header.getDeviceId();
        if (StrUtil.isBlank(deviceId)) {
            return;
        }
        String packageId = packageConfigService.getPackageId(header.getPackageName());
        if (StrUtil.isBlank(packageId)) {
            return;
        }
        AdsUserControl conf = adsUserControlService.getEnabledByPackageId(packageId);
        if (conf == null) {
            return;
        }
        if (AdsUserControlService.parseDeviceIds(conf.getDpForceDeviceIds()).contains(deviceId)) {
            response.setDpForce(YesOrNoEnum.YES.getCode());
            log.error("enter init, 测试设备id强制走dp逻辑，packageName:{}, appVersion:{}, userId:{}, deviceId:{}",
                header.getPackageName(), header.getAppVersion(), userId, deviceId);
        }
    }

    /**
     * 标记非广告用户（防审核）。整包 Set 不限人数；包+版本 Set 受 threshold 限制。
     */
    private void markNonAdsUser(HeaderRequest header, Long userId) {
        String packageName = header.getPackageName();
        String appVersion = header.getAppVersion();
        if (StrUtil.isBlank(packageName) || userId == null) {
            return;
        }
        String packageId = packageConfigService.getPackageId(packageName);
        if (StrUtil.isBlank(packageId)) {
            log.warn("[ads-mark] skip, packageId not found packageName={}", packageName);
            return;
        }
        AdsUserControl conf = adsUserControlService.getEnabledByPackageId(packageId);
        if (conf == null) {
            return;
        }

        adsMarkRedisHelper.markPackage(packageName, userId);

        int threshold = conf.getThreshold() == null || conf.getThreshold() <= 0
            ? DEFAULT_DP_THRESHOLD : conf.getThreshold();
        boolean verMarked = false;
        if (StrUtil.isNotBlank(appVersion)) {
            verMarked = adsMarkRedisHelper.markPackageVersionIfUnderThreshold(
                packageName, appVersion, userId, threshold);
        }
        log.info("[ads-mark] init packageName={} appVersion={} userId={} pkgMarked=true verMarked={} threshold={}",
            packageName, appVersion, userId, verMarked, threshold);
    }

    private UserInitVo buildUserInfo(HeaderRequest headerRequest, User user) {
        Long userId = user.getId();
        String loginToken = JwtUtils.createJwt(userId);
        tokenService.setToken(userId, headerRequest.getDeviceId(), headerRequest.getPackageName(), loginToken);

        UserVo userVo = MapstructUtils.convert(user, UserVo.class);
        if (userVo != null) {
            userVo.setId(userId);
            userVo.setIsNewUser(headerRequest.getIsNewUser());
        }
        UserInitVo response = new UserInitVo();
        response.setToken(loginToken);
        response.setUserInfo(userVo);
        return response;
    }
}

