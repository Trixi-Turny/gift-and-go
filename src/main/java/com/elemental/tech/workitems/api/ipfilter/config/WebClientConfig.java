package com.elemental.tech.workitems.api.ipfilter.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient webClient(@Value("${service.ip-validation.validation-url}") String url) {
        return WebClient.builder().baseUrl(url).build();
    }

}