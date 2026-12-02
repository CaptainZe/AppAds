package com.igg.admin.domain.vo.bizconfig;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ShortcutBookmarkVo {

    private Long id;
    private String packageId;
    private String name;
    private String iconUrl;
    private String url;
    private String description;
    private Integer orderNum;
    private Integer status;
    private Long updateTime;
    private Long createTime;
}
