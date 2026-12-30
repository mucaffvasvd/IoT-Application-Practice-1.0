package com.aquames.module.production.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 工单详情视图：工单基本信息、物料需求、工序进度、质量记录。
 */
@Data
public class WorkOrderDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private WorkOrderVO workOrder;
    private List<WorkOrderMaterialVO> materials = new ArrayList<>();
    private List<WorkOrderProcessVO> processes = new ArrayList<>();
    private List<WorkOrderDefectVO> defects = new ArrayList<>();
    private List<WorkOrderAbnormalVO> abnormals = new ArrayList<>();
}
