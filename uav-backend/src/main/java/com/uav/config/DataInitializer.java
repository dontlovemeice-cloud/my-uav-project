package com.uav.config;

import com.uav.entity.User;
import com.uav.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
//这段代码在应用启动时自动初始化默认管理员账号。它检查数据库中是否存在用户名为"admin"的管理员，若不存在则创建（密码为admin123），
//若存在但密码不匹配则重置密码。确保系统始终有一个可用的默认管理员账户用于登录管理。
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User admin = userMapper.findByUsername("admin");
        if (admin == null) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setNickname("系统管理员");
            user.setStatus(1);
            userMapper.insert(user);
            log.info("已创建默认管理员账号: admin / admin123");
        } else if (!passwordEncoder.matches("admin123", admin.getPassword())) {
            userMapper.updatePassword(admin.getId(), passwordEncoder.encode("admin123"));
            log.info("已重置管理员密码为: admin123");
        }
    }
}
