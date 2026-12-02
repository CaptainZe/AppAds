package com.igg.api.domain.bo.user;

import com.igg.api.domain.dto.user.UserShortcutBookmarkDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 上报用户快捷书签
 */
@Data
public class UserShortcutBookmarkReportBo {

    @NotNull(message = "startTime不能为空")
    @Min(value = 0, message = "startTime不能小于0")
    private Long startTime;

    @Valid
    @Size(max = 50, message = "快捷标签记录不能超过50个")
    private List<UserShortcutBookmarkDto> list;
}
