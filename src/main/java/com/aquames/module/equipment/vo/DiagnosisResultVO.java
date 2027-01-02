package com.aquames.module.equipment.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 故障诊断结果视图：规则匹配出的可能原因、排查步骤、建议备件及同设备历史故障。
 */
@Data
public class DiagnosisResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long equipmentId;
    private String equipmentCode;
    private String equipmentName;
    private String equipmentType;
    private Integer equipmentStatus;
    private Integer severity;
    /** 高 / 中 / 低 */
    private String riskLevel;
    private String matchedRule;
    private String summary;
    private List<String> possibleCauses = new ArrayList<>();
    private List<String> checkSteps = new ArrayList<>();
    private List<String> suggestedParts = new ArrayList<>();
    private List<String> safetyTips = new ArrayList<>();
    private List<FaultVO> similarCases = new ArrayList<>();
    private LocalDateTime diagnosisTime;
}
