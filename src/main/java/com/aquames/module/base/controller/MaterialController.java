package com.aquames.module.base.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.common.OptionSanitizer;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.base.dto.MaterialQueryDTO;
import com.aquames.module.base.dto.MaterialSaveDTO;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.service.MaterialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 物料产品控制器：页面 /base/material，接口 /api/base/material/*。
 */
@Controller
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping("/base/material")
    @RequiresPerm("base:material:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "物料产品");
        return "base/material/list";
    }

    @GetMapping("/api/base/material/page")
    @RequiresPerm("base:material:list")
    @ResponseBody
    public Result<PageResult<BasMaterial>> pageData(MaterialQueryDTO query) {
        return Result.success(materialService.page(query));
    }

    @GetMapping("/api/base/material/options")
    @RequiresAnyPerm({"base:material:list", "base:bom:list", "base:bom:add", "base:bom:edit",
            "inv:batch:query", "inv:batch:add", "inv:batch:edit",
            "prc:route:list", "prc:route:add", "prc:route:edit",
            "prod:order:list", "prod:order:add", "prod:order:edit"})
    @ResponseBody
    public Result<List<BasMaterial>> options(@RequestParam(value = "materialType", required = false) Integer materialType,
                                             @RequestParam(value = "status", required = false) Integer status) {
        List<BasMaterial> list = materialService.options(materialType, status);
        for (BasMaterial material : list) {
            OptionSanitizer.material(material);
        }
        return Result.success(list);
    }

    @GetMapping("/api/base/material/{materialId}")
    @RequiresPerm("base:material:list")
    @ResponseBody
    public Result<BasMaterial> detail(@PathVariable("materialId") Long materialId) {
        return Result.success(materialService.getById(materialId));
    }

    @PostMapping("/api/base/material/add")
    @RequiresPerm("base:material:add")
    @OperLog(title = "物料产品", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody MaterialSaveDTO dto) {
        materialService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/base/material/edit")
    @RequiresPerm("base:material:edit")
    @OperLog(title = "物料产品", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody MaterialSaveDTO dto) {
        materialService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/base/material/delete")
    @RequiresPerm("base:material:delete")
    @OperLog(title = "物料产品", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("materialId") Long materialId) {
        materialService.delete(materialId);
        return Result.success();
    }
}