package com.example.damai0213zjq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.entity.User;
import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.mapper.UserMapper;
import com.example.damai0213zjq.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户管理服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public PageResult<User> adminPage(int pageNum, int pageSize, String keyword) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        Page<User> page = userMapper.selectPage(
                new Page<>(pageNum < 1 ? 1 : pageNum, pageSize < 1 ? 10 : Math.min(pageSize, 100)),
                new LambdaQueryWrapper<User>()
                        .and(hasKeyword, wrapper -> wrapper
                                .like(User::getUsername, keyword)
                                .or()
                                .like(User::getNickname, keyword))
                        .orderByDesc(User::getCreateTime));
        List<User> records = page.getRecords();
        records.forEach(user -> user.setPassword(null));
        return new PageResult<>(page.getTotal(), records);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("ADMIN".equals(user.getRole())) {
            throw new BusinessException("不能修改管理员账号状态");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("用户 {} 状态更新为：{}", id, status);
    }
}
