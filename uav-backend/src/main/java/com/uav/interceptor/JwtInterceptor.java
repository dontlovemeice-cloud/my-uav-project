package com.uav.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uav.common.Result;
import com.uav.util.JwtUtil;
import com.uav.util.RedisKeyConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JwtUtil jwtUtil;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        long startTime = System.currentTimeMillis();
        // 记录请求开始时间
        request.setAttribute("requestStartTime", startTime);
// 记录请求信息
        String method = request.getMethod();
        // URI
        String uri = request.getRequestURI();
        // 参数
        String queryString = request.getQueryString();
        // 客户端IP
        String clientIp = getClientIp(request);
        // 当前时间
        String now = LocalDateTime.now().format(FORMATTER);

        log.info("========== 请求开始 ==========");
        log.info("时间: {}", now);
        log.info("方法: {} {}", method, uri + (queryString != null ? "?" + queryString : ""));
        log.info("客户端IP: {}", clientIp);
        log.info("User-Agent: {}", request.getHeader("User-Agent"));
    // 认证
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            log.warn("认证失败: 未提供Token");
            writeUnauthorized(response, "未登录或Token已过期");
            return false;
        }

        if (jwtUtil.isTokenExpired(token)) {
            log.warn("认证失败: Token已过期");
            writeUnauthorized(response, "Token已过期，请重新登录");
            return false;
        }
        // 检查Token是否在黑名单中
        String blacklistKey = RedisKeyConstants.TOKEN_BLACKLIST_PREFIX + token;
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(blacklistKey))) {
            log.warn("认证失败: Token在黑名单中");
            writeUnauthorized(response, "Token已失效，请重新登录");
            return false;
        }
        // 检查Token是否存在Redis中
        String tokenKey = RedisKeyConstants.TOKEN_PREFIX + token;
        if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(tokenKey))) {
            log.warn("认证失败: Redis中未找到有效Token");
            writeUnauthorized(response, "Token无效，请重新登录");
            return false;
        }

        try {
            String username = jwtUtil.getUsername(token);
            Long userId = jwtUtil.getUserId(token);
            request.setAttribute("currentUsername", username);
            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentToken", token);
            log.info("认证成功: 用户={}, userId={}", username, userId);
            return true;
        } catch (Exception e) {
            log.error("认证失败: Token解析异常 - {}", e.getMessage());
            writeUnauthorized(response, "Token无效");
            return false;
        }
    }
    // 请求结束
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Long startTime = (Long) request.getAttribute("requestStartTime");
        long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;
        log.info("响应状态: {}", response.getStatus());
        log.info("耗时: {} ms", duration);
        log.info("========== 请求结束 ==========\n");
    }
    // 解析Token
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }
    // 获取客户端IP
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    // 返回401
    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Result<Void> result = Result.fail(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
