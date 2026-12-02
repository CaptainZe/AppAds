package com.igg.admin.service.push.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.igg.admin.domain.bo.push.NoticeVideoEditBo;
import com.igg.admin.domain.bo.push.NoticeVideoQueryBo;
import com.igg.admin.domain.bo.push.NoticeVideoSaveBo;
import com.igg.admin.domain.vo.push.NoticeVideoExcelVo;
import com.igg.admin.domain.vo.push.NoticeVideoVo;
import com.igg.admin.service.push.NoticeVideoService;
import com.igg.admin.service.toolbox.CoverImageTransferService;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.exception.base.BaseException;
import com.igg.mybatis.core.page.PageQuery;
import com.igg.mybatis.core.page.TableDataInfo;
import com.igg.mybatis.domain.push.NoticeVideo;
import com.igg.mybatis.mapper.push.NoticeVideoMapper;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 推送视频
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class NoticeVideoServiceImpl implements NoticeVideoService {

    private final NoticeVideoMapper baseMapper;
    private final CoverImageTransferService coverImageTransferService;

    private void invalidateCache() {
        RedisUtils.deleteObject(RedisConstant.NOTICE_VIDEO_MAP);
        log.info("[notice-video] 刷新缓存");
    }

    @Override
    public NoticeVideoVo queryById(Long id) {
        return toVo(baseMapper.selectById(id));
    }

    @Override
    public NoticeVideo queryJson(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public TableDataInfo<NoticeVideoVo> queryPageList(NoticeVideoQueryBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<NoticeVideo> lqw = buildQueryWrapper(bo);
        Page<NoticeVideo> result = baseMapper.selectPage(pageQuery.build(), lqw);
        return TableDataInfo.build(toVoList(result.getRecords()), result.getTotal());
    }

    private LambdaQueryWrapper<NoticeVideo> buildQueryWrapper(NoticeVideoQueryBo bo) {
        LambdaQueryWrapper<NoticeVideo> lqw = Wrappers.lambdaQuery();
        lqw.eq(StrUtil.isNotBlank(bo.getPackageId()), NoticeVideo::getPackageId, bo.getPackageId());
        lqw.eq(bo.getType() != null, NoticeVideo::getType, bo.getType());
        lqw.eq(bo.getStatus() != null, NoticeVideo::getStatus, bo.getStatus());
        lqw.orderByAsc(NoticeVideo::getOrderNum);
        lqw.orderByDesc(NoticeVideo::getUpdateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(NoticeVideoSaveBo bo) {
        NoticeVideo add = toEntity(bo);
        normalize(add);
        boolean ok = baseMapper.insert(add) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public Boolean updateByBo(NoticeVideoEditBo bo) {
        NoticeVideo update = toEntity(bo);
        if (baseMapper.selectById(update.getId()) == null) {
            throw new BaseException("推送视频不存在");
        }
        normalize(update);
        boolean ok = baseMapper.updateById(update) > 0;
        if (ok) {
            invalidateCache();
        }
        return ok;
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
    public List<NoticeVideoExcelVo> queryExcelVoList(NoticeVideoQueryBo bo) {
        List<NoticeVideo> list = baseMapper.selectList(buildQueryWrapper(bo));
        return list.stream().map(item -> {
            NoticeVideoExcelVo excel = new NoticeVideoExcelVo();
            excel.setId(item.getId());
            excel.setPackageId(item.getPackageId());
            excel.setType(item.getType());
            excel.setStatus(item.getStatus());
            excel.setImageUrl(item.getImageUrl());
            excel.setOrgImageUrl(item.getOrgImageUrl());
            excel.setUrl(item.getUrl());
            excel.setOrderNum(item.getOrderNum());
            return excel;
        }).collect(Collectors.toList());
    }

    @Override
    public Boolean insertOrUpdate(NoticeVideo entity) {
        if (entity == null) {
            return false;
        }
        normalize(entity);
        boolean ok;
        if (entity.getId() == null) {
            ok = baseMapper.insert(entity) > 0;
        } else {
            if (baseMapper.selectById(entity.getId()) == null) {
                throw new BaseException("推送视频不存在");
            }
            ok = baseMapper.updateById(entity) > 0;
        }
        if (ok) {
            invalidateCache();
        }
        return ok;
    }

    @Override
    public void compressImageAsync(Long assignId) {
        CompletableFuture.runAsync(() -> doCompressImage(assignId));
    }

    /**
     * 仅压缩当前 image_url（应为已转存的本站图）；不下载外链做转存。
     * org_image_url 为空时，把压缩前的 image_url 记入 org。
     */
    private void doCompressImage(Long assignId) {
        List<NoticeVideo> models = new ArrayList<>();
        if (assignId != null && assignId > 0) {
            NoticeVideo one = baseMapper.selectById(assignId);
            if (one != null) {
                models.add(one);
            }
        } else {
            models = baseMapper.selectList(Wrappers.lambdaQuery());
        }
        if (models.isEmpty()) {
            log.info("compressImage skip empty");
            return;
        }
        int total = models.size();
        int count = 0;
        log.info("compressImage start total={}", total);
        for (NoticeVideo model : models) {
            count++;
            Long id = model.getId();
            String current = model.getImageUrl();
            if (StrUtil.isBlank(current)) {
                log.info("compressImage total={}, count={}, id={}, blank imageUrl", total, count, id);
                continue;
            }
            String newUrl = coverImageTransferService.compressUpload(current);
            boolean ok = false;
            if (StrUtil.isNotBlank(newUrl) && !newUrl.equals(current)) {
                if (StrUtil.isBlank(model.getOrgImageUrl())) {
                    model.setOrgImageUrl(current);
                }
                model.setImageUrl(newUrl);
                ok = baseMapper.updateById(model) > 0;
                if (ok) {
                    invalidateCache();
                }
            }
            log.info("compressImage total={}, count={}, id={}, success={}", total, count, id, ok);
        }
        log.info("compressImage end total={}", total);
    }

    private void normalize(NoticeVideo video) {
        if (video.getType() == null) {
            video.setType(PushDataTypeEnum.HOT.getCode());
        }
        if (video.getImageUrl() == null) {
            video.setImageUrl("");
        }
        if (video.getOrgImageUrl() == null) {
            video.setOrgImageUrl("");
        }
        if (video.getUrl() == null) {
            video.setUrl("");
        }
        if (video.getOrderNum() == null) {
            video.setOrderNum(0);
        }
    }

    private NoticeVideo toEntity(NoticeVideoSaveBo bo) {
        NoticeVideo video = new NoticeVideo();
        video.setType(bo.getType());
        video.setPackageId(bo.getPackageId());
        video.setImageUrl(bo.getImageUrl());
        video.setOrgImageUrl(bo.getOrgImageUrl());
        video.setUrl(bo.getUrl());
        video.setOrderNum(bo.getOrderNum());
        video.setStatus(bo.getStatus());
        return video;
    }

    private NoticeVideo toEntity(NoticeVideoEditBo bo) {
        NoticeVideo video = new NoticeVideo();
        video.setId(bo.getId());
        video.setType(bo.getType());
        video.setPackageId(bo.getPackageId());
        video.setImageUrl(bo.getImageUrl());
        video.setOrgImageUrl(bo.getOrgImageUrl());
        video.setUrl(bo.getUrl());
        video.setOrderNum(bo.getOrderNum());
        video.setStatus(bo.getStatus());
        return video;
    }

    private List<NoticeVideoVo> toVoList(List<NoticeVideo> list) {
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private NoticeVideoVo toVo(NoticeVideo video) {
        if (video == null) {
            return null;
        }
        NoticeVideoVo vo = new NoticeVideoVo();
        vo.setId(video.getId());
        vo.setType(video.getType());
        vo.setPackageId(video.getPackageId());
        vo.setImageUrl(video.getImageUrl());
        vo.setOrgImageUrl(video.getOrgImageUrl());
        vo.setUrl(video.getUrl());
        vo.setOrderNum(video.getOrderNum());
        vo.setStatus(video.getStatus());
        vo.setUpdateTime(video.getUpdateTime());
        vo.setCreateTime(video.getCreateTime());
        return vo;
    }
}
