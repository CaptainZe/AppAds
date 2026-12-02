package com.igg.api.service.user;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.api.domain.bo.user.UserFeedbackBo;
import com.igg.api.domain.vo.ResultVo;
import com.igg.api.mapper.user.UserFeedbackMapper;
import com.igg.api.service.base.PackageConfigService;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.ip.GeoIPUtils;
import com.igg.mybatis.domain.UserFeedback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户反馈
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserFeedbackService extends ServiceImpl<UserFeedbackMapper, UserFeedback> {

    private final PackageConfigService packageConfigService;

    public ResultVo<Boolean> saveFeedback(UserFeedbackBo bo) {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        UserFeedback row = new UserFeedback();
        row.setPackageId(StrUtil.blankToDefault(packageConfigService.getPackageId(header.getPackageName()),
            header.getAppId() == null ? "" : header.getAppId().toString()));
        row.setUserId(header.getUserId());
        row.setContent(StrUtil.blankToDefault(bo.getContent(), ""));
        row.setFiles(StrUtil.blankToDefault(bo.getFiles(), ""));
        row.setEmail(StrUtil.blankToDefault(bo.getEmail(), ""));
        row.setPlatform(header.getOs());
        row.setAppVersion((long) header.getAppVersionInt());
        row.setOsVersion(StrUtil.blankToDefault(header.getSysVersion(), ""));
        row.setDeviceModel(StrUtil.blankToDefault(header.getDeviceModel(), ""));
        row.setIp(StrUtil.blankToDefault(header.getIp(), ""));
        row.setAppLang(StrUtil.blankToDefault(header.getAppLang(), ""));
        row.setCountry(StrUtil.blankToDefault(GeoIPUtils.doParseIP2Country(header.getIp()), ""));
        row.setCreateTime(System.currentTimeMillis());
        return ResultVo.data(save(row));
    }
}
