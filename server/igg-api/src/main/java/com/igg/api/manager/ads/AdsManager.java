package com.igg.api.manager.ads;

import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.ads.CheckUserTypeBo;
import com.igg.api.domain.vo.ads.CheckUserTypeVo;
import com.igg.api.service.ads.AdsUserControlService;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.user.UserEsService;
import com.igg.api.service.user.UserService;
import com.igg.api.utils.UserConvert;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.enums.UserTypeEnum;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.User;
import com.igg.mybatis.domain.ads.AdsUserControl;
import com.igg.redis.utils.AdsMarkRedisHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 广告用户判定
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdsManager {

    private final PackageConfigService packageConfigService;
    private final AdsUserControlService adsUserControlService;
    private final AdsMarkRedisHelper adsMarkRedisHelper;
    private final UserService userService;
    private final UserEsService userEsService;

    public CheckUserTypeVo checkUserType(CheckUserTypeBo bo) {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        Long userId = header.getUserId();
        String packageName = header.getPackageName();
        String appVersion = header.getAppVersion();
        String campaign = bo == null ? null : bo.getCampaign();
        String afStatus = bo == null ? null : bo.getAfStatus();

        // 测试后门：启用配置下 force_user_ids 命中 → 直接返回 force_user_type（不写库）
        Integer forcedType = resolveForceUserType(userId, packageName);
        if (forcedType != null) {
            log.info("[ads] checkUserType force backdoor packageName={} userId={} forceUserType={} campaign={} afStatus={}",
                packageName, userId, forcedType, campaign, afStatus);
            return CheckUserTypeVo.builder().userType(forcedType).build();
        }

        // 防审核：启用配置下，非白名单且命中非广告 Redis Set → 强制 0，不写库
        if (shouldForceNature(userId, packageName, appVersion)) {
            log.info("[ads] checkUserType force nature packageName={} appVersion={} userId={} campaign={} afStatus={}",
                packageName, appVersion, userId, campaign, afStatus);
            return CheckUserTypeVo.builder().userType(UserTypeEnum.NATURE.getCode()).build();
        }

        int userType = UserTypeEnum.NATURE.getCode();
        boolean matched = false;

        if (StrUtil.isNotBlank(campaign) && checkCampaignValid(campaign)) {
            userType = UserTypeEnum.AD.getCode();
            matched = true;
            log.info("[ads] checkUserType by campaign packageName={} userId={} campaign={}",
                packageName, userId, campaign);
        }

        if (!matched && StrUtil.isNotBlank(afStatus) && !"Organic".equalsIgnoreCase(afStatus)) {
            userType = UserTypeEnum.AD.getCode();
            matched = true;
            log.info("[ads] checkUserType by afStatus packageName={} userId={} afStatus={}",
                packageName, userId, afStatus);
        }

        if (!matched) {
            log.info("[ads] checkUserType nature packageName={} userId={} campaign={} afStatus={}",
                packageName, userId, campaign, afStatus);
        }

        log.info("[ads] checkUserType done packageName={} userId={} campaign={} afStatus={} userType={}",
            packageName, userId, campaign, afStatus, userType);

        // 仅结果为广告(1)时回写 user_type + ES
        if (UserTypeEnum.AD.getCode().equals(userType)) {
            persistAdUserType(userId);
        }

        return CheckUserTypeVo.builder().userType(userType).build();
    }

    /**
     * 启用配置下，force_user_ids 含当前用户 → 返回规范化后的 force_user_type；否则 null
     */
    private Integer resolveForceUserType(Long userId, String packageName) {
        AdsUserControl conf = getEnabledConf(packageName);
        if (conf == null || userId == null) {
            return null;
        }
        Set<Long> forceIds = AdsUserControlService.parseUserIds(conf.getForceUserIds());
        if (!forceIds.contains(userId)) {
            return null;
        }
        return UserTypeEnum.getByType(conf.getForceUserType());
    }

    /**
     * 有启用配置，且用户不在 test_user_ids，且命中整包或包+版本非广告 Set → 强制自然用户
     */
    private boolean shouldForceNature(Long userId, String packageName, String appVersion) {
        if (userId == null || StrUtil.isBlank(packageName)) {
            return false;
        }
        AdsUserControl conf = getEnabledConf(packageName);
        if (conf == null) {
            return false;
        }
        Set<Long> whitelist = AdsUserControlService.parseUserIds(conf.getTestUserIds());
        if (whitelist.contains(userId)) {
            return false;
        }
        return adsMarkRedisHelper.isMarked(packageName, appVersion, userId);
    }

    private AdsUserControl getEnabledConf(String packageName) {
        if (StrUtil.isBlank(packageName)) {
            return null;
        }
        String packageId = packageConfigService.getPackageId(packageName);
        if (StrUtil.isBlank(packageId)) {
            return null;
        }
        return adsUserControlService.getEnabledByPackageId(packageId);
    }

    private void persistAdUserType(Long userId) {
        if (userId == null) {
            return;
        }
        User user = userService.getUserInfo(userId);
        if (user == null) {
            log.warn("[ads] persistAdUserType user not found userId={}", userId);
            return;
        }
        if (UserTypeEnum.AD.getCode().equals(user.getUserType())) {
            return;
        }
        user.setUserType(UserTypeEnum.AD.getCode());
        userService.updateByIdWithShard(user);
        UserEsEntity es = UserConvert.INSTANCE.toEsUser(user);
        userEsService.updateById(es);
        userService.clearUserInfo(userId);
        log.info("[ads] persistAdUserType ok userId={}", userId);
    }

    /**
     * Campaign 有效性（对齐 VD AdsManagerImpl#checkCampaignValid）
     */
    boolean checkCampaignValid(String campaign) {
        if (StrUtil.isBlank(campaign)) {
            return false;
        }

        boolean isSuccess = true;

        if (campaign.length() > 100) {
            isSuccess = false;
        }

        // 超过 2 个空格（split 段数 > 3）
        String[] parts = campaign.split(" ");
        if (parts.length > 3) {
            isSuccess = false;
        }

        // 含 "." 但分段数 ≤ 3 → 无效
        if (campaign.contains(".") && campaign.split("\\.").length <= 3) {
            isSuccess = false;
        }

        // 含 "_" 但分段数 ≤ 3 → 无效
        if (campaign.contains("_") && campaign.split("_").length <= 3) {
            isSuccess = false;
        }

        // 必须同时含有 "." 与 "_" 中的至少一种（都不含则无效）
        if (!campaign.contains(".") && !campaign.contains("_")) {
            isSuccess = false;
        }

        if (isSuccess) {
            log.info("[ads] checkCampaignValid success campaign={}", campaign);
        } else {
            log.info("[ads] checkCampaignValid fail campaign={}", campaign);
        }
        return isSuccess;
    }
}
