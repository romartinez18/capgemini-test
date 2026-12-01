package com.capgemini.test.code.config;

import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;

/**
 * Utiliza el cliente HTTP de Java, el cual admite PATCH (HttpURLConnection no lo admite)
 */
@Configuration
public class RestClientConfiguration {
  @Bean
  RestClientCustomizer patchCapableRestClient() {
    return builder -> builder.requestFactory(new JdkClientHttpRequestFactory());
  }
}