package com.igg.api.domain.vo.sys;

import com.igg.api.domain.dto.sys.ShortcutBookmarkDto;
import lombok.Data;

import java.util.List;

@Data
public class ShortcutBookmarkVo {
    private List<ShortcutBookmarkDto> list;
}
