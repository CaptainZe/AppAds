package com.igg.api.utils;

import cn.hutool.core.util.StrUtil;
import com.igg.es.entity.UserEsEntity;
import com.igg.mybatis.domain.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper
public interface UserConvert {

    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    UserEsEntity userToEsUser(User entity);

    /**
     * MySQL join/last_time 为秒；ES / 后台筛选用毫秒；补 haveToken / location
     */
    default UserEsEntity toEsUser(User entity) {
        UserEsEntity es = userToEsUser(entity);
        if (es == null) {
            return null;
        }
        long threshold = 1_000_000_000_000L;
        if (es.getJoinTime() != null && es.getJoinTime() < threshold) {
            es.setJoinTime(es.getJoinTime() * 1000);
        }
        if (es.getLastTime() != null && es.getLastTime() < threshold) {
            es.setLastTime(es.getLastTime() * 1000);
        }
        es.setHaveToken(StrUtil.isNotBlank(entity.getFcmToken()) ? 1 : 0);
        if (StrUtil.isAllNotBlank(entity.getLat(), entity.getLon())) {
            es.setLocation(entity.getLat() + "," + entity.getLon());
        }
        return es;
    }
}
