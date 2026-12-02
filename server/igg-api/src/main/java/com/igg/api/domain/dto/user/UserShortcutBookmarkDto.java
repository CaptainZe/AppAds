package com.igg.api.domain.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户快捷书签条目
 */
@Data
public class UserShortcutBookmarkDto implements Serializable {

    private String id;

    @NotBlank(message = "书签名称不能为空")
    private String name;

    private String iconUrl;

    @NotBlank(message = "书签地址不能为空")
    private String url;

    private String desc;

    private Integer index;
}
