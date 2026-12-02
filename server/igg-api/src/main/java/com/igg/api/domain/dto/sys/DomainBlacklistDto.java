package com.igg.api.domain.dto.sys;

import lombok.Data;

/**
 * 域名黑名单（客户端）
 */
@Data
public class DomainBlacklistDto {

    private Long id;
    private String domain;
    private String name;
}
