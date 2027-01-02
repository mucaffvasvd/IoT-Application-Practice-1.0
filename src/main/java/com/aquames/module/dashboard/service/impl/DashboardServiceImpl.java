package com.aquames.module.dashboard.service.impl;

import com.aquames.framework.security.LoginUser;
import com.aquames.module.alert.service.AlertService;
import com.aquames.module.alert.vo.AlertListVO;
import com.aquames.module.alert.vo.AlertSummaryVO;
import com.aquames.module.alert.vo.AlertVO;
import com.aquames.module.dashboard.mapper.DashboardMapper;
import com.aquames.module.dashboard.service.DashboardService;
import com.aquames.module.dashboard.vo.ActivityVO;
import com.aquames.module.dashboard.vo.DashboardOverviewVO;
import com.aquames.module.dashboard.vo.KpiCardVO;
import com.aquames.module.dashboard.vo.NameValueVO;
import com.aquames.module.dashboard.vo.QuickActionVO;
import com.aquames.module.dashboard.vo.TrendPointVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 生产指挥台实现：所有指标均从现有业务表 / 5 个统计视图 / 预警规则实时计算，
 * 并按当前登录用户权限裁剪，避免跨角色泄露未授权模块数据。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;
    private final AlertService alertService;

    public DashboardServiceImpl(DashboardMapper dashboardMapper, AlertService alertService) {
        this.dashboardMapper = dashboardMapper;
        this.alertService = alertService;
    }

    @Override
    public DashboardOverviewVO overview(LoginUser user) {
        LocalDateTime now = LocalDateTime.now();
        DashboardOverviewVO vo = new DashboardOverviewVO();
        vo.setGeneratedAt(now);

        boolean canWo = hasAny(user, "stat:progress:list", "prod:wo:list");
        boolean canYield = hasAny(user, "stat:progress:list", "stat:performance:list", "qms:yield:query");
        boolean canReportRaw = user.hasPerm("prod:report:list");
        boolean canReport = canYield || canReportRaw;
        boolean canStock = hasAny(user, "stat:stock:list", "inv:batch:query");
        boolean canDefectList = user.hasPerm("qms:defect:list");
        boolean canDefectSummary = user.hasPerm("stat:defect:list");
        boolean canQuality = canDefectList || canDefectSummary;
        boolean canAbnormal = user.hasPerm("qms:abnormal:list");
        boolean hasFault = hasAny(user, "eqm:fault:list", "eqm:repair:list");
        boolean hasPlan = hasAny(user, "eqm:plan:list", "eqm:repair:list");
        boolean canEquip = hasFault || hasPlan;
        boolean processOnly = !canWo && !canReport && !canStock && !canQuality && !canEquip
                && hasAny(user, "prc:process:list", "prc:route:list", "base:material:list", "base:bom:list");

        /* ---------------- 预警（先查一次，汇总与列表共用） ---------------- */
        AlertListVO alertData = null;
        if (user.hasPerm("alert:list")) {
            alertData = alertService.query(user, null);
            AlertSummaryVO summary = alertData.getSummary();
            vo.setAlertSummary(summary);
            List<AlertVO> topAlerts = new ArrayList<>();
            for (AlertVO alert : alertData.getAlerts()) {
                if ("IGNORED".equals(alert.getStatus())) {
                    continue;
                }
                topAlerts.add(alert);
                if (topAlerts.size() >= 6) {
                    break;
                }
            }
            vo.setAlerts(topAlerts);
        } else {
            AlertSummaryVO summary = new AlertSummaryVO();
            summary.setGeneratedAt(now);
            vo.setAlertSummary(summary);
        }

        /* ---------------- KPI 卡片 ---------------- */
        List<KpiCardVO> kpis = new ArrayList<>();
        if (alertData != null) {
            AlertSummaryVO s = alertData.getSummary();
            String sub = "未解除 " + s.getTotal() + " 条 · 高优先级 " + s.getHigh() + " 条";
            kpis.add(kpi("alerts", "未读预警", String.valueOf(s.getUnread()), "条", sub,
                    "bi-bell-fill", s.getUnread() > 0 ? "danger" : "success", "/alert"));
        }
        if (processOnly) {
            DashboardMapper.ProcessStatsRow ps = dashboardMapper.selectProcessStats();
            kpis.add(kpi("process", "工艺基础数据", str(ps.getEnabledRouteCount()), "条启用路线",
                    "启用工序 " + str(ps.getProcessCount()) + " 道 · 物料 " + str(ps.getMaterialCount())
                            + " 种 · 启用 BOM " + str(ps.getEnabledBomCount()) + " 个",
                    "bi-diagram-3", "primary", "/process/route"));
        }

        DashboardMapper.WorkOrderStatsRow woStats = canWo ? dashboardMapper.selectWorkOrderStats() : null;
        if (woStats != null) {
            String sub = "生产中 " + str(woStats.getProducingCount()) + " 单 · 已完工 "
                    + str(woStats.getCompletedCount()) + " 单 · 平均进度 " + fmt(woStats.getAvgProgress()) + "%";
            String url = user.hasPerm("prod:wo:list") ? "/production/work-order" : "/statistics/wo-progress";
            kpis.add(kpi("workOrder", "生产工单", str(woStats.getTotalCount()), "单", sub,
                    "bi-clipboard-check", "primary", url));
        }

        DashboardMapper.ReportStatsRow reportStats = canReport ? dashboardMapper.selectReportStats() : null;
        if (reportStats != null) {
            if (canYield) {
                String sub = "成品 " + str(reportStats.getGoodPieces()) + " 片 · 残次 "
                        + str(reportStats.getDefectPieces()) + " 片 · 共 " + str(reportStats.getTotalPieces()) + " 片";
                String url;
                if (user.hasPerm("qms:yield:query")) {
                    url = "/quality/yield";
                } else if (user.hasPerm("stat:performance:list")) {
                    url = "/statistics/performance";
                } else if (user.hasPerm("prod:report:list")) {
                    url = "/production/report";
                } else {
                    url = "/statistics/wo-progress";
                }
                kpis.add(kpi("yield", "综合成品率", fmt(reportStats.getYieldRate()), "%", sub,
                        "bi-graph-up-arrow", "success", url));
            } else {
                String sub = "成品 " + str(reportStats.getGoodPieces()) + " 片 · 残次 "
                        + str(reportStats.getDefectPieces()) + " 片 · 报工 " + str(reportStats.getReportCount()) + " 次";
                kpis.add(kpi("report", "累计报工片数", str(reportStats.getTotalPieces()), "片", sub,
                        "bi-clipboard-data", "info", "/production/report"));
            }
        }

        DashboardMapper.StockStatsRow stockStats = canStock ? dashboardMapper.selectStockStats() : null;
        if (stockStats != null) {
            String url = user.hasPerm("stat:stock:list") ? "/statistics/stock" : "/inventory/batch";
            kpis.add(kpi("lowStock", "低库存物料", str(stockStats.getLowStockCount()), "种",
                    "物料共 " + str(stockStats.getMaterialCount()) + " 种 · 正常 " + str(stockStats.getNormalCount()) + " 种",
                    "bi-box-seam", stockStats.getLowStockCount() != null && stockStats.getLowStockCount() > 0 ? "warning" : "success",
                    url));
            if (!canWo && !canReport && !canQuality && !canEquip) {
                kpis.add(kpi("stockTotal", "物料种类", str(stockStats.getMaterialCount()), "种",
                        "低库存 " + str(stockStats.getLowStockCount()) + " 种 · 正常 " + str(stockStats.getNormalCount()) + " 种",
                        "bi-boxes", "info", url));
            }
        }

        if (canDefectList) {
            DashboardMapper.DefectStatsRow ds = dashboardMapper.selectDefectStats();
            String sub = "残次记录 " + str(ds.getRecordCount()) + " 条";
            if (canAbnormal) {
                DashboardMapper.AbnormalStatsRow as = dashboardMapper.selectAbnormalStats();
                sub += " · 未关闭异常 " + str(as.getOpenCount()) + " 项";
            }
            kpis.add(kpi("quality", "待处理残次品", str(ds.getPendingCount()), "条", sub,
                    "bi-exclamation-diamond", ds.getPendingCount() != null && ds.getPendingCount() > 0 ? "danger" : "success",
                    "/quality/defect"));
        } else if (canDefectSummary) {
            DashboardMapper.DefectViewStatsRow dv = dashboardMapper.selectDefectViewStats();
            String sub = "涉及工单 " + str(dv.getWoCount()) + " 张 · 汇总记录 " + str(dv.getRecordCount()) + " 条";
            kpis.add(kpi("defectSummary", "残次品数量", fmt(dv.getTotalQty()), "片", sub,
                    "bi-exclamation-triangle", "warning", "/statistics/defect"));
        }

        if (canEquip) {
            DashboardMapper.EquipmentStatsRow es = dashboardMapper.selectEquipmentStats();
            if (hasFault && hasPlan) {
                long pending = nvl(es.getPendingFaultCount());
                long due = nvl(es.getDuePlanCount());
                long total = pending + due;
                String url = user.hasPerm("eqm:repair:list") ? "/equipment/repair" : "/equipment/fault";
                kpis.add(kpi("equipTodo", "设备待办", String.valueOf(total), "项",
                        "待派工故障 " + pending + " 项 · 到期保养 " + due + " 项",
                        "bi-tools", total > 0 ? "danger" : "success", url));
            } else if (hasFault) {
                long pending = nvl(es.getPendingFaultCount());
                kpis.add(kpi("equipTodo", "待派工故障", String.valueOf(pending), "项",
                        "处理中故障 " + str(es.getActiveFaultCount()) + " 项",
                        "bi-tools", pending > 0 ? "danger" : "success", "/equipment/fault"));
            } else {
                long due = nvl(es.getDuePlanCount());
                kpis.add(kpi("equipTodo", "到期保养计划", String.valueOf(due), "项",
                        "启用计划 " + str(es.getActivePlanCount()) + " 条",
                        "bi-calendar-check", due > 0 ? "warning" : "success", "/equipment/plan"));
            }
        }
        vo.setKpis(kpis);

        /* ---------------- 图表 ---------------- */
        boolean canTrend = hasAny(user, "prod:report:list", "stat:progress:list",
                "stat:performance:list", "qms:yield:query");
        if (canTrend) {
            List<TrendPointVO> trend = dashboardMapper.selectReportTrend();
            if (trend == null) {
                trend = new ArrayList<>();
            }
            Collections.reverse(trend);
            vo.setReportTrend(trend);
        }
        if (canWo) {
            List<NameValueVO> dist = dashboardMapper.selectWoStatusDist();
            vo.setWoStatusDist(dist == null ? new ArrayList<>() : dist);
        }
        if (canQuality) {
            List<NameValueVO> dist = dashboardMapper.selectDefectTypeDist();
            vo.setDefectTypeDist(dist == null ? new ArrayList<>() : dist);
        }

        /* ---------------- 快捷入口 ---------------- */
        vo.setQuickActions(buildQuickActions(user));

        /* ---------------- 最近操作动态 ---------------- */
        if (user.hasPerm("system:log:list")) {
            List<ActivityVO> logs = dashboardMapper.selectRecentActivity();
            vo.setRecentLogs(logs == null ? new ArrayList<>() : logs);
        }
        return vo;
    }

    private List<QuickActionVO> buildQuickActions(LoginUser user) {
        List<QuickActionVO> list = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (user.isAdmin()) {
            addAction(list, seen, "生产工单", "工单状态与进度跟踪", "bi-clipboard-check", "/production/work-order", "primary");
            addAction(list, seen, "用户管理", "账号、角色分配与启停", "bi-people", "/system/user", "info");
            addAction(list, seen, "角色管理", "角色维护与菜单授权", "bi-person-badge", "/system/role", "info");
            addAction(list, seen, "风险预警", "查看全部规则预警", "bi-bell", "/alert", "danger");
            addAction(list, seen, "质量追溯", "按工单/批次追溯与溯源码", "bi-diagram-3", "/statistics/trace", "success");
            addAction(list, seen, "物料库存", "可用库存与安全库存对比", "bi-box-seam", "/statistics/stock", "warning");
            addAction(list, seen, "工艺路线", "工序与工艺路线配置", "bi-diagram-2", "/process/route", "primary");
            addAction(list, seen, "操作日志", "登录与关键操作审计", "bi-journal-text", "/system/log", "dark");
            return list;
        }
        addIfPerm(list, seen, user, new String[]{"prod:report:list"}, "生产报工", "手工/采集报工记录", "bi-check2-square", "/production/report", "primary");
        addIfPerm(list, seen, user, new String[]{"prod:attendance:list"}, "上岗记录", "上岗登记与下岗", "bi-clock-history", "/production/attendance", "primary");
        addIfPerm(list, seen, user, new String[]{"prod:dispatch:list"}, "派工任务", "派工与任务状态跟踪", "bi-person-workspace", "/production/dispatch", "primary");
        addIfPerm(list, seen, user, new String[]{"prod:wo:list"}, "生产工单", "查看工单与工序进度", "bi-clipboard-check", "/production/work-order", "primary");
        addIfPerm(list, seen, user, new String[]{"prod:order:list"}, "模拟订单", "订单创建与 CSV/JSON 导入", "bi-file-earmark-text", "/production/order", "primary");
        addIfPerm(list, seen, user, new String[]{"qms:defect:list"}, "残次品管理", "残次品登记与处理", "bi-exclamation-diamond", "/quality/defect", "danger");
        addIfPerm(list, seen, user, new String[]{"qms:abnormal:list"}, "异常工序", "异常发现与闭环处理", "bi-bug", "/quality/abnormal", "warning");
        addIfPerm(list, seen, user, new String[]{"qms:yield:query"}, "成品率统计", "按员工/工单查看成品率", "bi-graph-up", "/quality/yield", "success");
        addIfPerm(list, seen, user, new String[]{"qms:violation:list"}, "违规记录", "现场违规与处理结果", "bi-person-exclamation", "/quality/violation", "warning");
        addIfPerm(list, seen, user, new String[]{"eqm:fault:add", "eqm:fault:list"}, "故障上报", "设备故障上报与查询", "bi-exclamation-circle", "/equipment/fault", "danger");
        addIfPerm(list, seen, user, new String[]{"eqm:repair:list"}, "维修派工", "维修任务派工与完工", "bi-wrench-adjustable", "/equipment/repair", "danger");
        addIfPerm(list, seen, user, new String[]{"eqm:plan:list"}, "保养计划", "保养计划执行与到期跟踪", "bi-calendar-check", "/equipment/plan", "warning");
        addIfPerm(list, seen, user, new String[]{"eqm:diagnosis:list"}, "故障诊断", "按故障现象辅助诊断", "bi-activity", "/equipment/diagnosis", "info");
        addIfPerm(list, seen, user, new String[]{"eqm:equipment:list"}, "设备台账", "设备档案与状态", "bi-cpu", "/equipment/equipment", "info");
        addIfPerm(list, seen, user, new String[]{"eqm:spare:list"}, "备件目录", "维修备件与安全库存", "bi-box-seam", "/equipment/spare-part", "info");
        addIfPerm(list, seen, user, new String[]{"inv:batch:query"}, "库存批次", "批次库存与入库流水", "bi-boxes", "/inventory/batch", "warning");
        addIfPerm(list, seen, user, new String[]{"stat:stock:list"}, "物料库存", "库存统计与低库存提示", "bi-bar-chart", "/statistics/stock", "warning");
        addIfPerm(list, seen, user, new String[]{"stat:trace:query"}, "质量追溯", "追溯与成品溯源码", "bi-diagram-3", "/statistics/trace", "success");
        addIfPerm(list, seen, user, new String[]{"stat:progress:list"}, "工单进度", "工单完工率统计", "bi-list-task", "/statistics/wo-progress", "primary");
        addIfPerm(list, seen, user, new String[]{"stat:defect:list"}, "残次品汇总", "按产品/工序/缺陷汇总", "bi-pie-chart", "/statistics/defect", "warning");
        addIfPerm(list, seen, user, new String[]{"stat:performance:list"}, "人员绩效", "人员产量与成品率", "bi-person-badge", "/statistics/performance", "success");
        addIfPerm(list, seen, user, new String[]{"col:record:list"}, "采集记录", "采集记录查询与回放", "bi-broadcast", "/collection/record", "info");
        addIfPerm(list, seen, user, new String[]{"base:material:list"}, "物料产品", "物料、产品与备件档案", "bi-building", "/base/material", "primary");
        addIfPerm(list, seen, user, new String[]{"base:bom:list"}, "BOM 管理", "物料清单与版本", "bi-diagram-2", "/base/bom", "primary");
        addIfPerm(list, seen, user, new String[]{"base:org:list"}, "组织资源", "企业/车间/工站/工位", "bi-diagram-3", "/base/organization", "info");
        addIfPerm(list, seen, user, new String[]{"base:employee:list"}, "员工档案", "员工信息与在岗状态", "bi-person-vcard", "/base/employee", "info");
        addIfPerm(list, seen, user, new String[]{"prc:route:list"}, "工艺路线", "产品工艺路线与工序", "bi-signpost-split", "/process/route", "primary");
        addIfPerm(list, seen, user, new String[]{"prc:process:list"}, "工序管理", "工序字典维护", "bi-gear", "/process/process", "primary");
        addIfPerm(list, seen, user, new String[]{"prc:routeProcess:list"}, "路线工序", "路线工序顺序与标准工时", "bi-list-ol", "/process/route-process", "info");
        addIfPerm(list, seen, user, new String[]{"prc:processStation:list"}, "工序工站", "工序工站与采集方式", "bi-hdd-network", "/process/process-station", "info");
        return list;
    }

    private void addIfPerm(List<QuickActionVO> list, Set<String> seen, LoginUser user,
                           String[] perms, String label, String desc, String icon, String url, String tone) {
        if (list.size() >= 8) {
            return;
        }
        for (String perm : perms) {
            if (user.hasPerm(perm)) {
                addAction(list, seen, label, desc, icon, url, tone);
                return;
            }
        }
    }

    private void addAction(List<QuickActionVO> list, Set<String> seen, String label, String desc,
                           String icon, String url, String tone) {
        if (list.size() >= 8 || !seen.add(url)) {
            return;
        }
        QuickActionVO action = new QuickActionVO();
        action.setLabel(label);
        action.setDesc(desc);
        action.setIcon(icon);
        action.setUrl(url);
        action.setTone(tone);
        list.add(action);
    }

    private KpiCardVO kpi(String key, String label, String value, String unit, String sub,
                          String icon, String tone, String url) {
        KpiCardVO card = new KpiCardVO();
        card.setKey(key);
        card.setLabel(label);
        card.setValue(value);
        card.setUnit(unit);
        card.setSub(sub);
        card.setIcon(icon);
        card.setTone(tone);
        card.setUrl(url);
        return card;
    }

    private static boolean hasAny(LoginUser user, String... perms) {
        for (String perm : perms) {
            if (user.hasPerm(perm)) {
                return true;
            }
        }
        return false;
    }

    private static long nvl(Long v) {
        return v == null ? 0L : v;
    }

    private static String str(Long v) {
        return v == null ? "0" : String.valueOf(v);
    }

    private static String fmt(BigDecimal v) {
        if (v == null) {
            return "0";
        }
        return v.stripTrailingZeros().toPlainString();
    }
}
