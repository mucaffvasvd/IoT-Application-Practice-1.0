package com.aquames.module.equipment.service;

import com.aquames.common.PageResult;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.equipment.dto.FaultQueryDTO;
import com.aquames.module.equipment.dto.FaultSaveDTO;
import com.aquames.module.equipment.dto.PlanExecuteDTO;
import com.aquames.module.equipment.dto.PlanQueryDTO;
import com.aquames.module.equipment.dto.PlanSaveDTO;
import com.aquames.module.equipment.dto.RecordQueryDTO;
import com.aquames.module.equipment.dto.RepairFinishDTO;
import com.aquames.module.equipment.dto.RepairQueryDTO;
import com.aquames.module.equipment.vo.FaultVO;
import com.aquames.module.equipment.vo.MaintenancePlanVO;
import com.aquames.module.equipment.vo.MaintenanceRecordVO;
import com.aquames.module.equipment.vo.RepairOrderVO;

import java.util.List;

/**
 * 设备保养与故障维修服务：保养计划/记录、故障上报、派工、开工、完工、关闭。
 */
public interface MaintenanceService {

    /* ---------- 保养计划与保养记录 ---------- */

    PageResult<MaintenancePlanVO> pagePlans(PlanQueryDTO query);

    MaintenancePlanVO getPlan(Long planId);

    /** 新增或修改保养计划（planId 为空新增，否则修改） */
    void savePlan(PlanSaveDTO dto);

    void deletePlan(Long planId);

    /** 执行保养：写入保养记录，回写上次/下次保养日期与计划状态 */
    void executePlan(PlanExecuteDTO dto);

    PageResult<MaintenanceRecordVO> pageRecords(RecordQueryDTO query);

    /* ---------- 故障上报与派工维修 ---------- */

    PageResult<FaultVO> pageFaults(FaultQueryDTO query);

    FaultVO getFault(Long faultId);

    /** 故障上报，生成 FRyyyyMMddNNN 故障单号 */
    void reportFault(FaultSaveDTO dto);

    PageResult<RepairOrderVO> pageRepairs(RepairQueryDTO query);

    RepairOrderVO getRepair(Long repairId);

    /** 派工（故障单待派工）或改派（故障单已派工且原派工单未开工） */
    void dispatch(Long faultId, Long repairerId, String reassignReason);

    void startRepair(Long repairId);

    void finishRepair(RepairFinishDTO dto);

    /** 关闭已完工的故障单与对应派工单，归档只读 */
    void closeFault(Long faultId);

    /* ---------- 页面下拉选项 ---------- */

    BasEmployee currentEmployee();

    List<BasEmployee> repairerOptions();

    List<FaultVO> pendingFaults();
}
