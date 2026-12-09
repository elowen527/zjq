package com.example.damai0213zjq.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 轮播图新增/修改参数。
 */
@Data
@Schema(description = "轮播图参数")
public class BannerDTO {

    @Schema(description = "标题", example = "新品首发")
    @NotBlank(message = "轮播图标题不能为空")
    @Size(max = 100, message = "标题不能超过 100 字")
    private String title;

    @Schema(description = "图片地址", example = "/images/banner1.svg")
    @NotBlank(message = "轮播图图片不能为空")
    private String imageUrl;

    @Schema(description = "排序值，越小越靠前", example = "1")
    private Integer sort;

    @Schema(description = "状态：1 启用，0 停用", example = "1")
    private Integer status;
}
