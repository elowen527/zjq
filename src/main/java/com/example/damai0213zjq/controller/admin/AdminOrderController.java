package com.example.damai0213zjq.controller.admin;

import com.example.damai0213zjq.aspect.OpLog;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.entity.UserOrder;
import com.example.damai0213zjq.service.OrderService;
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
 * 管理端订单接口。
 */
@Tag(name = "08 管理端-订单")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "分页查询订单")
    @GetMapping
    public Result<PageResult<UserOrder>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "状态：0 待发货，1 已发货，2 已完成") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo) {
        return Result.success(orderService.adminPage(page, size, status, orderNo));
    }

    @Operation(summary = "订单发货")
    @OpLog("订单发货")
    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        orderService.adminShip(id);
        return Result.success();
    }
}
