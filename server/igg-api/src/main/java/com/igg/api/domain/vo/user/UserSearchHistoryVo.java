package com.igg.api.domain.vo.user;

import com.igg.api.domain.dto.user.UserSearchHistoryDto;
import lombok.Data;

import java.util.List;

@Data
public class UserSearchHistoryVo {
    private List<UserSearchHistoryDto> list;
}
