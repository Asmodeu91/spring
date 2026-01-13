package com.hotel.hotel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Web configuration for HTTP clients and REST operations.
 *
 * Provides RestTemplate bean for making HTTP calls.
 */
@Configuration
public class WebConfig {

    /**
     * Creates a RestTemplate bean.
     *
     * Returns:
     *     RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}