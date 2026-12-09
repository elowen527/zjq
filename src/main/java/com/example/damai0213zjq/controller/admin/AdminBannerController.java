package com.example.damai0213zjq.controller;

import com.example.damai0213zjq.aspect.OpLog;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.dto.BannerDTO;
import com.example.damai0213zjq.entity.Banner;
import com.example.damai0213zjq.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端轮播图接口。
 */
@Tag(name = "06 管理端-轮播图")
@RestController
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerService bannerService;

    @Operation(summary = "分页查询轮播图")
    @GetMapping
    public Result<PageResult<Banner>> page(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return Result.success(bannerService.adminPage(page, size));
    }

    @Operation(summary = "新增轮播图")
    @OpLog("新增轮播图")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody BannerDTO dto) {
        bannerService.save(dto);
        return Result.success();
    }

    @Operation(summary = "修改轮播图")
    @OpLog("修改轮播图")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BannerDTO dto) {
        bannerService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除轮播图")
    @OpLog("删除轮播图")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.success();
    }
}
