package com.company.training.common.config;

import com.company.training.common.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http

            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable()) // 禁用CSRF，因为我们主要用于API
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 使用无状态会话
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/").permitAll() // 允许访问根路径
                .requestMatchers("/api/**").permitAll() // 实际鉴权由 JwtAuthenticationFilter 完成
                .requestMatchers("/uploads/**").permitAll() // 允许访问上传文件目录
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll() // 允许访问Swagger UI
                .anyRequest().permitAll()
            )
            // 全局 token 校验（只验 token，不验密码）
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        return new CorsConfigurationSource() {
            @Override
            public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                CorsConfiguration configuration = new CorsConfiguration();
                
                // 从请求头中获取"Origin"
                String origin = request.getHeader("Origin");
                
                // 动态判断 Origin 是否为允许的域
                if (origin != null && (origin.equals("https://nekowalker.cn") || origin.endsWith(".nekowalker.cn"))) {
                    configuration.addAllowedOrigin(origin);
                }
                
                // 设置其他CORS属性
                configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(Arrays.asList("*"));
                configuration.setAllowCredentials(true);
                configuration.setMaxAge(3600L); // 预检请求的缓存时间，单位秒
                
                return configuration;
            }
        };
    }
}