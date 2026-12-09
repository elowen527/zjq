package com.example.damai0213zjq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页轮播图表。
 */
@Data
@TableName("sys_banner")
public class Banner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String imageUrl;

    private Integer sort;

    /**
     * 1 启用，0 停用
     */
    private Integer status;

    private LocalDateTime createTime;
}
