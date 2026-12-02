package com.igg.api.utils;

import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.push.UserQueryRedisReq;
import com.igg.common.core.enums.YesOrNoEnum;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.push.NoticeConf;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 业务推送辅助
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PushUtils {

    public static void slimUser(UserEsEntity user) {
        if (user == null) {
            return;
        }
        user.setJoinIp(null);
        user.setLastIp(null);
        user.setCity(null);
        user.setSysLang(null);
        user.setVersionName(null);
        user.setDeviceModel(null);
        user.setChannel(null);
        user.setGuid(null);
        user.setLat(null);
        user.setLon(null);
        user.setLocation(null);
        user.setAccountId(null);
    }

    public static String getRequestId(PushDataTypeEnum type) {
        String name = type == null ? "PUSH" : type.name();
        return name + "_" + System.currentTimeMillis();
    }

    public static void threadSleep(long millis) {
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[push] sleep interrupted: {}", e.getMessage());
        }
    }

    public static UserQueryRedisReq buildUserQueryRedisReq(NoticeConf noticeConf) {
        return UserQueryRedisReq.builder()
            .minVersion(noticeConf.getMinVersion())
            .maxVersion(noticeConf.getMaxVersion())
            .pushDataType(noticeConf.getPushDataType())
            .assignHours(parseHourList(noticeConf.getAssignHours()))
            .beginHour(noticeConf.getBeginHour())
            .endHour(noticeConf.getEndHour())
            .isTest(YesOrNoEnum.NO.getCode())
            .pageSize(1000)
            .build();
    }

    public static List<Integer> parseHourList(String assignHours) {
        List<Integer> list = new ArrayList<>();
        if (StrUtil.isBlank(assignHours)) {
            return list;
        }
        for (String part : assignHours.split("\\|")) {
            if (StrUtil.isBlank(part)) {
                continue;
            }
            try {
                list.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {
                // skip invalid
            }
        }
        return list;
    }

    public static long parseAppVersion(String appVersion) {
        if (StrUtil.isBlank(appVersion)) {
            return 0L;
        }
        try {
            return Long.parseLong(appVersion.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
