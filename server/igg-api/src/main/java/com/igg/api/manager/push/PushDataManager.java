package com.igg.api.manager.push;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.igg.api.domain.bo.push.PushDataBo;
import com.igg.api.domain.dto.push.PushDataDto;
import com.igg.api.domain.vo.push.PushDataVo;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.service.push.NoticeContentService;
import com.igg.api.service.push.NoticeVideoService;
import com.igg.api.utils.DomainUtil;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.enums.push.PushDataTypeEnum;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.domain.PackageConfig;
import com.igg.mybatis.domain.push.NoticeContent;
import com.igg.mybatis.domain.push.NoticeVideo;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 客户端拉推送素材（擦边 / 热门）；无 language 过滤视频；结果缓存 1h
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PushDataManager {

    private final PackageConfigService packageConfigService;
    private final NoticeContentService noticeContentService;
    private final NoticeVideoService noticeVideoService;

    public PushDataVo getEdgingVideoPush(PushDataBo request) {
        return buildPush(PushDataTypeEnum.EDGING, RedisConstant.PUSH_EDGING_VIDEO_DATA_KEY, request);
    }

    public PushDataVo getHotVideoPush(PushDataBo request) {
        return buildPush(PushDataTypeEnum.HOT, RedisConstant.PUSH_HOT_VIDEO_DATA_KEY, request);
    }

    private PushDataVo buildPush(PushDataTypeEnum type, String redisKeyTpl, PushDataBo request) {
        if (request == null) {
            request = new PushDataBo();
        }
        request.normalize();

        HeaderRequest header = LoginApiHelper.getHeaderRequest();
        String packageName = header != null ? header.getPackageName() : null;
        String appLang = header != null ? header.getAppLang() : null;
        String packageId = packageConfigService.getPackageId(packageName);
        String gcsDomain = resolveGcsDomain(packageName);

        if (StrUtil.isBlank(packageId)) {
            return emptyVo();
        }

        String redisKey = String.format(redisKeyTpl, packageId, StrUtil.blankToDefault(appLang, ""), request.getScene());
        PushDataVo cached = RedisUtils.getCacheObject(redisKey);
        if (cached != null) {
            return cached;
        }

        log.info("[push-data] {} miss cache key={}", type.name(), redisKey);

        List<NoticeContent> contents = noticeContentService.queryList(packageId, type.getCode());
        List<NoticeVideo> videos = noticeVideoService.queryList(packageId, type.getCode());

        PushDataVo response = emptyVo();
        if (CollUtil.isNotEmpty(contents) && CollUtil.isNotEmpty(videos)) {
            NoticeContent copy = randomContent(contents, request.getFilterCopyIds());
            NoticeVideo video = randomVideo(videos, request.getFilterVideoIds());
            if (copy != null && video != null) {
                PushDataDto data = PushDataDto.builder()
                    .title(ToolUtils.getMutiLangText(copy.getTitle(), appLang))
                    .body(ToolUtils.getMutiLangText(copy.getBody(), appLang))
                    .image(DomainUtil.replaceGcsDomain(video.getImageUrl(), gcsDomain))
                    .type(String.valueOf(type.getCode()))
                    .linkUrl(video.getUrl())
                    .copyId(copy.getId() == null ? null : copy.getId().toString())
                    .videoId(video.getId() == null ? null : video.getId().toString())
                    .build();
                response.setData(data);
            }
        }

        RedisUtils.setCacheObject(redisKey, response, Duration.ofSeconds(RedisConstant.HOUR_EXPIRE));
        return response;
    }

    private String resolveGcsDomain(String packageName) {
        if (StrUtil.isBlank(packageName)) {
            return null;
        }
        PackageConfig config = packageConfigService.getPackageConfig(packageName);
        return config == null ? null : config.getGcsDomain();
    }

    private PushDataVo emptyVo() {
        return new PushDataVo();
    }

    private NoticeContent randomContent(List<NoticeContent> pool, List<String> filterIds) {
        List<NoticeContent> after = filterById(pool, filterIds, c -> c.getId() == null ? null : c.getId().toString());
        if (CollUtil.isEmpty(after)) {
            return pool.get(0);
        }
        return after.get(ThreadLocalRandom.current().nextInt(after.size()));
    }

    private NoticeVideo randomVideo(List<NoticeVideo> pool, List<String> filterIds) {
        List<NoticeVideo> after = filterById(pool, filterIds, v -> v.getId() == null ? null : v.getId().toString());
        if (CollUtil.isEmpty(after)) {
            return pool.get(0);
        }
        return after.get(ThreadLocalRandom.current().nextInt(after.size()));
    }

    private <T> List<T> filterById(List<T> pool, List<String> filterIds, java.util.function.Function<T, String> idFn) {
        if (CollUtil.isEmpty(filterIds)) {
            return new ArrayList<>(pool);
        }
        List<T> after = new ArrayList<>();
        for (T item : pool) {
            String id = idFn.apply(item);
            if (id != null && filterIds.contains(id)) {
                continue;
            }
            after.add(item);
        }
        return after;
    }
}
