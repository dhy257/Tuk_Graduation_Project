package com.graduationwork.back_end.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // 🔹 CSRF 보호 비활성화
                .cors(cors -> cors.disable()) // 🔹 CORS 비활성화 (WebConfig에서 처리)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/user/register",
                                "/api/user/login",
                                "/api/user/logout",
                                "/predict",
                                "/receipt/**",
                                "/item/**",
                                "/api/cart/**",
                                "/api/recommend/**",
                                "/notification/**",  // ✅ 알림 API 허용
                                "/api/cart/**"  // ✅ 모든 `/cart/**` API를 허용
                        ).permitAll()
                        .anyRequest().authenticated() // 나머지는 인증 필요
                )
                .formLogin(AbstractHttpConfigurer::disable) // 🔹 로그인 폼 비활성화
                .httpBasic(AbstractHttpConfigurer::disable); // 🔹 기본 HTTP 인증 비활성화

        return http.build();
    }
}
