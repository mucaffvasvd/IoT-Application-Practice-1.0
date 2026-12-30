package com.aquames.module.production.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 模拟订单新增/修改参数。
 */
@Data
public class OrderSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    @NotBlank(message = "订单号不能为空")
    @Size(max = 32, message = "订单号不能超过 32 个字符")
    private String orderNo;

    @NotNull(message = "产品不能为空")
    private Long productId;

    @NotNull(message = "订单数量不能为空")
    @DecimalMin(value = "0.0001", message = "订单数量必须大于 0")
    private BigDecimal qty;

    @NotNull(message = "交货日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deliveryDate;

    @Size(max = 100, message = "客户名称不能超过 100 个字符")
    private String customerName;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
