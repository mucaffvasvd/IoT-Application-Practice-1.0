package com.aquames.module.system.controller;

import com.aquames.common.Constants;
import com.aquames.common.Result;
import com.aquames.framework.annotation.OperLog;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.module.system.dto.MenuSaveDTO;
import com.aquames.module.system.service.MenuService;
import com.aquames.module.system.vo.MenuTreeVO;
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
 * 菜单管理控制器：页面 /system/menu，接口 /api/system/menu/*。
 */
@Controller
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/system/menu")
    @RequiresPerm("system:menu:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "菜单管理");
        return "system/menu/list";
    }

    @GetMapping("/api/system/menu/tree")
    @RequiresPerm("system:menu:list")
    @ResponseBody
    public Result<List<MenuTreeVO>> tree() {
        return Result.success(menuService.listMenuTree());
    }

    @PostMapping("/api/system/menu/add")
    @RequiresPerm("system:menu:add")
    @OperLog(title = "菜单管理", businessType = Constants.LOG_BIZ_ADD)
    @ResponseBody
    public Result<Void> add(@Valid @RequestBody MenuSaveDTO dto) {
        menuService.addMenu(dto);
        return Result.success();
    }

    @PostMapping("/api/system/menu/edit")
    @RequiresPerm("system:menu:edit")
    @OperLog(title = "菜单管理", businessType = Constants.LOG_BIZ_UPDATE)
    @ResponseBody
    public Result<Void> edit(@Valid @RequestBody MenuSaveDTO dto) {
        menuService.updateMenu(dto);
        return Result.success();
    }

    @PostMapping("/api/system/menu/delete")
    @RequiresPerm("system:menu:delete")
    @OperLog(title = "菜单管理", businessType = Constants.LOG_BIZ_DELETE)
    @ResponseBody
    public Result<Void> delete(@RequestParam("menuId") Long menuId) {
        menuService.deleteMenu(menuId);
        return Result.success();
    }
}
