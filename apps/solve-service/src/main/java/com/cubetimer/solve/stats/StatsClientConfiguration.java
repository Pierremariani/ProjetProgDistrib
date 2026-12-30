package com.cubetimer.solve.stats;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Configure l'URL et les timeouts du stats-service à partir des variables
 * d'environnement STATS_SERVICE_URL, STATS_SERVICE_CONNECT_TIMEOUT et STATS_SERVICE_READ_TIMEOUT.
 */
@Configuration
public class StatsClientConfiguration {

    @Bean
    public StatsClient statsClient(RestClient.Builder builder,
                                   @Value("${stats-service.url}") String url,
                                   @Value("${stats-service.connect-timeout}") Duration connectTimeout,
                                   @Value("${stats-service.read-timeout}") Duration readTimeout) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        return new StatsClient(builder.baseUrl(url).requestFactory(requestFactory).build());
    }
}
