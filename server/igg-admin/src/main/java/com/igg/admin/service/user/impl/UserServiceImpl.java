package com.igg.admin.service.user.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.admin.domain.bo.user.UserEditBo;
import com.igg.admin.domain.bo.user.UserQueryBo;
import com.igg.admin.domain.vo.user.UserEsVo;
import com.igg.admin.mapper.user.UserMapper;
import com.igg.admin.service.base.PackageConfigService;
import com.igg.admin.service.user.UserService;
import com.igg.common.core.utils.MapstructUtils;
import com.igg.es.entity.UserEsEntity;
import com.igg.es.mapper.UserEsMapper;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.User;
import com.igg.mybatis.shard.UserTableContextHolder;
import lombok.RequiredArgsConstructor;
import org.dromara.easyes.core.biz.EsPageInfo;
import org.dromara.easyes.core.conditions.select.LambdaEsQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 用户 Service（列表读 ES，对齐 biz_user）
 */
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper baseMapper;
    private final UserEsMapper userEsMapper;
    private final PackageConfigService packageConfigService;

    @Override
    public UserEsVo queryById(String id) {
        return MapstructUtils.convert(userEsMapper.selectById(id), new UserEsVo());
    }

    @Override
    public TableDataInfo<UserEsVo> queryPageList(UserQueryBo bo, PageQuery pageQuery) {
        Map<String, Object> params = bo.getParams();
        LambdaEsQueryWrapper<UserEsEntity> lqw = new LambdaEsQueryWrapper<>();
        lqw.eq(bo.getId() != null, UserEsEntity::getId, bo.getId());
        lqw.eq(bo.getUserType() != null, UserEsEntity::getUserType, bo.getUserType());
        lqw.eq(bo.getHaveToken() != null, UserEsEntity::getHaveToken, bo.getHaveToken());
        lqw.eq(StrUtil.isNotBlank(bo.getAppVersion()), UserEsEntity::getAppVersion, bo.getAppVersion());
        lqw.eq(bo.getAccountType() != null, UserEsEntity::getAccountType, bo.getAccountType());
        lqw.like(StrUtil.isNotBlank(bo.getPackageName()), UserEsEntity::getPackageName, bo.getPackageName());
        lqw.eq(bo.getPlatform() != null, UserEsEntity::getPlatform, bo.getPlatform());
        lqw.eq(StrUtil.isNotBlank(bo.getDeviceId()), UserEsEntity::getDeviceId, bo.getDeviceId());
        lqw.eq(StrUtil.isNotBlank(bo.getJoinCountry()), UserEsEntity::getJoinCountry, bo.getJoinCountry());
        lqw.eq(StrUtil.isNotBlank(bo.getLastCountry()), UserEsEntity::getLastCountry, bo.getLastCountry());
        lqw.eq(StrUtil.isNotBlank(bo.getFcmToken()), UserEsEntity::getFcmToken, bo.getFcmToken());
        lqw.eq(StrUtil.isNotBlank(bo.getAccountId()), UserEsEntity::getAccountId, bo.getAccountId());
        if (params != null && params.get("beginJoinTime") != null && params.get("endJoinTime") != null) {
            lqw.between(UserEsEntity::getJoinTime,
                DateUtil.parseDateTime(params.get("beginJoinTime").toString()).getTime(),
                DateUtil.parseDateTime(params.get("endJoinTime").toString()).getTime());
        }
        if (params != null && params.get("beginLastTime") != null && params.get("endLastTime") != null) {
            lqw.between(UserEsEntity::getLastTime,
                DateUtil.parseDateTime(params.get("beginLastTime").toString()).getTime(),
                DateUtil.parseDateTime(params.get("endLastTime").toString()).getTime());
        }
        lqw.orderByDesc(UserEsEntity::getJoinTime);
        EsPageInfo<UserEsEntity> pageInfo = userEsMapper.pageQuery(lqw, pageQuery.getPageNum(), pageQuery.getPageSize());
        List<UserEsEntity> list = pageInfo.getList();
        List<UserEsVo> userEsVos = new ArrayList<>();
        if (CollUtil.isEmpty(list)) {
            return TableDataInfo.build(userEsVos, pageInfo.getTotal());
        }
        Map<String, String> map = packageConfigService.queryNameCache();
        list.forEach(item -> {
            UserEsVo userEsVo = MapstructUtils.convert(item, new UserEsVo());
            if (Objects.nonNull(userEsVo) && StrUtil.isNotBlank(item.getPackageName())) {
                userEsVo.setPackageName(map.getOrDefault(item.getPackageName(), item.getPackageName()));
            }
            userEsVos.add(userEsVo);
        });
        return TableDataInfo.build(userEsVos, pageInfo.getTotal());
    }

    @Override
    public Boolean updateByBo(UserEditBo bo) {
        User update = new User();
        update.setId(bo.getId());
        update.setUserType(bo.getUserType());
        Boolean ok = UserTableContextHolder.executeInUserTable(bo.getId(), () -> baseMapper.updateById(update) > 0);
        if (Boolean.TRUE.equals(ok)) {
            UserEsEntity userEsEntity = new UserEsEntity();
            userEsEntity.setId(bo.getId().toString());
            userEsEntity.setUserType(bo.getUserType());
            userEsMapper.updateById(userEsEntity);
        }
        return ok;
    }
}
