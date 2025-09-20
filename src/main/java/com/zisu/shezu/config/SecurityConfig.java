package com.zisu.shezu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Security 配置类，用于提供密码加密 Bean
 */
@Configuration
public class SecurityConfig {

    /**
     * 注入 BCryptPasswordEncoder，用于用户密码加密和校验
     *
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt 会自动生成盐值，每次加密结果不同
        return new BCryptPasswordEncoder();
    }
}