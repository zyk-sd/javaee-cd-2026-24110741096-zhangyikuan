package com.example.gamecompanion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密配置。
 * 只注册一个 BCrypt 编码器，不引入整套 Spring Security 过滤链，
 * 目的是把「密码明文存储」这一最高优先级短板补上，同时不改变现有登录流程。
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
