package com.igg.admin.domain.bo.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class PackageConfigQueryBo {
    @Schema(name = "platform", description = "platform")
    private Integer platform;
    @Schema(name = "package_name", description = "package name")
    private String packageName;
    @Schema(name = "package_id", description = "package id")
    private String packageId;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Map<String, Object> params = new HashMap<>();
}