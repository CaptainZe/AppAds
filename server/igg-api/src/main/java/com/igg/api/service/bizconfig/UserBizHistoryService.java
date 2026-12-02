package com.igg.api.service.bizconfig;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.igg.api.domain.dto.user.UserSearchHistoryDto;
import com.igg.api.domain.dto.user.UserShortcutBookmarkDto;
import com.igg.api.domain.bo.user.UserSearchHistoryReportBo;
import com.igg.api.domain.bo.user.UserShortcutBookmarkReportBo;
import com.igg.common.core.constant.BizConfigConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.JsonUtils;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户搜索历史 / 用户快捷书签（Redis zset 快照，对齐 app-vd）
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class UserBizHistoryService {

    public void reportSearchHistory(Long userId, UserSearchHistoryReportBo request) {
        if (userId == null || request == null || request.getStartTime() == null) {
            return;
        }
        String redisKey = String.format(RedisConstant.USER_SEARCH_HISTORY_KEY, userId);
        List<UserSearchHistoryDto> list = request.getList();
        String payload;
        if (CollUtil.isNotEmpty(list)) {
            List<UserSearchHistoryDto> sorted = list.stream()
                .sorted(Comparator.comparingLong(d -> d.getCreateTime() == null ? 0L : d.getCreateTime()))
                .collect(Collectors.toList());
            payload = JsonUtils.toJsonString(sorted);
        } else {
            payload = "[]";
        }
        addSnapshot(redisKey, request.getStartTime().doubleValue(), payload,
            BizConfigConstant.USER_SEARCH_HISTORY_STAY_MAX,
            Duration.ofDays(BizConfigConstant.USER_SEARCH_HISTORY_TTL_DAYS));
    }

    public List<UserSearchHistoryDto> getSearchHistory(Long userId) {
        if (userId == null) {
            return List.of();
        }
        String redisKey = String.format(RedisConstant.USER_SEARCH_HISTORY_KEY, userId);
        String json = latestSnapshot(redisKey);
        if (StrUtil.isBlank(json) || "[]".equals(json)) {
            return List.of();
        }
        List<UserSearchHistoryDto> list = JsonUtils.parseObject(json, new TypeReference<List<UserSearchHistoryDto>>() {});
        return list == null ? List.of() : list;
    }

    public void reportShortcutBookmark(Long userId, UserShortcutBookmarkReportBo request) {
        if (userId == null || request == null || request.getStartTime() == null) {
            return;
        }
        String redisKey = String.format(RedisConstant.USER_SHORTCUT_BOOKMARK_KEY, userId);
        List<UserShortcutBookmarkDto> list = request.getList();
        String payload = CollUtil.isNotEmpty(list) ? JsonUtils.toJsonString(list) : "[]";
        addSnapshot(redisKey, request.getStartTime().doubleValue(), payload,
            BizConfigConstant.USER_SHORTCUT_BOOKMARK_STAY_MAX,
            Duration.ofDays(BizConfigConstant.USER_SHORTCUT_BOOKMARK_TTL_DAYS));
    }

    public List<UserShortcutBookmarkDto> getShortcutBookmark(Long userId) {
        if (userId == null) {
            return List.of();
        }
        String redisKey = String.format(RedisConstant.USER_SHORTCUT_BOOKMARK_KEY, userId);
        String json = latestSnapshot(redisKey);
        if (StrUtil.isBlank(json) || "[]".equals(json)) {
            return List.of();
        }
        List<UserShortcutBookmarkDto> list = JsonUtils.parseObject(json, new TypeReference<List<UserShortcutBookmarkDto>>() {});
        return list == null ? List.of() : list;
    }

    private void addSnapshot(String redisKey, double score, String payload, long stayMax, Duration ttl) {
        RScoredSortedSet<String> zset = RedisUtils.getClient().getScoredSortedSet(redisKey);
        zset.add(score, payload);
        long total = zset.size();
        if (total > stayMax) {
            // 删除分数最低（最旧）的多余快照
            zset.removeRangeByRank(0, (int) (total - stayMax - 1));
        }
        zset.expire(ttl);
    }

    private String latestSnapshot(String redisKey) {
        RScoredSortedSet<String> zset = RedisUtils.getClient().getScoredSortedSet(redisKey);
        Collection<String> values = zset.valueRangeReversed(0, 0);
        if (CollUtil.isEmpty(values)) {
            return null;
        }
        return new ArrayList<>(values).get(0);
    }
}
