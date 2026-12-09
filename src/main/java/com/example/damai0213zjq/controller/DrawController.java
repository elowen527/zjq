package com.example.damai0213zjq.controller;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.entity.BoxRecord;
import com.example.damai0213zjq.service.DrawService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 抽盒与盒柜接口。
 */
@Tag(name = "04 前台-抽盒与盒柜")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DrawController {

    private final DrawService drawService;

    @Operation(summary = "抽取盲盒")
    @PostMapping("/draw/{boxId}")
    public Result<BoxRecord> draw(@PathVariable Long boxId) {
        return Result.success(drawService.draw(boxId));
    }

    @Operation(summary = "分页查询我的盒柜记录")
    @GetMapping("/my/records")
    public Result<PageResult<BoxRecord>> myRecords(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "状态：0 在盒柜，1 已申请发货，2 已发货") @RequestParam(required = false) Integer status) {
        return Result.success(drawService.myRecords(page, size, status));
    }
}
