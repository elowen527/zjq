package com.example.damai0213zjq.service;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.entity.User;

/**
 * 用户管理服务。
 */
public interface UserService {

    PageResult<User> adminPage(int pageNum, int pageSize, String keyword);

    void updateStatus(Long id, Integer status);
}
