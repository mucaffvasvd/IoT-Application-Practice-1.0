package com.aquames.module.quality.service;

import com.aquames.common.PageResult;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.production.vo.WorkOrderVO;
import com.aquames.module.quality.dto.AbnormalHandleDTO;
import com.aquames.module.quality.dto.AbnormalQueryDTO;
import com.aquames.module.quality.dto.AbnormalSaveDTO;
import com.aquames.module.quality.dto.DefectHandleDTO;
import com.aquames.module.quality.dto.DefectQueryDTO;
import com.aquames.module.quality.dto.DefectSaveDTO;
import com.aquames.module.quality.dto.ViolationHandleDTO;
import com.aquames.module.quality.dto.ViolationQueryDTO;
import com.aquames.module.quality.dto.ViolationSaveDTO;
import com.aquames.module.quality.vo.AbnormalVO;
import com.aquames.module.quality.vo.DefectVO;
import com.aquames.module.quality.vo.ViolationVO;

import java.util.List;

/**
 * 质量管理服务：违规记录、残次品上报、异常工序。
 */
public interface QualityService {

    PageResult<DefectVO> pageDefects(DefectQueryDTO query);

    DefectVO getDefect(Long defectId);

    void addDefect(DefectSaveDTO dto);

    void handleDefect(DefectHandleDTO dto);

    void deleteDefect(Long defectId);

    PageResult<ViolationVO> pageViolations(ViolationQueryDTO query);

    ViolationVO getViolation(Long violationId);

    void addViolation(ViolationSaveDTO dto);

    void handleViolation(ViolationHandleDTO dto);

    void deleteViolation(Long violationId);

    PageResult<AbnormalVO> pageAbnormals(AbnormalQueryDTO query);

    AbnormalVO getAbnormal(Long abnormalId);

    void addAbnormal(AbnormalSaveDTO dto);

    void handleAbnormal(AbnormalHandleDTO dto);

    /** 质量记录可选工单（状态 1 已发布 / 2 生产中 / 3 已完工） */
    List<WorkOrderVO> workOrderOptions();

    /** 当前登录账号绑定的在职员工；管理员未绑定员工时返回 null */
    BasEmployee currentEmployee();
}
