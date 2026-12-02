package com.igg.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * GCS OAuth token 缓存
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GcsTokenVo {
    private String token;
    /** 过期时间毫秒 */
    private Long expire;
}
