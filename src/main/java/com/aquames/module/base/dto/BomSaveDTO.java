package com.aquames.module.base.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * BOM 新增/修改参数（含明细行，整体保存）。
 */
@Data
public class BomSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long bomId;

    @NotBlank(message = "BOM 编码不能为空")
    @Size(max = 32, message = "BOM 编码不能超过 32 个字符")
    private String bomCode;

    @NotBlank(message = "BOM 名称不能为空")
    @Size(max = 100, message = "BOM 名称不能超过 100 个字符")
    private String bomName;

    @NotNull(message = "BOM 产品不能为空")
    private Long productId;

    @NotBlank(message = "版本号不能为空")
    @Size(max = 10, message = "版本号不能超过 10 个字符")
    private String version;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveDate;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;

    @NotEmpty(message = "BOM 明细至少需要一行")
    @Valid
    private List<BomItemSaveDTO> items;
}