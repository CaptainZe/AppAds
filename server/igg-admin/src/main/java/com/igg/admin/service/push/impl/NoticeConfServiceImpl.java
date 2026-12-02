package com.igg.admin.service.push.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.push.NoticeConfEditBo;
import com.igg.admin.domain.bo.push.NoticeConfQueryBo;
import com.igg.admin.domain.bo.push.NoticeConfSaveBo;
import com.igg.admin.domain.vo.push.NoticeConfVo;
import com.igg.admin.service.push.NoticeConfService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.enums.push.PushNoticeTypeEnum;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeConf;
import com.igg.mybatis.mapper.push.NoticeConfMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 推送任务
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeConfServiceImpl implements NoticeConfService {

    /** 每档秒数；槽位 0～5 → [slot*600, (slot+1)*600) */
    private static final int TRIGGER_SLOT_SEC = 600;
    private static final int TRIGGER_SLOT_MAX = 5;

    private final NoticeConfMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_CONF_LIST);
        log.info("[notice-conf] 刷新缓存");
    }

    @Override
    public NoticeConfVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public NoticeConf queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<NoticeConfVo> queryPageList(NoticeConfQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NoticeConf> lqw = buildQueryWrapper(bo);
        Page<NoticeConf> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<NoticeConf> buildQueryWrapper(NoticeConfQueryBo bo) {
        LambdaQueryWrapper<NoticeConf> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), NoticeConf::getPackageId, bo.getPackageId());
        lqw.eq(bo.getStatus() != null, NoticeConf::getStatus, bo.getStatus());
        lqw.eq(bo.getPushDataType() != null, NoticeConf::getPushDataType, bo.getPushDataType());
        lqw.orderByDesc(NoticeConf::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(NoticeConfSaveBo bo) {
        NoticeConf add = toEntity(bo);
        normalize(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(NoticeConfEditBo bo) {
        NoticeConf update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("推送任务不存在");
        }
        normalize(update);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    private void normalize(NoticeConf conf) {
        if (conf.getMinVersion() == null) {
            conf.setMinVersion(0L);
        }
        if (conf.getMaxVersion() == null) {
            conf.setMaxVersion(0L);
        }
        if (conf.getSendInterval() == null) {
            conf.setSendInterval(1);
        }
        if (conf.getPushDataType() == null) {
            conf.setPushDataType(PushDataTypeEnum.HOT.getCode());
        }
        if (conf.getNoticeType() == null) {
            conf.setNoticeType(PushNoticeTypeEnum.NOTIFICATION.getCode());
        }
        if (conf.getAssignHours() == null) {
            conf.setAssignHours("");
        }
        if (conf.getBeginHour() == null) {
            conf.setBeginHour(0);
        }
        if (conf.getEndHour() == null) {
            conf.setEndHour(0);
        }
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        boolean ok = baseMapper.deleteBatchIds(ids) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    private NoticeConf toEntity(NoticeConfSaveBo bo) {
        NoticeConf conf = new NoticeConf();
        conf.setPackageId(bo.getPackageId());
        conf.setMinVersion(bo.getMinVersion());
        conf.setMaxVersion(bo.getMaxVersion());
        conf.setTriggerTime(resolveTriggerSeconds(bo.getTriggerTimeSlot()));
        conf.setStatus(bo.getStatus());
        conf.setSendInterval(bo.getSendInterval());
        conf.setPushDataType(bo.getPushDataType());
        conf.setNoticeType(bo.getNoticeType());
        conf.setAssignHours(bo.getAssignHours());
        conf.setBeginHour(bo.getBeginHour());
        conf.setEndHour(bo.getEndHour());
        return conf;
    }

    private NoticeConf toEntity(NoticeConfEditBo bo) {
        NoticeConf conf = new NoticeConf();
        conf.setId(bo.getId());
        conf.setPackageId(bo.getPackageId());
        conf.setMinVersion(bo.getMinVersion());
        conf.setMaxVersion(bo.getMaxVersion());
        conf.setTriggerTime(resolveTriggerSeconds(bo.getTriggerTimeSlot()));
        conf.setStatus(bo.getStatus());
        conf.setSendInterval(bo.getSendInterval());
        conf.setPushDataType(bo.getPushDataType());
        conf.setNoticeType(bo.getNoticeType());
        conf.setAssignHours(bo.getAssignHours());
        conf.setBeginHour(bo.getBeginHour());
        conf.setEndHour(bo.getEndHour());
        return conf;
    }

    /** 槽位 0～5 → [slot*600, (slot+1)*600) 随机秒 */
    private int resolveTriggerSeconds(Integer slot) {
        if (slot == null || slot < 0 || slot > TRIGGER_SLOT_MAX) {
            throw new BaseException("触发时间槽位无效，应为 0～5");
        }
        int from = slot * TRIGGER_SLOT_SEC;
        int to = (slot + 1) * TRIGGER_SLOT_SEC;
        return ThreadLocalRandom.current().nextInt(from, to);
    }

    /** 落库秒 → 槽位 floor(sec/600)，钳制到 0～5 */
    private Integer toTriggerSlot(Integer triggerTime) {
        if (triggerTime == null) {
            return null;
        }
        int slot = triggerTime / TRIGGER_SLOT_SEC;
        if (slot < 0) {
            return 0;
        }
        if (slot > TRIGGER_SLOT_MAX) {
            return TRIGGER_SLOT_MAX;
        }
        return slot;
    }

    private List<NoticeConfVo> toVoList(List<NoticeConf> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private NoticeConfVo toVo(NoticeConf conf) {
        if (conf == null) {
            return null;
        }
        NoticeConfVo vo = new NoticeConfVo();
        vo.setId(conf.getId());
        vo.setPackageId(conf.getPackageId());
        vo.setMinVersion(conf.getMinVersion());
        vo.setMaxVersion(conf.getMaxVersion());
        vo.setTriggerTime(conf.getTriggerTime());
        vo.setTriggerTimeSlot(toTriggerSlot(conf.getTriggerTime()));
        vo.setStatus(conf.getStatus());
        vo.setSendInterval(conf.getSendInterval());
        vo.setPushDataType(conf.getPushDataType());
        vo.setNoticeType(conf.getNoticeType());
        vo.setAssignHours(conf.getAssignHours());
        vo.setBeginHour(conf.getBeginHour());
        vo.setEndHour(conf.getEndHour());
        vo.setUpdateTime(conf.getUpdateTime());
        vo.setCreateTime(conf.getCreateTime());
        return vo;
    }
}
