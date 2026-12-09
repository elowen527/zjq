package com.example.damai0213zjq.controller;

import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.entity.Banner;
import com.example.damai0213zjq.service.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台轮播图接口。
 */
@Tag(name = "02 前台-轮播图")
@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    @Operation(summary = "查询启用的轮播图列表")
    @GetMapping
    public Result<List<Banner>> list() {
        return Result.success(bannerService.listActive());
    }
}
