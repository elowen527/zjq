package com.example.damai0213zjq.controller.admin;

import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.entity.BoxRecord;
import com.example.damai0213zjq.service.DrawService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端抽盒记录接口。
 */
@Tag(name = "11 管理端-抽盒记录")
@RestController
@RequestMapping("/api/admin/records")
@RequiredArgsConstructor
public class AdminRecordController {

    private final DrawService drawService;

    @Operation(summary = "分页查询全部抽盒记录")
    @GetMapping
    public Result<PageResult<BoxRecord>> page(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.success(drawService.adminPage(page, size));
    }
}
