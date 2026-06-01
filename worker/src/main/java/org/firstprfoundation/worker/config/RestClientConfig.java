package org.firstprfoundation.worker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    RestClient revalidateRestClient(FprWorkerProperties properties) {
        return RestClient.builder().baseUrl(properties.revalidate().url()).build();
    }
}
