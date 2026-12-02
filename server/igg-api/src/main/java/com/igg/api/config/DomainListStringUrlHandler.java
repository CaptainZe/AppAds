package com.igg.api.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.igg.api.service.base.PackageConfigService;
import com.igg.common.core.domain.model.HeaderRequest;
import com.igg.common.core.helper.LoginApiHelper;
import com.igg.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;

import java.io.IOException;
import java.util.List;

/**
 * 数据脱敏json序列化工具
 *
 * @author Yjoioooo
 */
@Slf4j
public class DomainListStringUrlHandler extends JsonSerializer<List<String>>{

    @Override
    public void serialize(List<String> urls, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        try {
            HeaderRequest headerRequest = LoginApiHelper.getHeaderRequest();
            if (headerRequest == null || headerRequest.getPackageName() == null) {
                gen.writeObject(urls);
                return;
            }
            PackageConfigService configService = SpringUtils.getBean(PackageConfigService.class);
            String packageName = headerRequest.getPackageName();
            urls = urls.stream().map(Object::toString)
                    .map(url -> configService.transferStaticGcsDomain(url, packageName)).toList();
            gen.writeObject(urls);
        } catch (BeansException e) {
            log.error("域名替换失败, 采用默认处理 => {}", e.getMessage());
            gen.writeObject(urls);
        }
    }

}