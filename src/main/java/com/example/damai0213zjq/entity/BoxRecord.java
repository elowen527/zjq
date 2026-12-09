package com.example.damai0213zjq.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 抽盒记录（用户盒柜）。
 */
@Data
@TableName("box_record")
public class BoxRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long boxId;

    private String boxName;

    private String coverImg;

    private BigDecimal price;

    private Long orderId;

    /**
     * 0 在盒柜，1 已申请发货，2 已发货
     */
    private Integer status;

    private LocalDateTime drawTime;

    private LocalDateTime createTime;
}
