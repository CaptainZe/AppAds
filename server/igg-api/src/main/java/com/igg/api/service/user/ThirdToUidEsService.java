package com.igg.api.service.user;

import cn.hutool.core.util.StrUtil;
import com.igg.es.entity.EsThirdToUid;
import com.igg.es.mapper.ThirdToUidEsMapper;
import lombok.RequiredArgsConstructor;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 第三方账号 → 用户 ES 映射
 */
@Service
@RequiredArgsConstructor
public class ThirdToUidEsService {

    private final ThirdToUidEsMapper thirdToUidEsMapper;

    public EsThirdToUid findByAccount(Integer type, String accountId, Integer appId) {
        if (type == null || StrUtil.isBlank(accountId) || appId == null) {
            return null;
        }
        LambdaEsQueryWrapper<EsThirdToUid> qw = new LambdaEsQueryWrapper<>();
        qw.eq(EsThirdToUid::getType, type)
            .eq(EsThirdToUid::getAccountId, accountId)
            .eq(EsThirdToUid::getAppId, appId)
            .limit(1);
        return thirdToUidEsMapper.selectOne(qw);
    }

    public List<EsThirdToUid> listByUserId(Long userId) {
        LambdaEsQueryWrapper<EsThirdToUid> qw = new LambdaEsQueryWrapper<>();
        qw.eq(EsThirdToUid::getUserId, userId);
        return thirdToUidEsMapper.selectList(qw);
    }

    public void insert(EsThirdToUid entity) {
        if (entity.getId() == null) {
            entity.setId(entity.getType() + "_" + entity.getAccountId() + "_" + entity.getAppId());
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(System.currentTimeMillis());
        }
        thirdToUidEsMapper.insert(entity);
    }

    public void delete(EsThirdToUid entity) {
        if (entity == null || StrUtil.isBlank(entity.getId())) {
            return;
        }
        thirdToUidEsMapper.deleteById(entity.getId());
    }
}
