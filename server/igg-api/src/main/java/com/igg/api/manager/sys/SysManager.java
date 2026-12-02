package com.igg.api.manager.sys;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.dto.sys.DomainBlacklistDto;
import com.igg.api.domain.dto.sys.ShortcutBookmarkDto;
import com.igg.api.domain.vo.sys.AppParamItemVo;
import com.igg.api.domain.vo.sys.AppParamsVo;
import com.igg.api.domain.vo.sys.CheckVersionVo;
import com.igg.api.domain.vo.sys.DomainBlacklistVo;
import com.igg.api.domain.vo.sys.ShortcutBookmarkVo;
import com.igg.api.domain.vo.sys.UpdateVersionVo;
import com.igg.api.service.base.AppParamsService;
import com.igg.api.service.base.AppVersionService;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.bizconfig.DomainBlacklistService;
import com.igg.api.service.bizconfig.ShortcutBookmarkService;
import com.igg.api.utils.DomainUtil;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.domain.AppVersion;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.mybatis.domain.bizconfig.DomainBlacklist;
import com.igg.mybatis.domain.bizconfig.ShortcutBookmark;
import com.igg.mybatis.domain.dto.AppParamItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用业务（版本 / 客户端参数 / 快捷书签 / 域名黑名单）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SysManager {

    private final AppVersionService appVersionService;
    private final AppParamsService appParamsService;
    private final PackageConfigService packageConfigService;
    private final ShortcutBookmarkService shortcutBookmarkService;
    private final DomainBlacklistService domainBlacklistService;

    public CheckVersionVo checkVersion() {
        CheckVersionVo vo = new CheckVersionVo();
        HeaderRequest headerRequest = LoginApiHelper.getHeaderRequest();
        AppVersion appVersion = appVersionService.getNewVersion(
                headerRequest.getOs(),
                Long.valueOf(headerRequest.getAppVersion()),
                headerRequest.getPackageName());
        if (appVersion != null) {
            UpdateVersionVo updateVersionVo = UpdateVersionVo.builder()
                    .appVersion(appVersion.getVersionId())
                    .clientVersion(appVersion.getClientVersion())
                    .forceUpdate(appVersion.getForceUpdate())
                    .remindType(appVersion.getRemindType())
                    .updateMethod(appVersion.getUpdateMethod())
                    .downloadUrl(appVersion.getDownloadUrl())
                    .redirectUrl(appVersion.getRedirectUrl())
                    .content(ToolUtils.getMutiLangText(appVersion.getContents(), headerRequest.getAppLang()))
                    .title(ToolUtils.getMutiLangText(appVersion.getTitle(), headerRequest.getAppLang()))
                    .build();
            vo.setUpdate(1);
            vo.setInfo(updateVersionVo);
        }
        return vo;
    }

    public AppParamsVo appParams() {
        HeaderRequest headerRequest = LoginApiHelper.getHeaderRequest();
        String packageId = headerRequest.getAppId() == null ? null : headerRequest.getAppId().toString();
        List<AppParamItem> items = appParamsService.getParamListByPackageId(packageId);
        List<AppParamItemVo> params = new ArrayList<>(items.size());
        for (AppParamItem item : items) {
            if (item == null) {
                continue;
            }
            params.add(AppParamItemVo.builder().key(item.getKey()).value(item.getValue()).build());
        }
        return AppParamsVo.builder().params(params).build();
    }

    public ShortcutBookmarkVo getShortcutBookmark() {
        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        String packageName = header != null ? header.getPackageName() : null;
        String packageId = packageConfigService.getPackageId(packageName);
        String gcsDomain = resolveGcsDomain(packageName);

        ShortcutBookmarkVo vo = new ShortcutBookmarkVo();
        List<ShortcutBookmark> list = shortcutBookmarkService.queryByPackageId(packageId);
        List<ShortcutBookmarkDto> dtoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            for (ShortcutBookmark item : list) {
                ShortcutBookmarkDto dto = new ShortcutBookmarkDto();
                dto.setId(item.getId() == null ? null : item.getId().toString());
                dto.setName(item.getName());
                dto.setIconUrl(DomainUtil.replaceGcsDomain(item.getIconUrl(), gcsDomain));
                dto.setUrl(item.getUrl());
                dto.setDesc(item.getDescription());
                dto.setIndex(item.getOrderNum());
                dtoList.add(dto);
            }
        }
        vo.setList(dtoList);
        return vo;
    }

    public DomainBlacklistVo getVideoBlackList() {
        DomainBlacklistVo vo = new DomainBlacklistVo();
        List<DomainBlacklist> list = domainBlacklistService.queryAll();
        List<DomainBlacklistDto> dtoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            for (DomainBlacklist item : list) {
                DomainBlacklistDto dto = new DomainBlacklistDto();
                dto.setId(item.getId());
                dto.setDomain(item.getDomain());
                dto.setName(item.getName());
                dtoList.add(dto);
            }
        }
        vo.setList(dtoList);
        return vo;
    }

    private String resolveGcsDomain(String packageName) {
        if (StrUtil.isBlank(packageName)) {
            return null;
        }
        PackageConfig config = packageConfigService.getPackageConfig(packageName);
        return config == null ? null : config.getGcsDomain();
    }
}
