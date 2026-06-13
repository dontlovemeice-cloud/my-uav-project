package com.uav.service.impl;

import com.uav.common.BusinessException;
import com.uav.dto.LoginRequest;
import com.uav.dto.LoginResponse;
import com.uav.entity.User;
import com.uav.service.AuthService;
import com.uav.service.UserService;
import com.uav.util.JwtUtil;
import com.uav.util.RedisKeyConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userService.findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        // 生成Token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        // 保存Token
        String tokenKey = RedisKeyConstants.TOKEN_PREFIX + token;
        // 设置Token的过期时间
        stringRedisTemplate.opsForValue().set(tokenKey, user.getUsername(), jwtUtil.getExpiration(), TimeUnit.MILLISECONDS);
        // 返回Token
        return new LoginResponse(token, user.getUsername(), user.getNickname());
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException("Token不能为空");
        }
        String tokenKey = RedisKeyConstants.TOKEN_PREFIX + token;
        stringRedisTemplate.delete(tokenKey);

        String blacklistKey = RedisKeyConstants.TOKEN_BLACKLIST_PREFIX + token;
        long ttl = jwtUtil.getExpiration();
        stringRedisTemplate.opsForValue().set(blacklistKey, "1", ttl, TimeUnit.MILLISECONDS);
    }
}
