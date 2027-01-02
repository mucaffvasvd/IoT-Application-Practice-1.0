package com.aquames.module.equipment.service;

import com.aquames.module.equipment.dto.DiagnosisRequestDTO;
import com.aquames.module.equipment.vo.DiagnosisResultVO;

/**
 * 故障诊断辅助服务（基于设备类型 + 故障关键词的规则推理，并关联同设备历史故障）。
 */
public interface DiagnosisService {

    DiagnosisResultVO analyze(DiagnosisRequestDTO dto);
}
