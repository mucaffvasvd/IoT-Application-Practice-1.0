package com.aquames.module.production.service;

import com.aquames.common.PageResult;
import com.aquames.module.production.dto.WorkOrderQueryDTO;
import com.aquames.module.production.dto.WorkOrderSaveDTO;
import com.aquames.module.production.vo.WorkOrderDetailVO;
import com.aquames.module.production.vo.WorkOrderMaterialVO;
import com.aquames.module.production.vo.WorkOrderProcessVO;
import com.aquames.module.production.vo.WorkOrderVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 生产工单服务：草稿创建/修改/删除、发布备料与状态机。
 */
public interface WorkOrderService {

    PageResult<WorkOrderVO> page(WorkOrderQueryDTO query);

    List<WorkOrderVO> options(Boolean activeOnly);

    WorkOrderVO getVo(Long woId);

    WorkOrderDetailVO detail(Long woId);

    List<WorkOrderMaterialVO> listMaterials(Long woId);

    List<WorkOrderProcessVO> listProcesses(Long woId);

    void add(WorkOrderSaveDTO dto);

    void update(WorkOrderSaveDTO dto);

    void delete(Long woId);

    /** 发布工单：校验 BOM/路线/库存，FIFO 扣减库存并写流水、回写已备料、置工单与订单状态 */
    void publish(Long woId);

    /** 工单状态流转（2→3 完工确认，3→4 关闭归档；1→2 开始生产也会由派工/报工自动触发） */
    void changeStatus(Long woId, Integer target);

    /** 首次派工开工或首次报工时推进工序/工单/订单状态到生产中 */
    void startProcess(Long wopId, LocalDateTime eventTime);

    /** 按末道工序汇总工单完工数量与合格数量 */
    void syncProgressFromFinalProcess(Long woId, String operator, LocalDateTime now);
}
