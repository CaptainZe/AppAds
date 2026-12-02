package com.igg.api.domain.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户搜索历史条目
 */
@Data
public class UserSearchHistoryDto {

    @NotBlank(message = "搜索内容不能为空")
    private String name;

    private Long createTime;
}
