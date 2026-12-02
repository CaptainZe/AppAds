package com.igg.common.core.utils;

import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
public class JacksonUtils {
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);// 忽略 null 值
        mapper.registerModules(new JavaTimeModule()); // 解决 LocalDateTime 的序列化
    }

    public static String beanToJson(Object o) {
        try {
            return mapper.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            log.warn("object cannot be serialized", e);
            return "";
        }
    }

    public static <T> T jsonToBean(ObjectMapper mapper, String jsonstr, Class<T> clazz) {
        try {
            return mapper.readValue(jsonstr, clazz);
        } catch (IOException e) {
            log.warn("content cannot be deserialized : " + jsonstr, e);
            return null;
        }
    }

    public static <T> T jsonToBean(String jsonstr, Class<T> clazz) {
        return jsonToBean(mapper, jsonstr, clazz);
    }

    public static <T> T jsonToBean(ObjectMapper mapper, String jsonstr, TypeReference<T> reference) {
        try {
            return mapper.readValue(jsonstr, reference);
        } catch (IOException e) {
            log.warn("content cannot be deserialized : " + jsonstr, e);
            return null;
        }
    }

    public static <T> T jsonToBean(String jsonstr, TypeReference<T> reference) {
        return jsonToBean(mapper, jsonstr, reference);
    }

    /**
     * ex:jedisTemplate.setex(cacheKey, JsonUtils.writeValueAsString(userModel), RedisConstant.USER_CACHE_TIEM);
     * 由于使用JsonUtils.writeValueAsString(userModel)将对象转为字符串时, 如果对象为null, 则返回null;
     * 如果此时, 将null进行缓存, 缓存值为 "null",
     * 因此获取redis缓存值后, 需要做一次检查
     */
    public static <T> T readValueForCache(String cacheData, Class<T> clazz) {
        if (cacheData.equals("null")) {
            return null;
        }

        return jsonToBean(mapper, cacheData, clazz);
    }

    /**
     * ex:jedisTemplate.setex(cacheKey, JsonUtils.writeValueAsString(userModel), RedisConstant.USER_CACHE_TIEM);
     * 由于使用JsonUtils.writeValueAsString(userModel)将对象转为字符串时, 如果对象为null, 则返回null;
     * 如果此时, 将null进行缓存, 缓存值为 "null",
     * 因此获取redis缓存值后, 需要做一次检查
     */
    public static <T> T readValueForCache(String cacheData, TypeReference<T> reference) {
        if (cacheData.equals("null")) {
            return null;
        }

        return jsonToBean(mapper, cacheData, reference);
    }

    public static Dict parseMap(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        try {
            return mapper.readValue(text, mapper.getTypeFactory().constructType(Dict.class));
        } catch (MismatchedInputException e) {
            // 类型不匹配说明不是json
            return null;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Dict> parseArrayMap(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        try {
            return mapper.readValue(text, mapper.getTypeFactory().constructCollectionType(List.class, Dict.class));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}