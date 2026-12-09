package com.example.damai0213zjq.controller;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.dto.ShipDTO;
import com.example.damai0213zjq.entity.UserOrder;
import com.example.damai0213zjq.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户订单接口。
 */
@Tag(name = "05 前台-订单")
@RestController
@RequestMapping("/api/my")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "申请发货（由盒柜记录生成订单）")
    @PostMapping("/records/ship")
    public Result<UserOrder> ship(@Valid @RequestBody ShipDTO dto) {
        return Result.success(orderService.shipRecords(dto));
    }

    @Operation(summary = "分页查询我的订单")
    @GetMapping("/orders")
    public Result<PageResult<UserOrder>> myOrders(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size) {
        return Result.success(orderService.myOrders(page, size));
    }

    @Operation(summary = "确认收货")
    @PutMapping("/orders/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return Result.success();
    }
}
