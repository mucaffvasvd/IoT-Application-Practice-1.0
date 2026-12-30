package com.aquames.module.system.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 字典数据新增/修改参数。
 */
@Data
public class DictDataSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dictCode;

    @NotBlank(message = "字典类型编码不能为空")
    private String dictType;

    @NotBlank(message = "字典标签不能为空")
    @Size(max = 100, message = "字典标签不能超过 100 个字符")
    private String dictLabel;

    @NotBlank(message = "字典键值不能为空")
    @Size(max = 100, message = "字典键值不能超过 100 个字符")
    private String dictValue;

    @Min(value = 0, message = "显示排序不能小于 0")
    private Integer dictSort;

    @Size(max = 100, message = "样式类名不能超过 100 个字符")
    private String cssClass;

    @Pattern(regexp = "^[01]$", message = "是否默认只能为 0 或 1")
    private String isDefault;

    @Min(value = 0, message = "状态非法")
    @Max(value = 1, message = "状态非法")
    private Integer status;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
