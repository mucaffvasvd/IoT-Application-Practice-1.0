package com.aquames.module.equipment.controller;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.OptionSanitizer;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.base.dto.MaterialQueryDTO;
import com.aquames.module.base.dto.MaterialSaveDTO;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.service.MaterialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 备件基础资料管理：复用 bas_material 表并以 material_type=5（备件）作为独立备件目录，
 * 提供独立菜单、分页、增删改、启用停用与维修完工备件选项，不改动既有 36 张表结构。
 */
@Controller
public class SparePartController {

    /** 备件物料类型值，对应字典 material_type = 5（备件） */
    public static final int MATERIAL_TYPE_SPARE = 5;

    private final MaterialService materialService;

    public SparePartController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping("/equipment/spare-part")
    @RequiresPerm("eqm:spare:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "备件目录");
        return "equipment/sparePart/list";
    }

    @GetMapping("/api/equipment/spare-part/page")
    @RequiresPerm("eqm:spare:list")
    @ResponseBody
    public Result<PageResult<BasMaterial>> pageData(MaterialQueryDTO query) {
        query.setMaterialType(MATERIAL_TYPE_SPARE);
        return Result.success(materialService.page(query));
    }

    @GetMapping("/api/equipment/spare-part/options")
    @RequiresAnyPerm({"eqm:spare:list", "eqm:repair:list", "eqm:repair:finish", "eqm:repair:dispatch"})
    @ResponseBody
    public Result<List<BasMaterial>> options() {
        List<BasMaterial> list = materialService.options(MATERIAL_TYPE_SPARE, Constants.MATERIAL_ENABLED);
        for (BasMaterial material : list) {
            OptionSanitizer.material(material);
        }
        return Result.success(list);
    }

    @PostMapping("/api/equipment/spare-part/add")
    @RequiresPerm("eqm:spare:add")
    @OperLog(title = "备件目录", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody MaterialSaveDTO dto) {
        dto.setMaterialType(MATERIAL_TYPE_SPARE);
        materialService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/spare-part/edit")
    @RequiresPerm("eqm:spare:edit")
    @OperLog(title = "备件目录", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody MaterialSaveDTO dto) {
        requireSpare(dto.getMaterialId());
        dto.setMaterialType(MATERIAL_TYPE_SPARE);
        materialService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/spare-part/delete")
    @RequiresPerm("eqm:spare:delete")
    @OperLog(title = "备件目录", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestBody java.util.Map<String, Long> body) {
        Long materialId = body == null ? null : body.get("materialId");
        if (materialId == null) {
            throw new BusinessException("备件ID不能为空");
        }
        requireSpare(materialId);
        materialService.delete(materialId);
        return Result.success();
    }

    private BasMaterial requireSpare(Long materialId) {
        if (materialId == null) {
            throw new BusinessException("备件ID不能为空");
        }
        BasMaterial material;
        try {
            material = materialService.getById(materialId);
        } catch (BusinessException e) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "备件不存在");
        }
        if (material.getMaterialType() == null || material.getMaterialType() != MATERIAL_TYPE_SPARE) {
            throw new BusinessException(Result.CODE_NOT_FOUND, "备件不存在");
        }
        return material;
    }
}
