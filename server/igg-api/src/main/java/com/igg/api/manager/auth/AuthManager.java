package com.igg.api.manager.auth;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.auth.ThirdLoginBo;
import com.igg.api.domain.vo.auth.ThirdLoginVo;
import com.igg.api.domain.vo.user.UserVo;
import com.igg.api.manager.user.DeviceManager;
import com.igg.api.service.sys.BizTokenService;
import com.igg.api.service.user.DeviceToUidEsService;
import com.igg.api.service.user.ThirdToUidEsService;
import com.igg.api.service.user.UserEsService;
import com.igg.api.service.user.UserService;
import com.igg.api.utils.UserConvert;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.domain.model.LocationInfo;
import com.igg.common.core.enums.AccountTypeEnum;
import com.igg.common.core.exception.IGGException;
import com.igg.common.core.exception.IGGExceptionCode;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.JwtUtils;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.common.core.utils.ip.GeoIPUtils;
import com.igg.es.entity.DeviceToUidEntity;
import com.igg.es.entity.EsThirdToUid;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 鉴权 / 登录
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthManager {

    private final UserService userService;
    private final UserEsService userEsService;
    private final BizTokenService tokenService;
    private final ThirdToUidEsService thirdToUidEsService;
    private final DeviceToUidEsService deviceToUidEsService;
    private final DeviceManager deviceManager;

    public void fcmToken(Long userId, String token) {
        User user = userService.getUserInfo(userId);
        if (user == null) {
            throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND);
        }
        user.setFcmToken(token);
        userService.updateByIdWithShard(user);
        UserEsEntity es = UserConvert.INSTANCE.toEsUser(user);
        userEsService.updateById(es);
        userService.clearUserInfo(userId);
    }

    public ThirdLoginVo thirdLogin(ThirdLoginBo bo) {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        if (bo.getType() == null || bo.getType() <= 0 || StrUtil.isBlank(bo.getAccountId())) {
            throw new IGGException(IGGExceptionCode.REQUEST_PARAM_ERROR);
        }
        Integer appId = header.getAppId();
        Long userId = header.getUserId();
        String accountId = bo.getAccountId().trim();

        EsThirdToUid exist = thirdToUidEsService.findByAccount(bo.getType(), accountId, appId);
        int isNew = 0;
        if (exist != null && exist.getUserId() != null) {
            userId = exist.getUserId();
        } else {
            isNew = 1;
            if (userId == null) {
                throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND);
            }
        }

        User user = userService.getUserInfo(userId);
        if (user == null) {
            throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND);
        }

        String ip = header.getIp();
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
        }
        user.setAccountType(bo.getType());
        user.setAccountId(accountId);
        user.setLastIp(ip);
        user.setLastTime(System.currentTimeMillis() / 1000);
        user.setAppLang(header.getAppLang());
        user.setSysLang(header.getSysLang());
        user.setVersionName(header.getVersionName());
        user.setAppVersion(header.getAppVersion());
        user.setSysVersion(header.getSysVersion());
        user.setDeviceModel(header.getDeviceModel());
        userService.updateByIdWithShard(user);

        if (isNew == 1) {
            EsThirdToUid bind = new EsThirdToUid();
            bind.setUserId(userId);
            bind.setType(bo.getType());
            bind.setAccountId(accountId);
            bind.setAppId(appId);
            thirdToUidEsService.insert(bind);
        }

        UserEsEntity es = UserConvert.INSTANCE.toEsUser(user);
        userEsService.updateById(es);
        userService.clearUserInfo(userId);

        String loginToken = JwtUtils.createJwt(userId);
        tokenService.setToken(userId, header.getDeviceId(), header.getPackageName(), loginToken);

        UserVo userVo = MapstructUtils.convert(user, UserVo.class);
        if (userVo != null) {
            userVo.setId(userId);
            userVo.setIsNewUser(isNew);
        }
        ThirdLoginVo vo = new ThirdLoginVo();
        vo.setToken(loginToken);
        vo.setUserInfo(userVo);
        return vo;
    }

    public void logout() {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        Long userId = header.getUserId();
        if (userId == null || userId <= 0) {
            throw new IGGException(IGGExceptionCode.LOGIC_ERROR_USER_NOT_FOUND);
        }

        List<EsThirdToUid> binds = thirdToUidEsService.listByUserId(userId);
        if (CollUtil.isNotEmpty(binds)) {
            for (EsThirdToUid bind : binds) {
                thirdToUidEsService.delete(bind);
            }
        }

        User user = userService.getUserInfo(userId);
        if (user != null) {
            List<DeviceToUidEntity> devices = deviceToUidEsService.listByDevice(user.getDeviceId(), header.getAppId());
            if (CollUtil.isNotEmpty(devices)) {
                for (DeviceToUidEntity d : devices) {
                    deviceToUidEsService.deleteById(d.getId());
                }
            }
            deviceManager.clearDevice(user.getDeviceId(), header.getAppId());
            tokenService.clearToken(userId, user.getDeviceId(), user.getPackageName());

            user.setAccountType(AccountTypeEnum.VISITOR.getCode());
            user.setFcmToken("");
            user.setAccountId("");
            user.setLastTime(System.currentTimeMillis() / 1000);
            userService.updateByIdWithShard(user);
            UserEsEntity es = UserConvert.INSTANCE.toEsUser(user);
            userEsService.updateById(es);
            userService.clearUserInfo(userId);
        }
    }
}
