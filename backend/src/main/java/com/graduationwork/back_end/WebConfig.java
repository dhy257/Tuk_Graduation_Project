package com.graduationwork.back_end;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 🔹 모든 API에 대해 CORS 허용
                .allowedOriginPatterns("*")  // 🔹 모든 Origin 허용 (allowedOrigins("*") 사용하면 안 됨)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 🔹 허용할 HTTP 메서드
                .allowedHeaders("*")  // 🔹 모든 헤더 허용
                .allowCredentials(true); // 🔹 쿠키, 인증 정보 포함 허용
    }
}
