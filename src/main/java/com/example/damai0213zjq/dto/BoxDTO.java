package com.example.damai0213zjq.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 盲盒新增/修改参数。
 */
@Data
@Schema(description = "盲盒参数")
public class BoxDTO {

    @Schema(description = "盲盒名称", example = "赛博机甲系列盲盒")
    @NotBlank(message = "盲盒名称不能为空")
    @Size(max = 100, message = "盲盒名称不能超过 100 字")
    private String boxName;

    @Schema(description = "系列", example = "赛博朋克")
    @Size(max = 50, message = "系列名称不能超过 50 字")
    private String series;

    @Schema(description = "价格", example = "59.90")
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于 0")
    private BigDecimal price;

    @Schema(description = "封面图片地址", example = "/images/box1.svg")
    @NotBlank(message = "盲盒封面不能为空")
    private String coverImg;

    @Schema(description = "库存", example = "100")
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于 0")
    private Integer stock;

    @Schema(description = "商品描述", example = "随机掉落隐藏款")
    @Size(max = 500, message = "描述不能超过 500 字")
    private String description;

    @Schema(description = "状态：1 上架，0 下架", example = "1")
    private Integer status;
}
