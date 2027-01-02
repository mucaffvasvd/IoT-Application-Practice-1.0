package com.aquames.module.alert.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.framework.security.LoginUser;
import com.aquames.module.alert.mapper.AlertMapper;
import com.aquames.module.alert.service.AlertService;
import com.aquames.module.alert.store.AlertStateStore;
import com.aquames.module.alert.vo.AlertListVO;
import com.aquames.module.alert.vo.AlertSummaryVO;
import com.aquames.module.alert.vo.AlertVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * 规则预警实现：纯规则、可解释，不引入黑盒模型；每次查询实时读取业务表与统计视图，
 * 已读/忽略状态按当前用户独立保存（AlertStateStore），不修改业务表结构。
 */
@Service
public class AlertServiceImpl implements AlertService {

    private static final int LOGIN_FAIL_THRESHOLD = 5;
    private static final long IGNORE_HOURS = 24L;
    private static final DateTimeFormatter MINUTE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AlertMapper alertMapper;
    private final AlertStateStore stateStore;

    public AlertServiceImpl(AlertMapper alertMapper, AlertStateStore stateStore) {
        this.alertMapper = alertMapper;
        this.stateStore = stateStore;
    }

    @Override
    public AlertListVO query(LoginUser user, String status) {
        LocalDateTime now = LocalDateTime.now();
        List<AlertVO> alerts = buildVisibleAlerts(user, now);
        AlertSummaryVO summary = new AlertSummaryVO();
        summary.setGeneratedAt(now);
        int total = 0;
        int unread = 0;
        int acknowledged = 0;
        int ignored = 0;
        int high = 0;
        for (AlertVO alert : alerts) {
            AlertStateStore.Entry state = stateStore.get(user.getUserId(), alert.getKey());
            if (state == null) {
                alert.setStatus("NEW");
            } else {
                alert.setStatus(state.getStatus());
                if (state.getUpdatedAt() > 0) {
                    alert.setUpdatedAt(LocalDateTime.ofInstant(
                            java.time.Instant.ofEpochMilli(state.getUpdatedAt()), java.time.ZoneId.systemDefault()));
                }
                if (state.getIgnoreUntil() != null) {
                    alert.setIgnoreUntil(LocalDateTime.ofInstant(
                            java.time.Instant.ofEpochMilli(state.getIgnoreUntil()), java.time.ZoneId.systemDefault()));
                }
            }
            if ("IGNORED".equals(alert.getStatus())) {
                ignored++;
            } else {
                if ("ACK".equals(alert.getStatus())) {
                    acknowledged++;
                } else {
                    unread++;
                }
                total++;
                if ("HIGH".equals(alert.getLevel())) {
                    high++;
                }
            }
        }
        summary.setTotal(total);
        summary.setUnread(unread);
        summary.setAcknowledged(acknowledged);
        summary.setIgnored(ignored);
        summary.setHigh(high);
        alerts.sort(Comparator
                .comparingInt((AlertVO a) -> levelRank(a.getLevel()))
                .thenComparing(a -> a.getOccurredAt() == null ? LocalDateTime.MIN : a.getOccurredAt(),
                        Comparator.reverseOrder())
                .thenComparing(a -> a.getKey() == null ? "" : a.getKey()));

        String filter = status == null ? "" : status.trim().toUpperCase(Locale.ROOT);
        if (!filter.isEmpty() && !"ALL".equals(filter)) {
            if (!"NEW".equals(filter) && !"ACK".equals(filter) && !"IGNORED".equals(filter)) {
                throw new BusinessException("预警状态筛选值只能为 NEW、ACK、IGNORED 或 ALL");
            }
            List<AlertVO> filtered = new ArrayList<>();
            for (AlertVO alert : alerts) {
                if (filter.equals(alert.getStatus())) {
                    filtered.add(alert);
                }
            }
            alerts = filtered;
        }
        AlertListVO result = new AlertListVO();
        result.setAlerts(alerts);
        result.setSummary(summary);
        return result;
    }

    @Override
    public void ack(LoginUser user, String key) {
        requireVisibleAlert(user, key);
        stateStore.ack(user.getUserId(), key);
    }

    @Override
    public void ignore(LoginUser user, String key) {
        requireVisibleAlert(user, key);
        stateStore.ignore(user.getUserId(), key, IGNORE_HOURS);
    }

    @Override
    public void restore(LoginUser user, String key) {
        requireVisibleAlert(user, key);
        stateStore.restore(user.getUserId(), key);
    }

    private void requireVisibleAlert(LoginUser user, String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new BusinessException("预警标识不能为空");
        }
        AlertListVO current = query(user, null);
        for (AlertVO alert : current.getAlerts()) {
            if (key.equals(alert.getKey())) {
                return;
            }
        }
        throw new BusinessException(404, "预警不存在或已解除");
    }

    /* ---------------- 规则构建 ---------------- */

    private List<AlertVO> buildVisibleAlerts(LoginUser user, LocalDateTime now) {
        List<AlertVO> alerts = new ArrayList<>();
        if (hasAny(user, "stat:stock:list", "inv:batch:query")) {
            buildStockAlerts(alerts, now);
        }
        if (hasAny(user, "prod:wo:list", "stat:progress:list")) {
            buildOverdueWoAlerts(alerts, user, now);
        }
        if (hasAny(user, "eqm:plan:list", "eqm:repair:list")) {
            buildMaintenanceAlerts(alerts, now);
        }
        if (hasAny(user, "eqm:fault:list", "eqm:repair:list")) {
            buildFaultAlerts(alerts, user);
        }
        if (user.hasPerm("qms:defect:list")) {
            buildDefectAlerts(alerts, now);
        }
        if (user.hasPerm("qms:abnormal:list")) {
            buildAbnormalAlerts(alerts, now);
        }
        if (user.hasPerm("system:log:list")) {
            buildLoginFailureAlerts(alerts);
        }
        return alerts;
    }

    private void buildStockAlerts(List<AlertVO> alerts, LocalDateTime now) {
        for (AlertMapper.LowStockRow row : alertMapper.selectLowStockRows()) {
            BigDecimal available = nvl(row.getTotalAvailable());
            BigDecimal safety = nvl(row.getSafetyStock());
            BigDecimal gap = safety.subtract(available);
            if (gap.compareTo(BigDecimal.ZERO) < 0) {
                gap = BigDecimal.ZERO;
            }
            AlertVO alert = baseAlert("STOCK_LOW:" + row.getMaterialId(), "STOCK", "库存预警", "MEDIUM",
                    "库存低于安全库存：" + row.getMaterialName());
            alert.setContent("物料 " + row.getMaterialCode() + "（" + row.getMaterialName() + "）当前可用 "
                    + fmt(available) + " " + safe(row.getUnit()) + "，安全库存 " + fmt(safety) + " "
                    + safe(row.getUnit()) + "，缺口 " + fmt(gap) + " " + safe(row.getUnit()) + "。");
            alert.setSuggestion("建议仓库核实可用批次并及时补货或调整领料计划，避免影响已发布工单生产。");
            alert.setActionUrl("/statistics/stock");
            alert.setActionLabel("查看物料库存");
            alert.setTimeText("实时检测");
            alert.setOccurredAt(now);
            alerts.add(alert);
        }
    }

    private void buildOverdueWoAlerts(List<AlertVO> alerts, LoginUser user, LocalDateTime now) {
        for (AlertMapper.OverdueWoRow row : alertMapper.selectOverdueWorkOrders()) {
            AlertVO alert = baseAlert("WO_OVERDUE:" + row.getWoId(), "WORK_ORDER", "工单预警", "HIGH",
                    "工单逾期未完工：" + row.getWoNo());
            long overdueDays = 0;
            if (row.getPlanEndTime() != null) {
                long hours = Math.max(Duration.between(row.getPlanEndTime(), now).toHours(), 0L);
                overdueDays = hours / 24;
            }
            String overdueText = overdueDays > 0 ? "已超期 " + overdueDays + " 天" : "已超期不足 1 天";
            alert.setContent("工单 " + row.getWoNo() + "（" + safe(row.getProductName()) + "）计划结束 "
                    + (row.getPlanEndTime() == null ? "-" : MINUTE_FMT.format(row.getPlanEndTime()))
                    + "，" + overdueText + "，当前完工率 " + fmt(nvl(row.getProgressRate())) + "%，尚未完工。");
            alert.setSuggestion("建议计划员核查瓶颈工序与在岗人员，必要时协调派工、调整计划结束时间或推动工单流转。");
            if (user.hasPerm("prod:wo:list")) {
                alert.setActionUrl("/production/work-order/" + row.getWoId());
                alert.setActionLabel("查看工单详情");
            } else {
                alert.setActionUrl("/statistics/wo-progress");
                alert.setActionLabel("查看工单进度");
            }
            alert.setTimeText("计划结束 " + (row.getPlanEndTime() == null ? "-" : MINUTE_FMT.format(row.getPlanEndTime())));
            alert.setOccurredAt(row.getPlanEndTime() == null ? now : row.getPlanEndTime());
            alerts.add(alert);
        }
    }

    private void buildMaintenanceAlerts(List<AlertVO> alerts, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        for (AlertMapper.MaintenanceDueRow row : alertMapper.selectMaintenanceDueRows()) {
            AlertVO alert = baseAlert("MAINT_DUE:" + row.getPlanId(), "EQUIPMENT", "设备预警", "MEDIUM",
                    "保养计划已到期：" + row.getPlanName());
            long days = row.getNextDate() == null ? 0 : ChronoUnit.DAYS.between(row.getNextDate(), today);
            String dueText = days > 0 ? "已逾期 " + days + " 天" : "今日到期";
            alert.setContent("设备 " + row.getEquipmentCode() + "（" + row.getEquipmentName() + "）的保养计划「"
                    + row.getPlanName() + "」下次保养日为 " + row.getNextDate() + "（" + dueText + "），周期 "
                    + row.getCycleDays() + " 天。");
            alert.setSuggestion("建议维修员尽快执行保养并登记保养记录，完成后系统自动顺延下次保养日期。");
            alert.setActionUrl("/equipment/plan");
            alert.setActionLabel("查看保养计划");
            alert.setTimeText("下次保养 " + row.getNextDate() + "（" + dueText + "）");
            alert.setOccurredAt(row.getNextDate() == null ? now : row.getNextDate().atStartOfDay());
            alerts.add(alert);
        }
    }

    private void buildFaultAlerts(List<AlertVO> alerts, LoginUser user) {
        for (AlertMapper.PendingFaultRow row : alertMapper.selectPendingFaultRows()) {
            AlertVO alert = baseAlert("FAULT_PENDING:" + row.getFaultId(), "EQUIPMENT", "设备预警", "HIGH",
                    "设备故障待派工：" + row.getFaultNo());
            alert.setContent("设备 " + row.getEquipmentCode() + "（" + row.getEquipmentName() + "）上报故障："
                    + shorten(row.getFaultDesc(), 60) + "；紧急程度 " + row.getSeverity() + " 级，当前仍为待派工状态。");
            alert.setSuggestion("建议维修管理员立即派工处理，避免设备停机影响后续工序。");
            if (user.hasPerm("eqm:repair:list")) {
                alert.setActionUrl("/equipment/repair");
                alert.setActionLabel("前往维修派工");
            } else {
                alert.setActionUrl("/equipment/fault");
                alert.setActionLabel("查看故障上报");
            }
            alert.setTimeText("上报于 " + (row.getReportTime() == null ? "-" : MINUTE_FMT.format(row.getReportTime())));
            alert.setOccurredAt(row.getReportTime());
            alerts.add(alert);
        }
    }

    private void buildDefectAlerts(List<AlertVO> alerts, LocalDateTime now) {
        for (AlertMapper.PendingDefectRow row : alertMapper.selectPendingDefectRows()) {
            AlertVO alert = baseAlert("DEFECT_PENDING:" + row.getDefectId(), "QUALITY", "质量预警", "MEDIUM",
                    "残次品待处理：" + row.getDefectNo());
            alert.setContent("工单 " + row.getWoNo() + " 的" + safe(row.getProcessName()) + "工序上报残次品 "
                    + fmt(nvl(row.getDefectQty())) + "（" + safe(row.getDefectType()) + "），处理方式："
                    + safe(row.getHandleMethod()) + "，当前尚未处理。");
            alert.setSuggestion("建议质检员核实残次情况并登记处理结果，避免待处理记录持续堆积。");
            alert.setActionUrl("/quality/defect");
            alert.setActionLabel("查看残次品管理");
            alert.setTimeText("上报于 " + (row.getReportTime() == null ? "-" : MINUTE_FMT.format(row.getReportTime())));
            alert.setOccurredAt(row.getReportTime());
            alerts.add(alert);
        }
    }

    private void buildAbnormalAlerts(List<AlertVO> alerts, LocalDateTime now) {
        for (AlertMapper.OpenAbnormalRow row : alertMapper.selectOpenAbnormalRows()) {
            String statusText = row.getHandleStatus() != null && row.getHandleStatus() == 1 ? "处理中" : "待处理";
            AlertVO alert = baseAlert("ABNORMAL_OPEN:" + row.getAbnormalId(), "QUALITY", "质量预警",
                    row.getHandleStatus() != null && row.getHandleStatus() == 0 ? "HIGH" : "MEDIUM",
                    "异常工序未关闭：" + row.getAbnormalType());
            alert.setContent("工单 " + row.getWoNo() + " 的" + safe(row.getProcessName()) + "工序发生「"
                    + safe(row.getAbnormalType()) + "」异常：" + shorten(row.getAbnormalDesc(), 60)
                    + "；当前状态：" + statusText + "。");
            alert.setSuggestion("请质检员跟进异常处置并填写处理结果，确认闭环后关闭异常工序。");
            alert.setActionUrl("/quality/abnormal");
            alert.setActionLabel("查看异常工序");
            alert.setTimeText("发现于 " + (row.getFindTime() == null ? "-" : MINUTE_FMT.format(row.getFindTime())));
            alert.setOccurredAt(row.getFindTime());
            alerts.add(alert);
        }
    }

    private void buildLoginFailureAlerts(List<AlertVO> alerts) {
        for (AlertMapper.LoginFailureRow row : alertMapper.selectLoginFailureRows(LOGIN_FAIL_THRESHOLD)) {
            String account = safe(row.getOperName());
            String ip = safe(row.getOperIp());
            AlertVO alert = baseAlert("LOGIN_FAIL:" + safeKeyPart(account) + ":" + safeKeyPart(ip),
                    "SECURITY", "安全预警", "HIGH", "账号登录异常：" + account);
            alert.setContent("账号 " + account + " 在来源 IP " + ip + " 近 24 小时内登录失败 "
                    + row.getFailCount() + " 次，已达异常阈值（" + LOGIN_FAIL_THRESHOLD + " 次）。");
            alert.setSuggestion("请核实是否为本人操作；如非本人操作，建议及时重置密码或停用账号，并排查来源 IP。");
            alert.setActionUrl("/system/log");
            alert.setActionLabel("查看操作日志");
            alert.setTimeText("最近失败 " + (row.getLastTime() == null ? "-" : MINUTE_FMT.format(row.getLastTime())));
            alert.setOccurredAt(row.getLastTime());
            alerts.add(alert);
        }
    }

    private AlertVO baseAlert(String key, String type, String typeLabel, String level, String title) {
        AlertVO vo = new AlertVO();
        vo.setKey(key);
        vo.setType(type);
        vo.setTypeLabel(typeLabel);
        vo.setLevel(level);
        vo.setLevelLabel(levelLabel(level));
        vo.setTitle(title);
        return vo;
    }

    private static boolean hasAny(LoginUser user, String... perms) {
        for (String perm : perms) {
            if (user.hasPerm(perm)) {
                return true;
            }
        }
        return false;
    }

    private static int levelRank(String level) {
        if ("HIGH".equals(level)) {
            return 0;
        }
        if ("MEDIUM".equals(level)) {
            return 1;
        }
        return 2;
    }

    private static String levelLabel(String level) {
        if ("HIGH".equals(level)) {
            return "高优先级";
        }
        if ("MEDIUM".equals(level)) {
            return "中优先级";
        }
        return "低优先级";
    }

    private static BigDecimal nvl(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private static String fmt(BigDecimal v) {
        if (v == null) {
            return "0";
        }
        return v.stripTrailingZeros().toPlainString();
    }

    private static String safe(String v) {
        return v == null || v.trim().isEmpty() ? "-" : v.trim();
    }

    private static String shorten(String v, int max) {
        String s = safe(v);
        if (s.length() <= max) {
            return s;
        }
        return s.substring(0, max) + "…";
    }

    private static String safeKeyPart(String v) {
        String s = v == null ? "" : v.replaceAll("[^A-Za-z0-9_.-]", "_");
        return s.length() > 60 ? s.substring(0, 60) : s;
    }
}
