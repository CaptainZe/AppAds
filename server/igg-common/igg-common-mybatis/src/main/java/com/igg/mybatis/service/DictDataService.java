package com.igg.mybatis.service;

import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.igg.common.core.utils.EnvUtils;
import com.igg.mybatis.domain.DictData;
import com.igg.mybatis.mapper.DictDataMapper;
import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class DictDataService extends ServiceImpl<DictDataMapper, DictData> implements IService<DictData> {
    private LoadingCache<String, List<DictData>> cache = null;
    @PostConstruct
    public void init() {
        cache = CacheBuilder.newBuilder()
                .initialCapacity(10) // 初始容量
                .maximumSize(80) // 最大容量
                .expireAfterWrite(EnvUtils.isProd() ? 10 : 1, TimeUnit.MINUTES) // 写入后过期时间
                .build(new CacheLoader<String, List<DictData>>() {
                           // 当缓存未命中时，自动加载数据的方法
                           @NotNull
                           @Override
                           public List<DictData> load(@NotNull String key){
                               return list(Wrappers.<DictData>lambdaQuery().eq(DictData::getDictType, key));
                           }
                       }
                );
    }

    public String getDictLabel(String dictType, String dictValue) {
        DictData dictData = getDictData(dictType, dictValue);
        return ObjUtil.isNotNull(dictData) ? dictData.getDictLabel() : null;
    }
    public String getValue(String dictType, String label) {
        DictData dictData = getDictValue(dictType, label);
        return ObjUtil.isNotNull(dictData) ? dictData.getDictValue() : null;
    }

    public DictData getDictValue(String dictType, String label) {
        List<DictData> dataList = cache.getUnchecked(dictType);
        for (DictData dictData : dataList) {
            if (dictData.getDictLabel().equals(label)) {
                return dictData;
            }
        }
        return null;
    }
    public DictData getDictData(String dictType, String dictValue) {
        List<DictData> dataList = cache.getUnchecked(dictType);
        for (DictData dictData : dataList) {
            if (dictData.getDictValue().equals(dictValue)) {
                return dictData;
            }
        }
        return null;
    }

    public List<DictData> getDict(String dictType) {
        return cache.getUnchecked(dictType);
    }
}