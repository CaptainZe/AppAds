package com.igg.admin.domain.vo.base;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 凭证管理视图对象
 */
@Data
@ExcelIgnoreUnannotated
public class CertVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(name = "id", description = "主键ID")
    private Long id;

    @Schema(name = "cert_type", description = "凭证类型，1-OSS，2-推送(FCM/APNS)")
    private Integer certType;

    @Schema(name = "cert_key", description = "凭证 key，唯一")
    private String certKey;

    @Schema(name = "cert_content", description = "凭证内容")
    private String certContent;

    @Schema(name = "version", description = "版本号")
    private Integer version;

    @Schema(name = "update_time", description = "更新时间")
    private Long updateTime;

    @Schema(name = "create_time", description = "创建时间")
    private Long createTime;
}
