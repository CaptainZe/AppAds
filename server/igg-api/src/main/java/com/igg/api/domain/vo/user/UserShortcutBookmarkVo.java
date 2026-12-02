package com.igg.api.domain.vo.user;

import com.igg.api.domain.dto.user.UserShortcutBookmarkDto;
import lombok.Data;

import java.util.List;

@Data
public class UserShortcutBookmarkVo {
    private List<UserShortcutBookmarkDto> list;
}
