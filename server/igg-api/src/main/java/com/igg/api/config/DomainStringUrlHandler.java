package com.igg.api.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.igg.api.config.annotation.Domain;
import com.igg.api.service.base.PackageConfigService;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;

import java.io.IOException;
import java.util.Objects;

/**
 * 数据脱敏json序列化工具
 *
 * @author Yjoioooo
 */
@Slf4j
public class DomainStringUrlHandler extends JsonSerializer<String> implements ContextualSerializer {

    private boolean check;
    @Override
    public void serialize(String url, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        try {
            HeaderRequest header = LoginApiHelper.getHeaderRequest();
            if (header == null || header.getPackageName() == null) {
                gen.writeString(url);
                return;
            }
            PackageConfigService configService = SpringUtils.getBean(PackageConfigService.class);
            gen.writeString(configService.transferDomain(url, header.getPackageName(), check));
        } catch (BeansException e) {
            log.error("域名替换失败, 采用默认处理 => {}", e.getMessage());
            gen.writeString(url);
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
        Domain annotation = property.getAnnotation(Domain.class);
        if (Objects.nonNull(annotation) && Objects.equals(String.class, property.getType().getRawClass())) {
            this.check = annotation.check();
            return this;
        }
        return prov.findValueSerializer(property.getType(), property);
    }
}