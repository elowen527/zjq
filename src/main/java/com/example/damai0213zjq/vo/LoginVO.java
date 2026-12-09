package com.example.damai0213zjq.vo;

import com.example.damai0213zjq.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录返回结果。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录返回结果")
public class LoginVO {

    @Schema(description = "JWT 令牌")
    private String token;

    @Schema(description = "用户信息")
    private User user;
}
