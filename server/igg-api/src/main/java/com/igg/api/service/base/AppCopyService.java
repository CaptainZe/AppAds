package com.igg.api.service.base;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.igg.api.mapper.base.AppCopyMapper;
import com.igg.common.core.constant.BaseConstant;
import com.igg.common.core.constant.RedisConstant;
import com.igg.common.core.utils.ToolUtils;
import com.igg.mybatis.domain.AppCopy;
import com.igg.redis.utils.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * APP 文案读取：Redis 缓存 textKey → AppCopy，供接口按语言取值
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AppCopyService extends ServiceImpl<AppCopyMapper, AppCopy> implements IService<AppCopy> {

    public String getDefCopy(String key) {
        AppCopy copy = getCachedCopy(key);
        if (copy == null || StrUtil.isBlank(copy.getTextContent())) {
            return "";
        }
        return ToolUtils.getMutiLangText(copy.getTextContent(), BaseConstant.APP_LANG_DEFAULT);
    }

    public String getDefCopyOrDef(String key, String value) {
        String text = getDefCopy(key);
        return StrUtil.isBlank(text) ? value : text;
    }

    public String getCopy(String key, String appLang) {
        AppCopy copy = getCachedCopy(key);
        if (copy == null || StrUtil.isBlank(copy.getTextContent())) {
            return "";
        }
        String lang = StrUtil.blankToDefault(appLang, BaseConstant.APP_LANG_DEFAULT);
        return ToolUtils.getMutiLangText(copy.getTextContent(), lang);
    }

    public String getCopyOrDefault(String key, String appLang, String defaultValue) {
        String text = getCopy(key, appLang);
        return StrUtil.isBlank(text) ? defaultValue : text;
    }

    public void refreshCache() {
        RedisUtils.deleteObject(RedisConstant.APP_COPY_MAP);
        log.info("[app-copy] 刷新");
    }

    private AppCopy getCachedCopy(String key) {
        if (StrUtil.isBlank(key)) {
            log.warn("[app-copy] 文案 key 为空");
            return null;
        }
        return loadCopyMap().get(key.trim());
    }

    private Map<String, AppCopy> loadCopyMap() {
        Map<String, AppCopy> cached = RedisUtils.getCacheObject(RedisConstant.APP_COPY_MAP);
        if (cached != null) {
            return cached;
        }
        List<AppCopy> list = list();
        Map<String, AppCopy> map = new HashMap<>();
        if (list != null) {
            for (AppCopy item : list) {
                if (item != null && StrUtil.isNotBlank(item.getTextKey())) {
                    map.put(item.getTextKey().trim(), item);
                }
            }
        }
        RedisUtils.setCacheObject(RedisConstant.APP_COPY_MAP, map, Duration.ofSeconds(RedisConstant.DAY_EXPIRE));
        log.info("[app-copy] 加载 size={}", map.size());
        return map;
    }
}
