package com.igg.api.domain.bo.user;

import com.igg.api.domain.dto.user.UserSearchHistoryDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 上报用户搜索历史
 */
@Data
public class UserSearchHistoryReportBo {

    @NotNull(message = "startTime不能为空")
    @Min(value = 0, message = "startTime不能小于0")
    private Long startTime;

    @Valid
    @Size(max = 20, message = "搜索历史记录不能超过20个")
    private List<UserSearchHistoryDto> list;
}
