package com.uav.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
/*
这段代码配置了密码加密器Bean。它创建了一个BCryptPasswordEncoder实例，用于对用户密码进行加密存储和验证。BCrypt是安全的哈希算法，
将明文密码加密成不可逆的密文，防止密码泄露，常被Spring Security框架使用。
*/
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
