package com.grp.sptv.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*"); // 允许所有域名跨域请求
        config.addAllowedHeader("*");       // 允许所有请求头
        config.addAllowedMethod("*");       // 允许所有 HTTP 方法
        config.setAllowCredentials(true);   // 允许携带 Cookie

        UrlBasedCorsConfigurationSource configSource = new UrlBasedCorsConfigurationSource();
        configSource.registerCorsConfiguration("/**", config); // 应用该跨域配置到所有路径

        return new CorsFilter(configSource);
    }
}
