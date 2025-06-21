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
                .csrf(AbstractHttpConfigurer::disable) // CSRF 보호 비활성화
                .cors(cors -> cors.disable()) // CORS 비활성화 (WebConfig에서 처리)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/user/register",
                                "/api/user/login",
                                "/api/user/logout",
                                "/predict",
                                "/receipt/**",    // HEAD와 develop 둘 다에서 허용한 경로
                                "/item/**",
                                "/api/cart/**",   // HEAD에서 추가
                                "/api/recommend/**",
                                "/notification/**",   // HEAD에서 추가
                                "/recommend/**",// develop에서 추가
                                "/analysis/**",
                                "/api/notifications/settings/**",
                                "/api/trend/**"
                        ).permitAll()
                        .anyRequest().authenticated() // 그 외 나머지는 인증 필요
                )
                // develop에서 추가된 세션/로그아웃 설정
                .sessionManagement(session -> session
                        .maximumSessions(1)            // 동시에 1 세션만 허용
                        .maxSessionsPreventsLogin(false) // 새로운 로그인 허용
                )
                .logout(logout -> logout
                        .invalidateHttpSession(true)   // 세션 무효화
                        .deleteCookies("JSESSIONID")   // 로그아웃 시 쿠키 삭제
                )
                .formLogin(AbstractHttpConfigurer::disable)   // 로그인 폼 비활성화
                .httpBasic(AbstractHttpConfigurer::disable);  // 기본 HTTP 인증 비활성화

        return http.build();
    }
}
