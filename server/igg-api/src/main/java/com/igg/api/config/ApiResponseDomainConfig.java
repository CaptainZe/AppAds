package com.igg.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 仅HTTP响应Jackson转换器注册域名替换（不影响Redis等ObjectMapper）
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class ApiResponseDomainConfig implements WebMvcConfigurer {

    private final ObjectMapper objectMapper;

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 步骤1：复制ObjectMapper并注册String序列化器
        ObjectMapper apiMapper = objectMapper.copy();
        SimpleModule module = new SimpleModule("apiStaticDomainUrlModule");
        module.addSerializer(String.class, new GlobalStaticDomainUrlSerializer());
        apiMapper.registerModule(module);
        // 步骤2：替换HTTP JSON消息转换器
        for (int i = 0; i < converters.size(); i++) {
            HttpMessageConverter<?> converter = converters.get(i);
            if (converter instanceof MappingJackson2HttpMessageConverter oldConverter) {
                MappingJackson2HttpMessageConverter neuConverter = new MappingJackson2HttpMessageConverter(apiMapper);
                neuConverter.setSupportedMediaTypes(oldConverter.getSupportedMediaTypes());
                converters.set(i, neuConverter);
            }
        }
        log.info("[api-domain] registered GlobalStaticDomainUrlSerializer on HTTP Jackson converters");
    }
}
