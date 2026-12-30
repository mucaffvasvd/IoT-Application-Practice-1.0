package com.aquames.module.system.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 菜单新增/修改参数。
 */
@Data
public class MenuSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long menuId;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称不能超过 50 个字符")
    private String menuName;

    private Long parentId = 0L;

    @Min(value = 0, message = "显示顺序不能小于 0")
    private Integer orderNum = 0;

    @Size(max = 200, message = "路由地址不能超过 200 个字符")
    private String path;

    @Size(max = 255, message = "组件路径不能超过 255 个字符")
    private String component;

    @NotBlank(message = "菜单类型不能为空")
    @Pattern(regexp = "^[MCF]$", message = "菜单类型只能为 M、C 或 F")
    private String menuType;

    @Size(max = 100, message = "权限标识不能超过 100 个字符")
    private String perms;

    @Size(max = 100, message = "图标不能超过 100 个字符")
    private String icon;

    /** 0 显示 / 1 隐藏 */
    private String visible = "0";

    /** 0 正常 / 1 停用 */
    private String status = "0";
}
