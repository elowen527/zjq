package com.example.damai0213zjq.controller;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.entity.BoxInfo;
import com.example.damai0213zjq.service.BoxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 前台盲盒接口。
 */
@Tag(name = "03 前台-盲盒")
@RestController
@RequestMapping("/api/boxes")
@RequiredArgsConstructor
public class BoxController {

    private final BoxService boxService;

    @Operation(summary = "分页查询上架盲盒（Redis 缓存）")
    @GetMapping
    public Result<PageResult<BoxInfo>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "8") int size,
            @Parameter(description = "名称关键字") @RequestParam(required = false) String keyword,
            @Parameter(description = "系列") @RequestParam(required = false) String series) {
        return Result.success(boxService.publicPage(page, size, keyword, series));
    }

    @Operation(summary = "查询盲盒详情")
    @GetMapping("/{id}")
    public Result<BoxInfo> detail(@PathVariable Long id) {
        return Result.success(boxService.detail(id));
    }
}
