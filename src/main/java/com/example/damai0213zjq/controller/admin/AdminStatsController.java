package com.example.damai0213zjq.controller.admin;

import com.example.damai0213zjq.common.Result;
import com.example.damai0213zjq.service.StatsService;
import com.example.damai0213zjq.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端看板接口。
 */
@Tag(name = "12 管理端-看板")
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final StatsService statsService;

    @Operation(summary = "查询看板统计数据")
    @GetMapping
    public Result<StatsVO> stats() {
        return Result.success(statsService.stats());
    }
}
