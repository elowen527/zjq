package com.example.damai0213zjq.controller.admin;

import com.example.damai0213zjq.aspect.OpLog;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.service.UploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 管理端文件上传接口。
 */
@Tag(name = "13 管理端-文件上传")
@RestController
@RequestMapping("/api/admin/upload")
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @Operation(summary = "上传图片，返回可访问的 URL")
    @OpLog("上传图片")
    @PostMapping
    public Result<String> upload(@RequestParam("file") MultipartFile file,
                                 @Parameter(description = "用途：box 或 banner")
                                 @RequestParam(defaultValue = "box") String type) {
        return Result.success(uploadService.upload(file, type));
    }
}
