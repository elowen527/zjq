package com.example.damai0213zjq.controller.admin;

import com.example.damai0213zjq.aspect.OpLog;
import com.example.damai0213zjq.common.PageResult;
import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.dto.BoxDTO;
import com.example.damai0213zjq.entity.BoxInfo;
import com.example.damai0213zjq.service.BoxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * 管理端盲盒接口。
 */
@Tag(name = "07 管理端-盲盒")
@RestController
@RequestMapping("/api/admin/boxes")
@RequiredArgsConstructor
public class AdminBoxController {

    private final BoxService boxService;

    @Operation(summary = "分页查询盲盒（支持关键字、系列、状态）")
    @GetMapping
    public Result<PageResult<BoxInfo>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String series,
            @Parameter(description = "状态：1 上架，0 下架") @RequestParam(required = false) Integer status) {
        return Result.success(boxService.adminPage(page, size, keyword, series, status));
    }

    @Operation(summary = "新增盲盒")
    @OpLog("新增盲盒")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody BoxDTO dto) {
        boxService.save(dto);
        return Result.success();
    }

    @Operation(summary = "修改盲盒")
    @OpLog("修改盲盒")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BoxDTO dto) {
        boxService.update(id, dto);
        return Result.success();
    }

    @Operation(summary = "删除盲盒（逻辑删除）")
    @OpLog("删除盲盒")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boxService.delete(id);
        return Result.success();
    }

    @Operation(summary = "上架/下架盲盒")
    @OpLog("修改盲盒状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Parameter(description = "1 上架，0 下架") @RequestParam Integer status) {
        boxService.updateStatus(id, status);
        return Result.success();
    }
}
