package com.igg.admin.domain.vo.bizconfig;

import lombok.Data;

@Data
public class DomainBlacklistVo {

    private Long id;
    private String domain;
    private String name;
    private Long updateTime;
    private Long createTime;
}
