package com.aquames.module.base.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.base.dto.BomQueryDTO;
import com.aquames.module.base.dto.BomSaveDTO;
import com.aquames.module.base.service.BomService;
import com.aquames.module.base.vo.BomVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;

/**
 * BOM 管理控制器：页面 /base/bom，接口 /api/base/bom/*。
 */
@Controller
public class BomController {

    private final BomService bomService;

    public BomController(BomService bomService) {
        this.bomService = bomService;
    }

    @GetMapping("/base/bom")
    @RequiresPerm("base:bom:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "BOM 管理");
        return "base/bom/list";
    }

    @GetMapping("/api/base/bom/page")
    @RequiresPerm("base:bom:list")
    @ResponseBody
    public Result<PageResult<BomVO>> pageData(BomQueryDTO query) {
        return Result.success(bomService.page(query));
    }

    @GetMapping("/api/base/bom/options")
    @RequiresAnyPerm({"base:bom:list", "prod:wo:list", "prod:wo:add", "prod:wo:edit"})
    @ResponseBody
    public Result<java.util.List<BomVO>> options(@RequestParam(value = "productId", required = false) Long productId,
                                                 @RequestParam(value = "status", required = false) Integer status) {
        return Result.success(bomService.options(productId, status));
    }

    @GetMapping("/api/base/bom/{bomId}")
    @RequiresPerm("base:bom:list")
    @ResponseBody
    public Result<BomVO> detail(@PathVariable("bomId") Long bomId) {
        return Result.success(bomService.detail(bomId));
    }

    @PostMapping("/api/base/bom/add")
    @RequiresPerm("base:bom:add")
    @OperLog(title = "BOM 管理", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody BomSaveDTO dto) {
        bomService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/base/bom/edit")
    @RequiresPerm("base:bom:edit")
    @OperLog(title = "BOM 管理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody BomSaveDTO dto) {
        bomService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/base/bom/delete")
    @RequiresPerm("base:bom:delete")
    @OperLog(title = "BOM 管理", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("bomId") Long bomId) {
        bomService.delete(bomId);
        return Result.success();
    }

    @PostMapping("/api/base/bom/changeStatus")
    @RequiresPerm("base:bom:enable")
    @OperLog(title = "BOM 管理-状态变更", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> changeStatus(@RequestParam("bomId") Long bomId, @RequestParam("status") Integer status) {
        bomService.changeStatus(bomId, status);
        return Result.success();
    }
}