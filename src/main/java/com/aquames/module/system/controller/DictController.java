package com.aquames.module.system.controller;

import com.aquames.common.Constants;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.system.dto.DictDataQueryDTO;
import com.aquames.module.system.dto.DictDataSaveDTO;
import com.aquames.module.system.dto.DictTypeQueryDTO;
import com.aquames.module.system.dto.DictTypeSaveDTO;
import com.aquames.module.system.entity.SysDictData;
import com.aquames.module.system.entity.SysDictType;
import com.aquames.module.system.service.DictService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 数据字典控制器：页面 /system/dict，接口 /api/system/dict/*。
 */
@Controller
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @GetMapping("/system/dict")
    @RequiresPerm("system:dict:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "数据字典");
        return "system/dict/list";
    }

    /* ---------------- 字典类型 ---------------- */

    @GetMapping("/api/system/dict/type/page")
    @RequiresPerm("system:dict:list")
    @ResponseBody
    public Result<PageResult<SysDictType>> typePage(DictTypeQueryDTO query) {
        return Result.success(dictService.pageTypes(query));
    }

    @PostMapping("/api/system/dict/type/add")
    @RequiresPerm("system:dict:add")
    @OperLog(title = "数据字典-类型", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> addType(@Valid @RequestBody DictTypeSaveDTO dto) {
        dictService.addType(dto);
        return Result.success();
    }

    @PostMapping("/api/system/dict/type/edit")
    @RequiresPerm("system:dict:edit")
    @OperLog(title = "数据字典-类型", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> editType(@Valid @RequestBody DictTypeSaveDTO dto) {
        dictService.updateType(dto);
        return Result.success();
    }

    @PostMapping("/api/system/dict/type/delete")
    @RequiresPerm("system:dict:delete")
    @OperLog(title = "数据字典-类型", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> deleteType(@RequestParam("dictId") Long dictId) {
        dictService.deleteType(dictId);
        return Result.success();
    }

    /* ---------------- 字典数据 ---------------- */

    @GetMapping("/api/system/dict/data/page")
    @RequiresPerm("system:dict:list")
    @ResponseBody
    public Result<PageResult<SysDictData>> dataPage(DictDataQueryDTO query) {
        return Result.success(dictService.pageData(query));
    }

    @PostMapping("/api/system/dict/data/add")
    @RequiresPerm("system:dict:add")
    @OperLog(title = "数据字典-数据", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> addData(@Valid @RequestBody DictDataSaveDTO dto) {
        dictService.addData(dto);
        return Result.success();
    }

    @PostMapping("/api/system/dict/data/edit")
    @RequiresPerm("system:dict:edit")
    @OperLog(title = "数据字典-数据", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> editData(@Valid @RequestBody DictDataSaveDTO dto) {
        dictService.updateData(dto);
        return Result.success();
    }

    @PostMapping("/api/system/dict/data/delete")
    @RequiresPerm("system:dict:delete")
    @OperLog(title = "数据字典-数据", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> deleteData(@RequestParam("dictCode") Long dictCode) {
        dictService.deleteData(dictCode);
        return Result.success();
    }

    /** 按字典类型查询启用字典项（登录用户可用，供各业务模块下拉选项使用） */
    @GetMapping("/api/system/dict/data")
    @ResponseBody
    public Result<List<SysDictData>> dataByType(@RequestParam("dictType") String dictType) {
        return Result.success(dictService.listByType(dictType));
    }
}
