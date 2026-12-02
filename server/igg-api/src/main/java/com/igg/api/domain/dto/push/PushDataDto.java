package com.igg.api.domain.dto.push;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PushDataDto {
    private String title;
    private String body;
    private String image;
    private String type;
    private String linkUrl;
    private String copyId;
    private String videoId;
}
