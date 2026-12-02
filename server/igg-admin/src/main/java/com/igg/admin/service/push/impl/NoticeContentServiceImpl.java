package com.igg.admin.service.push.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.push.NoticeContentEditBo;
import com.igg.admin.domain.bo.push.NoticeContentQueryBo;
import com.igg.admin.domain.bo.push.NoticeContentSaveBo;
import com.igg.admin.domain.vo.push.NoticeContentExcelVo;
import com.igg.admin.domain.vo.push.NoticeContentVo;
import com.igg.admin.service.push.NoticeContentService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeContent;
import com.igg.mybatis.mapper.push.NoticeContentMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 推送文案
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeContentServiceImpl implements NoticeContentService {

    private final NoticeContentMapper baseMapper;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_CONTENT_MAP);
        log.info("[notice-content] 刷新缓存");
    }

    @Override
    public NoticeContentVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public NoticeContent queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<NoticeContentVo> queryPageList(NoticeContentQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NoticeContent> lqw = buildQueryWrapper(bo);
        Page<NoticeContent> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<NoticeContent> buildQueryWrapper(NoticeContentQueryBo bo) {
        LambdaQueryWrapper<NoticeContent> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), NoticeContent::getPackageId, bo.getPackageId());
        lqw.eq(bo.getType() != null, NoticeContent::getType, bo.getType());
        lqw.eq(bo.getStatus() != null, NoticeContent::getStatus, bo.getStatus());
        lqw.orderByDesc(NoticeContent::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(NoticeContentSaveBo bo) {
        NoticeContent add = toEntity(bo);
        normalize(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(NoticeContentEditBo bo) {
        NoticeContent update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("推送文案不存在");
        }
        normalize(update);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    private void normalize(NoticeContent content) {
        if (content.getType() == null) {
            content.setType(PushDataTypeEnum.HOT.getCode());
        }
        if (content.getImage() == null) {
            content.setImage("");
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

    @Override
    public List<NoticeContentExcelVo> queryExcelVoList(NoticeContentQueryBo bo) {
        List<NoticeContent> list = baseMapper.selectList(buildQueryWrapper(bo));
        return list.stream().map(item -> {
            NoticeContentExcelVo excel = new NoticeContentExcelVo();
            excel.setId(item.getId());
            excel.setPackageId(item.getPackageId());
            excel.setType(item.getType());
            excel.setStatus(item.getStatus());
            excel.setImage(item.getImage());
            excel.setTitleMultiField(item.getTitle());
            excel.setBodyMultiField(item.getBody());
            return excel;
        }).collect(Collectors.toList());
    }

    @Override
    public Boolean insertOrUpdate(NoticeContent entity) {
        if (entity == null) {
            return false;
        }
        normalize(entity);
        boolean ok;
        if (entity.getId() == null) {
            ok = baseMapper.insert(entity) > 0;
        } else {
            if (baseMapper.selectById(entity.getId()) == null) {
                throw new BaseException("推送文案不存在");
            }
            ok = baseMapper.updateById(entity) > 0;
        }
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    private NoticeContent toEntity(NoticeContentSaveBo bo) {
        NoticeContent content = new NoticeContent();
        content.setPackageId(bo.getPackageId());
        content.setType(bo.getType());
        content.setTitle(bo.getTitle());
        content.setBody(bo.getBody());
        content.setImage(bo.getImage());
        content.setStatus(bo.getStatus());
        return content;
    }

    private NoticeContent toEntity(NoticeContentEditBo bo) {
        NoticeContent content = new NoticeContent();
        content.setId(bo.getId());
        content.setPackageId(bo.getPackageId());
        content.setType(bo.getType());
        content.setTitle(bo.getTitle());
        content.setBody(bo.getBody());
        content.setImage(bo.getImage());
        content.setStatus(bo.getStatus());
        return content;
    }

    private List<NoticeContentVo> toVoList(List<NoticeContent> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private NoticeContentVo toVo(NoticeContent content) {
        if (content == null) {
            return null;
        }
        NoticeContentVo vo = new NoticeContentVo();
        vo.setId(content.getId());
        vo.setPackageId(content.getPackageId());
        vo.setType(content.getType());
        vo.setTitle(content.getTitle());
        vo.setBody(content.getBody());
        vo.setImage(content.getImage());
        vo.setStatus(content.getStatus());
        vo.setUpdateTime(content.getUpdateTime());
        vo.setCreateTime(content.getCreateTime());
        return vo;
    }
}
