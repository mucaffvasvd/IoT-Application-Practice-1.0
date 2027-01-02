package com.aquames.module.dashboard.service;

import com.aquames.framework.security.LoginUser;
import com.aquames.module.dashboard.vo.DashboardOverviewVO;

/**
 * 角色化生产指挥台服务。
 */
public interface DashboardService {

    /**
     * 按当前用户权限聚合工作台数据（KPI、图表、预警、快捷入口、最近动态）。
     */
    DashboardOverviewVO overview(LoginUser user);
}
