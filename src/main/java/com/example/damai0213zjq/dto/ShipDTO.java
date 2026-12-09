package com.example.damai0213zjq.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

/**
 * 申请发货参数。
 */
@Data
@Schema(description = "申请发货参数")
public class ShipDTO {

    @Schema(description = "要发货的盒柜记录 ID 列表", example = "[1,2]")
    @NotEmpty(message = "请至少选择一条盒柜记录")
    private List<Long> recordIds;

    @Schema(description = "收货人", example = "张钧乔")
    @NotBlank(message = "收货人不能为空")
    private String receiverName;

    @Schema(description = "收货手机号", example = "13800000000")
    @NotBlank(message = "收货手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货手机号格式不正确")
    private String receiverPhone;

    @Schema(description = "收货地址", example = "辽宁省大连市软件园路 8 号")
    @NotBlank(message = "收货地址不能为空")
    private String receiverAddress;
}
