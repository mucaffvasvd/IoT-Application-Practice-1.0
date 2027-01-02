package com.aquames.module.dashboard.vo;

import com.aquames.module.alert.vo.AlertSummaryVO;
import com.aquames.module.alert.vo.AlertVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色化生产指挥台聚合数据（服务端按权限裁剪，前端只渲染返回内容）。
 */
@Data
public class DashboardOverviewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<KpiCardVO> kpis = new ArrayList<>();
    private List<TrendPointVO> reportTrend = new ArrayList<>();
    private List<NameValueVO> woStatusDist = new ArrayList<>();
    private List<NameValueVO> defectTypeDist = new ArrayList<>();
    private AlertSummaryVO alertSummary = new AlertSummaryVO();
    private List<AlertVO> alerts = new ArrayList<>();
    private List<QuickActionVO> quickActions = new ArrayList<>();
    private List<ActivityVO> recentLogs = new ArrayList<>();

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedAt;
}
