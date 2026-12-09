package com.example.damai0213zjq.service;

import com.example.damai0213zjq.dto.LoginDTO;
import com.example.damai0213zjq.dto.RegisterDTO;
import com.example.damai0213zjq.entity.User;
import com.example.damai0213zjq.vo.LoginVO;

/**
 * 认证服务。
 */
public interface AuthService {

    void register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    void logout(String token);

    User currentUser();
}
