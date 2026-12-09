package com.example.damai0213zjq.interceptor;

import com.example.damai0213zjq.common.LoginUser;
import com.example.damai0213zjq.common.RedisCache;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.common.UserContext;
import com.example.damai0213zjq.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * JWT 登录拦截器：校验令牌、Redis 黑名单以及管理端角色。
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    public static final String TOKEN_BLACKLIST_PREFIX = "blindbox:token:blacklist:";

    private final JwtUtil jwtUtil;
    private final RedisCache redisCache;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeError(response, HttpStatus.UNAUTHORIZED, "请先登录");
            return false;
        }
        String token = header.substring(7).trim();
        if (token.isEmpty() || redisCache.hasKey(TOKEN_BLACKLIST_PREFIX + token)) {
            writeError(response, HttpStatus.UNAUTHORIZED, "登录状态已失效，请重新登录");
            return false;
        }
        try {
            Claims claims = jwtUtil.parse(token);
            String userId = claims.get("userId", String.class);
            String role = claims.get("role", String.class);
            UserContext.set(new LoginUser(Long.valueOf(userId), claims.getSubject(), role));
        } catch (Exception e) {
            writeError(response, HttpStatus.UNAUTHORIZED, "登录状态已失效，请重新登录");
            return false;
        }

        if (request.getRequestURI().startsWith("/api/admin/")) {
            LoginUser loginUser = UserContext.get();
            if (loginUser == null || !"ADMIN".equals(loginUser.getRole())) {
                writeError(response, HttpStatus.FORBIDDEN, "无权限访问管理端接口");
                return false;
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, HttpStatus status, String message) throws Exception {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.error(status.value(), message));
    }
}
