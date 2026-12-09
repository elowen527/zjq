package com.example.damai0213zjq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台操作日志表。
 */
@Data
@TableName("sys_log")
public class SysLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String operation;

    private String method;

    private String requestUri;

    private String params;

    private String ip;

    private Long costTime;

    /**
     * 1 成功，0 失败
     */
    private Integer status;

    private LocalDateTime createTime;
}
