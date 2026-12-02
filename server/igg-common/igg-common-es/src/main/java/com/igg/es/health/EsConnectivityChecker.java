package com.igg.es.health;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;

/**
 * ES connectivity probe for NLB / readiness checks.
 */
@Slf4j
public class EsConnectivityChecker {

    private final ObjectProvider<ElasticsearchClient> elasticsearchClientProvider;
    private final boolean esEnabled;

    public EsConnectivityChecker(ObjectProvider<ElasticsearchClient> elasticsearchClientProvider, boolean esEnabled) {
        this.elasticsearchClientProvider = elasticsearchClientProvider;
        this.esEnabled = esEnabled;
    }

    /**
     * Returns true when ES is disabled, client is available, and ping succeeds.
     */
    public boolean isHealthy() {
        if (!esEnabled) {
            return true;
        }
        ElasticsearchClient client = elasticsearchClientProvider.getIfAvailable();
        if (client == null) {
            log.warn("[es-health] easy-es enabled but ElasticsearchClient bean is missing");
            return false;
        }
        try {
            Boolean pingOk = client.ping().value();
            if (!Boolean.TRUE.equals(pingOk)) {
                log.warn("[es-health] ES ping returned false");
                return false;
            }
            return true;
        } catch (Exception e) {
            log.warn("[es-health] ES ping failed: {}", resolveMessage(e));
            return false;
        }
    }

    private static String resolveMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null ? current.getClass().getSimpleName() : message;
    }
}
