package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.damai0213zjq.common.RedisCache;
import com.example.damai0213zjq.common.UserContext;
import com.example.damai0213zjq.dto.LoginDTO;
import com.example.damai0213zjq.dto.RegisterDTO;
import com.example.damai0213zjq.entity.User;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.interceptor.JwtInterceptor;
import com.example.damai0213zjq.mapper.UserMapper;
import com.example.damai0213zjq.service.AuthService;
import com.example.damai0213zjq.util.JwtUtil;
import com.example.damai0213zjq.util.Md5Util;
import com.example.damai0213zjq.vo.LoginVO;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisCache redisCache;

    @Override
    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在，请更换后重试");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(Md5Util.md5(dto.getPassword()));
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank()
                ? dto.getUsername() : dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        log.info("用户 {} 注册成功", dto.getUsername());
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !user.getPassword().equals(Md5Util.md5(dto.getPassword()))) {
            log.warn("用户 {} 登录失败：用户名或密码错误", dto.getUsername());
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        log.info("用户 {} 登录成功，角色：{}", user.getUsername(), user.getRole());
        return new LoginVO(token, user);
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        try {
            Claims claims = jwtUtil.parse(token);
            long remain = (claims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
            if (remain > 0) {
                redisCache.setString(JwtInterceptor.TOKEN_BLACKLIST_PREFIX + token, "1", remain);
            }
            log.info("用户 {} 退出登录", claims.getSubject());
        } catch (Exception e) {
            log.warn("退出登录时令牌解析失败", e);
        }
    }

    @Override
    public User currentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在，请重新登录");
        }
        user.setPassword(null);
        return user;
    }
}
