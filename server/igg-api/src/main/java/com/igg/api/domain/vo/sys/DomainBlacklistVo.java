package com.igg.api.domain.vo.sys;

import com.igg.api.domain.dto.sys.DomainBlacklistDto;
import lombok.Data;

import java.util.List;

@Data
public class DomainBlacklistVo {
    private List<DomainBlacklistDto> list;
}
