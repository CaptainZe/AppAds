package com.igg.api.domain.bo.push;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 从用户 Redis 队列游标拉取 + 过滤条件
 */
@Data
@Builder
public class UserQueryRedisReq {

    private Long minVersion;
    private Long maxVersion;
    private Long minLastTime;
    private Long maxLastTime;

    private Integer pushDataType;
    private List<Integer> assignHours;
    private Integer beginHour;
    private Integer endHour;

    private Integer isTest;
    private String testUserId;

    private String queueKey;
    private long start;
    private int pageSize;
}
