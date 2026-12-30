package com.aquames.module.process.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 工艺路线新增/修改参数。
 */
@Data
public class RouteSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long routeId;

    @NotBlank(message = "路线编码不能为空")
    @Size(max = 32, message = "路线编码不能超过 32 个字符")
    private String routeCode;

    @NotBlank(message = "路线名称不能为空")
    @Size(max = 100, message = "路线名称不能超过 100 个字符")
    private String routeName;

    @NotNull(message = "产品不能为空")
    private Long productId;

    @NotBlank(message = "版本号不能为空")
    @Size(max = 10, message = "版本号不能超过 10 个字符")
    private String version;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}