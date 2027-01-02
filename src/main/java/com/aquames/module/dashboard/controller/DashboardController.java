package com.aquames.module.dashboard.controller;

import com.aquames.common.Result;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.dashboard.service.DashboardService;
import com.aquames.module.dashboard.vo.DashboardOverviewVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * 生产指挥台接口：/api/dashboard/overview（登录即可访问，数据按当前用户权限服务端裁剪）。
 */
@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/api/dashboard/overview")
    @ResponseBody
    public Result<DashboardOverviewVO> overview(HttpServletRequest request) {
        LoginUser user = SecurityUtils.getLoginUser(request);
        if (user == null) {
            return Result.fail(401, "登录已过期，请重新登录");
        }
        return Result.success(dashboardService.overview(user));
    }
}
