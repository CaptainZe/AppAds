package com.igg.common.core.domain.model;

import lombok.Builder;
import lombok.Data;

/**
 * IP 解析位置信息
 */
@Data
@Builder
public class LocationInfo {
    private String country;
    private String cityName;
    private String subdivisionName;
    private String postalCode;
    private Double lat;
    private Double lon;
}
