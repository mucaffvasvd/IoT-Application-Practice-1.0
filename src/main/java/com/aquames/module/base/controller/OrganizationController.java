package com.aquames.module.base.controller;

import com.aquames.common.Constants;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.common.OptionSanitizer;
import com.aquames.framework.annotation.RequiresAnyPerm;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.base.dto.OrgQueryDTO;
import com.aquames.module.base.dto.OrgSaveDTO;
import com.aquames.module.base.entity.BasOrganization;
import com.aquames.module.base.service.OrgService;
import com.aquames.module.base.vo.OrgTreeVO;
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
 * 组织资源控制器：页面 /base/organization，接口 /api/base/org/*。
 */
@Controller
public class OrganizationController {

    private final OrgService orgService;

    public OrganizationController(OrgService orgService) {
        this.orgService = orgService;
    }

    @GetMapping("/base/organization")
    @RequiresPerm("base:org:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "组织资源");
        return "base/organization/list";
    }

    @GetMapping("/api/base/org/tree")
    @RequiresPerm("base:org:list")
    @ResponseBody
    public Result<List<OrgTreeVO>> tree(OrgQueryDTO query) {
        return Result.success(orgService.tree(query));
    }

    @GetMapping("/api/base/org/options")
    @RequiresAnyPerm({"base:org:list", "base:employee:list", "base:station:list",
            "eqm:equipment:list", "eqm:equipment:add", "eqm:equipment:edit",
            "prc:processStation:list", "prc:processStation:add", "prc:processStation:edit",
            "prod:attendance:list", "qms:violation:list", "qms:violation:add",
            "col:record:list", "col:record:add", "col:record:replay",
            "stat:performance:list", "stat:progress:list"})
    @ResponseBody
    public Result<List<BasOrganization>> options() {
        List<BasOrganization> list = orgService.options();
        for (BasOrganization org : list) {
            OptionSanitizer.organization(org);
        }
        return Result.success(list);
    }

    @GetMapping("/api/base/org/{orgId}")
    @RequiresPerm("base:org:list")
    @ResponseBody
    public Result<BasOrganization> detail(@PathVariable("orgId") Long orgId) {
        return Result.success(orgService.getById(orgId));
    }

    @PostMapping("/api/base/org/add")
    @RequiresPerm("base:org:add")
    @OperLog(title = "组织资源", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody OrgSaveDTO dto) {
        orgService.add(dto);
        return Result.success();
    }

    @PostMapping("/api/base/org/edit")
    @RequiresPerm("base:org:edit")
    @OperLog(title = "组织资源", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody OrgSaveDTO dto) {
        orgService.update(dto);
        return Result.success();
    }

    @PostMapping("/api/base/org/delete")
    @RequiresPerm("base:org:delete")
    @OperLog(title = "组织资源", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("orgId") Long orgId) {
        orgService.delete(orgId);
        return Result.success();
    }
}