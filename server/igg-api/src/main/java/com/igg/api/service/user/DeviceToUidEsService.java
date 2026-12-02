package com.igg.api.service.user;

import com.igg.es.entity.DeviceToUidEntity;
import com.igg.es.mapper.DeviceToUidMapper;
import lombok.RequiredArgsConstructor;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * Device-to-user ES index access ({@link DeviceToUidMapper}).
 */
@Service
@RequiredArgsConstructor
public class DeviceToUidEsService {

    private final DeviceToUidMapper deviceToUidMapper;

    public DeviceToUidEntity findLatestByDevice(String deviceId, Integer appId) {
        LambdaEsQueryWrapper<DeviceToUidEntity> queryWrapper = new LambdaEsQueryWrapper<>();
        queryWrapper.eq(DeviceToUidEntity::getDeviceId, deviceId)
            .eq(DeviceToUidEntity::getAppId, appId)
            .orderByDesc(DeviceToUidEntity::getCreateTime)
            .limit(1);
        return deviceToUidMapper.selectOne(queryWrapper);
    }

    public List<DeviceToUidEntity> listByDevice(String deviceId, Integer appId) {
        LambdaEsQueryWrapper<DeviceToUidEntity> queryWrapper = new LambdaEsQueryWrapper<>();
        queryWrapper.eq(DeviceToUidEntity::getDeviceId, deviceId)
            .eq(DeviceToUidEntity::getAppId, appId)
            .orderByDesc(DeviceToUidEntity::getCreateTime);
        return deviceToUidMapper.selectList(queryWrapper);
    }

    public void insert(DeviceToUidEntity entity) {
        deviceToUidMapper.insert(entity);
    }

    public void deleteById(String id) {
        deviceToUidMapper.deleteById(id);
    }

    public void deleteBatchIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        deviceToUidMapper.deleteBatchIds(ids);
    }
}
