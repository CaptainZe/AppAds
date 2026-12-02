package com.igg.api.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.igg.api.service.base.PackageConfigService;
import com.igg.api.utils.DomainUtil;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;

import java.io.IOException;

/**
 * 全局API出参String URL域名替换
 */
@Slf4j
public class GlobalStaticDomainUrlSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        if (!DomainUtil.isStaticCdnUrl(value)) {
            gen.writeString(value);
            return;
        }
        try {
            HeaderRequest header = LoginApiHelper.getHeaderRequest();
            if (header == null || header.getPackageName() == null) {
                gen.writeString(value);
                return;
            }
            PackageConfigService configService = SpringUtils.getBean(PackageConfigService.class);
            gen.writeString(configService.transferStaticGcsDomain(value, header.getPackageName()));
        } catch (BeansException e) {
            log.error("[api-domain] 全局URL域名替换失败, fallback => {}", e.getMessage());
            gen.writeString(value);
        } catch (Exception e) {
            log.error("[api-domain] 全局URL域名替换异常, fallback", e);
            gen.writeString(value);
        }
    }
}