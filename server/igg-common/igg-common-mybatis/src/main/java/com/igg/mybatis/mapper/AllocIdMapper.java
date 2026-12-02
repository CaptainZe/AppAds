package com.igg.mybatis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.igg.common.core.constant.Constants;
import com.igg.mybatis.domain.AllocId;

/**
 * 递增id记录器 Mapper
 */
public interface AllocIdMapper extends BaseMapper<AllocId> {
    default AllocId findByType(int type) {
        return selectOne(Wrappers.<AllocId>lambdaQuery().eq(AllocId::getType, type).last(Constants.LIMIT_ONE));
    }

    default int insertOrUpdate(AllocId allocId) {
        long now = System.currentTimeMillis();
        allocId.setUpdateTime(now);
        if (allocId.getId() == null && allocId.getCreateTime() == null) {
            allocId.setCreateTime(now);
        }
        return allocId.getId() != null ? updateById(allocId) : insert(allocId);
    }
}