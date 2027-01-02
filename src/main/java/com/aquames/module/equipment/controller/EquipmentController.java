package com.aquames.module.equipment.controller;

import com.aquames.common.Constants;
import com.aquames.common.OptionSanitizer;
import com.aquames.common.PageResult;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.equipment.dto.EquipmentQueryDTO;
import com.aquames.module.equipment.dto.EquipmentSaveDTO;
import com.aquames.module.equipment.entity.EqmEquipment;
import com.aquames.module.equipment.service.EquipmentService;
import com.aquames.module.equipment.vo.EquipmentVO;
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
 * 设备台账控制器：页面 /equipment/equipment，接口 /api/equipment/equipment/*。
 */
@Controller
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping("/equipment/equipment")
    @RequiresPerm("eqm:equipment:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "设备台账");
        return "equipment/equipment/list";
    }

    @GetMapping("/api/equipment/equipment/page")
    @RequiresPerm("eqm:equipment:list")
    @ResponseBody
    public Result<PageResult<EquipmentVO>> pageData(EquipmentQueryDTO query) {
        return Result.success(equipmentService.page(query));
    }

    @GetMapping("/api/equipment/equipment/options")
    @RequiresAnyPerm({"eqm:equipment:list", "eqm:equipment:add", "eqm:equipment:edit",
            "eqm:plan:list", "eqm:plan:add", "eqm:plan:edit",
            "eqm:fault:list", "eqm:fault:add",
            "prc:processStation:list", "prc:processStation:add", "prc:processStation:edit",
            "col:record:list", "col:record:add", "col:record:replay"})
    @ResponseBody
    public Result<List<EqmEquipment>> options(@RequestParam(value = "status", required = false) Integer status) {
        List<EqmEquipment> list = equipmentService.options(status);
        for (EqmEquipment equipment : list) {
            OptionSanitizer.equipment(equipment);
        }
        return Result.success(list);
    }

    @GetMapping("/api/equipment/equipment/{equipmentId}")
    @RequiresPerm("eqm:equipment:list")
    @ResponseBody
    public Result<EquipmentVO> detail(@PathVariable("equipmentId") Long equipmentId) {
        return Result.success(equipmentService.getById(equipmentId));
    }

    @PostMapping("/api/equipment/equipment/add")
    @RequiresPerm("eqm:equipment:add")
    @OperLog(title = "设备台账", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody EquipmentSaveDTO dto) {
        equipmentService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/equipment/edit")
    @RequiresPerm("eqm:equipment:edit")
    @OperLog(title = "设备台账", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody EquipmentSaveDTO dto) {
        equipmentService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/equipment/equipment/delete")
    @RequiresPerm("eqm:equipment:delete")
    @OperLog(title = "设备台账", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("equipmentId") Long equipmentId) {
        equipmentService.delete(equipmentId);
        return Result.success();
    }
}