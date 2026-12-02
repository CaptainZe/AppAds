package com.igg.api.domain.dto.sys;

import lombok.Data;

/**
 * 系统快捷书签（客户端）
 */
@Data
public class ShortcutBookmarkDto {

    private String id;
    private String name;
    private String iconUrl;
    private String url;
    private String desc;
    private Integer index;
}
