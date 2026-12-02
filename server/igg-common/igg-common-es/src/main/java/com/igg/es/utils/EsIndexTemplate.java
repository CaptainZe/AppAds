package com.igg.es.utils;

import com.igg.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;
import org.dromara.easyes.annotation.IndexName;
import org.dromara.easyes.core.kernel.BaseEsMapper;
import org.springframework.core.annotation.AnnotationUtils;

@Slf4j
public class EsIndexTemplate {

    /**
     * 创建 ES 索引（如果不存在）
     *
     * @param mapperClass ES Mapper 类型
     * @param entityClass ES 实体类型（带 @IndexName）
     * @param <M> Mapper 泛型
     */
    public static <M extends BaseEsMapper> void createIndexIfNotExists(
            Class<M> mapperClass,
            Class<?> entityClass) {

        M mapper = SpringUtils.getBean(mapperClass);

        IndexName indexName = AnnotationUtils.findAnnotation(entityClass, IndexName.class);
        if (indexName == null) {
            throw new IllegalArgumentException(
                    "ES 实体类未标注 @IndexName：" + entityClass.getName());
        }

        String index = indexName.value();

        if (!mapper.existsIndex(index)) {
            Boolean success = mapper.createIndex();
            log.info("创建索引 [{}] 成功：{}", index, success);
        }
    }
}
