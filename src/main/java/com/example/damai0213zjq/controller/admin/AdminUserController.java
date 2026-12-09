package com.example.damai0213zjq.controller.admin;

import com.example.damai0213zjq.aspect.OpLog;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.entity.User;
import com.example.damai0213zjq.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端用户接口。
 */
@Tag(name = "09 管理端-用户")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @Operation(summary = "分页查询用户")
    @GetMapping
    public Result<PageResult<User>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "用户名/昵称关键字") @RequestParam(required = false) String keyword) {
        return Result.success(userService.adminPage(page, size, keyword));
    }

    @Operation(summary = "启用/禁用用户")
    @OpLog("修改用户状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Parameter(description = "1 正常，0 禁用") @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }
}
