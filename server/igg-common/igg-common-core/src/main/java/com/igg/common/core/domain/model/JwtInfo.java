package com.igg.common.core.domain.model;

import lombok.Builder;
import lombok.Data;

/**
 * 位置信息
 */
@Data
@Builder
public class JwtInfo {
    private String deviceId;
    private String accountId;
    private Long userId;
    private Long expireTime;
}
