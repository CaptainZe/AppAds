package com.igg.es.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.igg.es.health.EsConnectivityChecker;
import org.dromara.easyes.spring.annotation.EsMapperScan;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@AutoConfiguration
@EsMapperScan("${easy-es.basePackages}")
public class EasyEsConfig {

    @Bean
    public EsConnectivityChecker esConnectivityChecker(ObjectProvider<ElasticsearchClient> elasticsearchClientProvider,
                                                       Environment environment) {
        boolean esEnabled = environment.getProperty("easy-es.enable", Boolean.class, Boolean.TRUE);
        return new EsConnectivityChecker(elasticsearchClientProvider, esEnabled);
    }
}
