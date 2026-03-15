package com.grp.sptv.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    // 声明一个 RestTemplate Bean 供全局使用
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
