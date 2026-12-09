package com.example.damai0213zjq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 盲盒商品表。
 */
@Data
@TableName("box_info")
public class BoxInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String boxName;

    private String series;

    private BigDecimal price;

    private String coverImg;

    private Integer stock;

    private String description;

    /**
     * 1 上架，0 下架
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
