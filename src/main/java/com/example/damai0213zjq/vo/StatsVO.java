package com.example.damai0213zjq.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 管理端看板统计。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "看板统计")
public class StatsVO {

    private long userCount;

    private long boxCount;

    private long todayDrawCount;

    private long pendingOrderCount;
}
