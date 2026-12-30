package com.aquames.module.base.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 组织资源新增/修改参数。
 */
@Data
public class OrgSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orgId;

    /** 0 表示根节点 */
    private Long parentId;

    @NotBlank(message = "组织编码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,32}$", message = "组织编码须为 2-32 位字母、数字、下划线或短横线")
    private String orgCode;

    @NotBlank(message = "组织名称不能为空")
    @Size(max = 100, message = "组织名称不能超过 100 个字符")
    private String orgName;

    @NotNull(message = "组织类型不能为空")
    @Min(value = 1, message = "组织类型非法")
    @Max(value = 6, message = "组织类型非法")
    private Integer orgType;

    @Min(value = 0, message = "显示顺序不能为负数")
    private Integer orderNum;

    @Size(max = 50, message = "负责人不能超过 50 个字符")
    private String leader;

    @Size(max = 20, message = "联系电话不能超过 20 个字符")
    private String phone;

    @Min(value = 0, message = "状态非法")
    @Max(value = 1, message = "状态非法")
    private Integer status;
}