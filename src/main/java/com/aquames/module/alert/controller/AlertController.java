package com.aquames.module.alert.controller;

import com.aquames.common.Result;
import com.aquames.framework.annotation.RequiresPerm;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.alert.dto.AlertActionDTO;
import com.aquames.module.alert.service.AlertService;
import com.aquames.module.alert.vo.AlertListVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 风险预警中心：页面 /alert，接口 /api/alert/*（按角色权限实时计算，个人状态独立持久化）。
 */
@Controller
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/alert")
    @RequiresPerm("alert:list")
    public String page(Model model) {
        model.addAttribute("pageTitle", "风险预警");
        return "alert/list";
    }

    @GetMapping("/api/alert/list")
    @RequiresPerm("alert:list")
    @ResponseBody
    public Result<AlertListVO> list(@RequestParam(value = "status", required = false) String status,
                                    HttpServletRequest request) {
        LoginUser user = SecurityUtils.getLoginUser(request);
        return Result.success(alertService.query(user, status));
    }

    @PostMapping("/api/alert/ack")
    @RequiresPerm("alert:list")
    @ResponseBody
    public Result<Void> ack(@Valid @RequestBody AlertActionDTO dto, HttpServletRequest request) {
        alertService.ack(SecurityUtils.getLoginUser(request), dto.getKey());
        return Result.success();
    }

    @PostMapping("/api/alert/ignore")
    @RequiresPerm("alert:list")
    @ResponseBody
    public Result<Void> ignore(@Valid @RequestBody AlertActionDTO dto, HttpServletRequest request) {
        alertService.ignore(SecurityUtils.getLoginUser(request), dto.getKey());
        return Result.success();
    }

    @PostMapping("/api/alert/restore")
    @RequiresPerm("alert:list")
    @ResponseBody
    public Result<Void> restore(@Valid @RequestBody AlertActionDTO dto, HttpServletRequest request) {
        alertService.restore(SecurityUtils.getLoginUser(request), dto.getKey());
        return Result.success();
    }
}
