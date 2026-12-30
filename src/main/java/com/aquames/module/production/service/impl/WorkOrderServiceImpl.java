package com.aquames.module.production.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasBom;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.mapper.BomItemMapper;
import com.aquames.module.base.mapper.BomMapper;
import com.aquames.module.base.mapper.MaterialMapper;
import com.aquames.module.base.vo.BomItemVO;
import com.aquames.module.inventory.service.InventoryService;
import com.aquames.module.process.dto.RouteProcessQueryDTO;
import com.aquames.module.process.entity.PrcRoute;
import com.aquames.module.process.mapper.RouteMapper;
import com.aquames.module.process.mapper.RouteProcessMapper;
import com.aquames.module.process.vo.RouteProcessVO;
import com.aquames.module.production.dto.WorkOrderQueryDTO;
import com.aquames.module.production.dto.WorkOrderSaveDTO;
import com.aquames.module.production.entity.ProductionOrder;
import com.aquames.module.production.entity.WorkOrder;
import com.aquames.module.production.entity.WorkOrderMaterial;
import com.aquames.module.production.entity.WorkOrderProcess;
import com.aquames.module.production.mapper.OrderMapper;
import com.aquames.module.production.mapper.WorkOrderMapper;
import com.aquames.module.production.mapper.WorkOrderMaterialMapper;
import com.aquames.module.production.mapper.WorkOrderProcessMapper;
import com.aquames.module.production.service.WorkOrderService;
import com.aquames.module.production.vo.WorkOrderDetailVO;
import com.aquames.module.production.vo.WorkOrderMaterialVO;
import com.aquames.module.production.vo.WorkOrderProcessVO;
import com.aquames.module.production.vo.WorkOrderVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 生产工单服务实现：草稿创建/修改/删除、发布 FIFO 备料、状态流转与详情汇总。
 */
@Service
public class WorkOrderServiceImpl implements WorkOrderService {

    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderMaterialMapper workOrderMaterialMapper;
    private final WorkOrderProcessMapper workOrderProcessMapper;
    private final OrderMapper orderMapper;
    private final MaterialMapper materialMapper;
    private final BomMapper bomMapper;
    private final BomItemMapper bomItemMapper;
    private final RouteMapper routeMapper;
    private final RouteProcessMapper routeProcessMapper;
    private final InventoryService inventoryService;

    public WorkOrderServiceImpl(WorkOrderMapper workOrderMapper, WorkOrderMaterialMapper workOrderMaterialMapper,
                                WorkOrderProcessMapper workOrderProcessMapper, OrderMapper orderMapper,
                                MaterialMapper materialMapper, BomMapper bomMapper, BomItemMapper bomItemMapper,
                                RouteMapper routeMapper, RouteProcessMapper routeProcessMapper,
                                InventoryService inventoryService) {
        this.workOrderMapper = workOrderMapper;
        this.workOrderMaterialMapper = workOrderMaterialMapper;
        this.workOrderProcessMapper = workOrderProcessMapper;
        this.orderMapper = orderMapper;
        this.materialMapper = materialMapper;
        this.bomMapper = bomMapper;
        this.bomItemMapper = bomItemMapper;
        this.routeMapper = routeMapper;
        this.routeProcessMapper = routeProcessMapper;
        this.inventoryService = inventoryService;
    }

    @Override
    public PageResult<WorkOrderVO> page(WorkOrderQueryDTO query) {
        query.setWoNo(trimToNull(query.getWoNo()));
        query.setOrderNo(trimToNull(query.getOrderNo()));
        query.setProductName(trimToNull(query.getProductName()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<WorkOrderVO> list = workOrderMapper.selectWorkOrderList(query);
        PageInfo<WorkOrderVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public List<WorkOrderVO> options(Boolean activeOnly) {
        return workOrderMapper.selectOptions(activeOnly != null && activeOnly);
    }

    @Override
    public WorkOrderVO getVo(Long woId) {
        WorkOrderVO vo = workOrderMapper.selectWorkOrderVoById(woId);
        if (vo == null) {
            throw new BusinessException("工单不存在");
        }
        return vo;
    }

    @Override
    public WorkOrderDetailVO detail(Long woId) {
        WorkOrderDetailVO detail = new WorkOrderDetailVO();
        detail.setWorkOrder(getVo(woId));
        detail.setMaterials(workOrderMaterialMapper.selectByWoId(woId));
        detail.setProcesses(workOrderProcessMapper.selectByWoId(woId));
        detail.setDefects(workOrderMapper.selectDefectsByWoId(woId));
        detail.setAbnormals(workOrderMapper.selectAbnormalsByWoId(woId));
        return detail;
    }

    @Override
    public List<WorkOrderMaterialVO> listMaterials(Long woId) {
        return workOrderMaterialMapper.selectByWoId(woId);
    }

    @Override
    public List<WorkOrderProcessVO> listProcesses(Long woId) {
        return workOrderProcessMapper.selectByWoId(woId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(WorkOrderSaveDTO dto) {
        ProductionOrder order = orderMapper.selectByIdForUpdate(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("来源订单不存在");
        }
        if (order.getOrderStatus() == null || order.getOrderStatus() != Constants.ORDER_STATUS_NEW) {
            throw new BusinessException("仅待下工单状态的订单可生成工单");
        }
        if (workOrderMapper.countUnclosedByOrderId(order.getOrderId(), null) > 0) {
            throw new BusinessException("该订单已存在未关闭工单，不能重复下工单");
        }
        BigDecimal planQty = normalizeQty(dto.getPlanQty());
        if (planQty.compareTo(order.getQty()) > 0) {
            throw new BusinessException("计划数量不能超过订单数量（"
                    + order.getQty().stripTrailingZeros().toPlainString() + "）");
        }
        LocalDateTime planStart = parseDateTime(dto.getPlanStartTime(), "计划开工时间");
        LocalDateTime planEnd = parseDateTime(dto.getPlanEndTime(), "计划完工时间");
        if (!planEnd.isAfter(planStart)) {
            throw new BusinessException("计划完工时间必须晚于计划开工时间");
        }
        validateBomAndRouteForDraft(order.getProductId(), dto.getBomId(), dto.getRouteId());

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        WorkOrder wo = new WorkOrder();
        wo.setWoNo(generateWoNo(now.toLocalDate()));
        wo.setOrderId(order.getOrderId());
        wo.setProductId(order.getProductId());
        wo.setBomId(dto.getBomId());
        wo.setRouteId(dto.getRouteId());
        wo.setPlanQty(planQty);
        wo.setFinishedQty(BigDecimal.ZERO);
        wo.setQualifiedQty(BigDecimal.ZERO);
        wo.setPlanStartTime(planStart);
        wo.setPlanEndTime(planEnd);
        wo.setWoStatus(Constants.WO_STATUS_DRAFT);
        wo.setRemark(trimToNull(dto.getRemark()));
        wo.setCreateBy(operator);
        wo.setCreateTime(now);
        wo.setUpdateBy(operator);
        wo.setUpdateTime(now);
        try {
            workOrderMapper.insert(wo);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("工单号生成冲突，请重新提交");
        }
        rebuildMaterials(wo, operator, now);
        rebuildProcesses(wo, operator, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WorkOrderSaveDTO dto) {
        if (dto.getWoId() == null) {
            throw new BusinessException("工单ID不能为空");
        }
        WorkOrder wo = workOrderMapper.selectByIdForUpdate(dto.getWoId());
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() == null || wo.getWoStatus() != Constants.WO_STATUS_DRAFT) {
            throw new BusinessException("仅草稿状态的工单可修改");
        }
        ProductionOrder order = orderMapper.selectById(wo.getOrderId());
        if (order == null) {
            throw new BusinessException("来源订单不存在");
        }
        if (order.getOrderStatus() != null && order.getOrderStatus() == Constants.ORDER_STATUS_CANCELLED) {
            throw new BusinessException("来源订单已取消，不能修改工单");
        }
        BigDecimal planQty = normalizeQty(dto.getPlanQty());
        if (planQty.compareTo(order.getQty()) > 0) {
            throw new BusinessException("计划数量不能超过订单数量（"
                    + order.getQty().stripTrailingZeros().toPlainString() + "）");
        }
        LocalDateTime planStart = parseDateTime(dto.getPlanStartTime(), "计划开工时间");
        LocalDateTime planEnd = parseDateTime(dto.getPlanEndTime(), "计划完工时间");
        if (!planEnd.isAfter(planStart)) {
            throw new BusinessException("计划完工时间必须晚于计划开工时间");
        }
        validateBomAndRouteForDraft(wo.getProductId(), dto.getBomId(), dto.getRouteId());

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        wo.setBomId(dto.getBomId());
        wo.setRouteId(dto.getRouteId());
        wo.setPlanQty(planQty);
        wo.setPlanStartTime(planStart);
        wo.setPlanEndTime(planEnd);
        wo.setRemark(trimToNull(dto.getRemark()));
        wo.setUpdateBy(operator);
        wo.setUpdateTime(now);
        workOrderMapper.updateDraft(wo);
        rebuildMaterials(wo, operator, now);
        rebuildProcesses(wo, operator, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long woId) {
        WorkOrder wo = workOrderMapper.selectByIdForUpdate(woId);
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() == null || wo.getWoStatus() != Constants.WO_STATUS_DRAFT) {
            throw new BusinessException("仅草稿状态的工单可删除");
        }
        if (workOrderMapper.countLinkedRefs(woId) > 0) {
            throw new BusinessException("工单已存在执行或质量记录，不能删除");
        }
        workOrderMaterialMapper.deleteByWoId(woId);
        workOrderProcessMapper.deleteByWoId(woId);
        workOrderMapper.deleteById(woId);
        if (workOrderMapper.countActiveByOrderId(wo.getOrderId(), null) == 0) {
            orderMapper.updateStatus(wo.getOrderId(), Constants.ORDER_STATUS_NEW,
                    SecurityUtils.getCurrentUsername(), LocalDateTime.now());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long woId) {
        WorkOrder wo = workOrderMapper.selectByIdForUpdate(woId);
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() == null || wo.getWoStatus() != Constants.WO_STATUS_DRAFT) {
            throw new BusinessException("仅草稿状态的工单可发布");
        }
        ProductionOrder order = orderMapper.selectByIdForUpdate(wo.getOrderId());
        if (order == null) {
            throw new BusinessException("来源订单不存在");
        }
        if (order.getOrderStatus() != null && order.getOrderStatus() == Constants.ORDER_STATUS_CANCELLED) {
            throw new BusinessException("来源订单已取消，不能发布工单");
        }
        if (workOrderMapper.countActiveByOrderId(order.getOrderId(), woId) > 0) {
            throw new BusinessException("该订单已有有效工单，不能重复发布");
        }
        if (order.getOrderStatus() != null && order.getOrderStatus() != Constants.ORDER_STATUS_NEW) {
            throw new BusinessException("来源订单当前状态不允许发布工单");
        }
        BasBom bom = bomMapper.selectById(wo.getBomId());
        if (bom == null || !wo.getProductId().equals(bom.getProductId())) {
            throw new BusinessException("工单 BOM 不存在或不属于该产品");
        }
        if (bom.getStatus() == null || bom.getStatus() != Constants.BOM_ENABLED) {
            throw new BusinessException("BOM 未启用，不能发布工单");
        }
        if (bomItemMapper.countByBomId(wo.getBomId()) == 0) {
            throw new BusinessException("BOM 明细为空，不能发布工单");
        }
        PrcRoute route = routeMapper.selectById(wo.getRouteId());
        if (route == null || !wo.getProductId().equals(route.getProductId())) {
            throw new BusinessException("工单工艺路线不存在或不属于该产品");
        }
        if (route.getStatus() == null || route.getStatus() != Constants.ROUTE_ENABLED) {
            throw new BusinessException("工艺路线未启用，不能发布工单");
        }
        if (routeProcessMapper.countByRouteId(wo.getRouteId()) == 0) {
            throw new BusinessException("工艺路线未配置工序，不能发布工单");
        }
        if (routeProcessMapper.countDisabledProcessByRouteId(wo.getRouteId()) > 0) {
            throw new BusinessException("工艺路线包含已停用工序，不能发布工单");
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        // 发布前按当前 BOM 重算需求并检查库存，缺料时整个事务回滚（草稿原需求仍保留）
        List<WorkOrderMaterial> materials = rebuildMaterials(wo, operator, now);
        List<String> shortages = new ArrayList<>();
        for (WorkOrderMaterial m : materials) {
            if (m.getShortageQty() != null && m.getShortageQty().compareTo(BigDecimal.ZERO) > 0) {
                BasMaterial material = materialMapper.selectById(m.getMaterialId());
                String name = material == null ? ("物料ID " + m.getMaterialId())
                        : (material.getMaterialCode() + " " + material.getMaterialName());
                String unit = material == null || material.getUnit() == null ? "" : material.getUnit();
                shortages.add(name + " 需求 " + plain(m.getRequiredQty())
                        + "，可用 " + plain(m.getRequiredQty().subtract(m.getShortageQty()))
                        + "，缺口 " + plain(m.getShortageQty()) + (unit.isEmpty() ? "" : " " + unit));
            }
        }
        if (!shortages.isEmpty()) {
            throw new BusinessException("原料库存不足，缺料清单：" + String.join("；", shortages));
        }
        for (WorkOrderMaterial m : materials) {
            inventoryService.allocateFifo(m.getMaterialId(), wo.getWoNo(), m.getRequiredQty(), operator);
        }
        workOrderMaterialMapper.updatePreparedByWoId(woId, operator, now);
        Long userId = currentUserId();
        int affected = workOrderMapper.updatePublish(woId, userId, now, operator, now);
        if (affected != 1) {
            throw new BusinessException("工单状态已变化，发布失败");
        }
        orderMapper.updateStatus(order.getOrderId(), Constants.ORDER_STATUS_WO_CREATED, operator, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long woId, Integer target) {
        if (target == null) {
            throw new BusinessException("目标状态不能为空");
        }
        WorkOrder wo = workOrderMapper.selectByIdForUpdate(woId);
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        int current = wo.getWoStatus() == null ? -1 : wo.getWoStatus();
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        if (current == Constants.WO_STATUS_PUBLISHED && target == Constants.WO_STATUS_PRODUCING) {
            // 允许手动开始生产（与首次派工开工/首次报工触发 effect 相同）
            workOrderMapper.updateStatus(woId, Constants.WO_STATUS_PRODUCING, operator, now);
            orderMapper.updateStatus(wo.getOrderId(), Constants.ORDER_STATUS_PRODUCING, operator, now);
            return;
        }
        if (current == Constants.WO_STATUS_PRODUCING && target == Constants.WO_STATUS_FINISHED) {
            List<WorkOrderProcess> processes = workOrderProcessMapper.selectEntitiesByWoId(woId);
            if (processes.isEmpty()) {
                throw new BusinessException("工单没有工序，不能完工确认");
            }
            for (WorkOrderProcess p : processes) {
                if (p.getStatus() == null || p.getStatus() != Constants.WOP_STATUS_DONE
                        || p.getFinishQty() == null || p.getFinishQty().compareTo(p.getPlanQty()) < 0) {
                    throw new BusinessException("尚有未完工工序，不能完工确认");
                }
            }
            WorkOrderProcess finalProcess = workOrderProcessMapper.selectFinalByWoId(woId);
            BigDecimal finished = finalProcess == null || finalProcess.getFinishQty() == null
                    ? BigDecimal.ZERO : finalProcess.getFinishQty();
            BigDecimal qualified = finalProcess == null || finalProcess.getGoodQty() == null
                    ? BigDecimal.ZERO : finalProcess.getGoodQty();
            workOrderMapper.updateProgress(woId, finished, qualified, operator, now);
            workOrderMapper.updateStatus(woId, Constants.WO_STATUS_FINISHED, operator, now);
            orderMapper.updateStatus(wo.getOrderId(), Constants.ORDER_STATUS_FINISHED, operator, now);
            return;
        }
        if (current == Constants.WO_STATUS_FINISHED && target == Constants.WO_STATUS_CLOSED) {
            if (workOrderMapper.countUnhandledDefects(woId) > 0) {
                throw new BusinessException("工单存在未处理残次品，不能关闭归档");
            }
            if (workOrderMapper.countUnclosedAbnormals(woId) > 0) {
                throw new BusinessException("工单存在未关闭异常工序，不能关闭归档");
            }
            workOrderMapper.updateStatus(woId, Constants.WO_STATUS_CLOSED, operator, now);
            return;
        }
        throw new BusinessException("不允许的工单状态转换：" + current + " → " + target);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startProcess(Long wopId, LocalDateTime eventTime) {
        WorkOrderProcess wop = workOrderProcessMapper.selectById(wopId);
        if (wop == null) {
            throw new BusinessException("工单工序不存在");
        }
        if (wop.getStatus() != null && wop.getStatus() == Constants.WOP_STATUS_DONE) {
            throw new BusinessException("该工序已完工，不能继续操作");
        }
        LocalDateTime time = eventTime == null ? LocalDateTime.now() : eventTime;
        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        workOrderProcessMapper.updateStart(wopId, time, operator, now);
        WorkOrder wo = workOrderMapper.selectById(wop.getWoId());
        if (wo == null) {
            throw new BusinessException("工单不存在");
        }
        if (wo.getWoStatus() != null && wo.getWoStatus() == Constants.WO_STATUS_PUBLISHED) {
            workOrderMapper.updateStatus(wo.getWoId(), Constants.WO_STATUS_PRODUCING, operator, now);
            orderMapper.updateStatus(wo.getOrderId(), Constants.ORDER_STATUS_PRODUCING, operator, now);
        }
    }

    @Override
    public void syncProgressFromFinalProcess(Long woId, String operator, LocalDateTime now) {
        WorkOrderProcess finalProcess = workOrderProcessMapper.selectFinalByWoId(woId);
        if (finalProcess == null) {
            workOrderMapper.updateProgress(woId, BigDecimal.ZERO, BigDecimal.ZERO, operator, now);
            return;
        }
        BigDecimal finished = finalProcess.getFinishQty() == null ? BigDecimal.ZERO : finalProcess.getFinishQty();
        BigDecimal qualified = finalProcess.getGoodQty() == null ? BigDecimal.ZERO : finalProcess.getGoodQty();
        workOrderMapper.updateProgress(woId, finished, qualified, operator, now);
    }

    /** 按当前 BOM 重建工单物料需求（返回新写入的列表；含当前可用库存与缺料标记） */
    private List<WorkOrderMaterial> rebuildMaterials(WorkOrder wo, String operator, LocalDateTime now) {
        workOrderMaterialMapper.deleteByWoId(wo.getWoId());
        List<BomItemVO> items = bomItemMapper.selectItemsByBomId(wo.getBomId());
        List<WorkOrderMaterial> list = new ArrayList<>();
        for (BomItemVO item : items) {
            BigDecimal lossRate = item.getLossRate() == null ? BigDecimal.ZERO : item.getLossRate();
            BigDecimal required = wo.getPlanQty()
                    .multiply(item.getQtyPer() == null ? BigDecimal.ZERO : item.getQtyPer())
                    .multiply(BigDecimal.ONE.add(lossRate.divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP)))
                    .setScale(4, RoundingMode.HALF_UP);
            BigDecimal available = inventoryService.getAvailableQty(item.getMaterialId());
            BigDecimal shortage = required.subtract(available);
            if (shortage.compareTo(BigDecimal.ZERO) < 0) {
                shortage = BigDecimal.ZERO;
            }
            shortage = shortage.setScale(4, RoundingMode.HALF_UP);
            WorkOrderMaterial wm = new WorkOrderMaterial();
            wm.setWoId(wo.getWoId());
            wm.setMaterialId(item.getMaterialId());
            wm.setRequiredQty(required);
            wm.setAllocatedQty(BigDecimal.ZERO);
            wm.setShortageQty(shortage);
            wm.setStatus(shortage.compareTo(BigDecimal.ZERO) > 0 ? Constants.WOM_STATUS_SHORTAGE : Constants.WOM_STATUS_PENDING);
            wm.setCreateBy(operator);
            wm.setCreateTime(now);
            wm.setUpdateBy(operator);
            wm.setUpdateTime(now);
            list.add(wm);
        }
        if (!list.isEmpty()) {
            workOrderMaterialMapper.insertBatch(list);
        }
        return list;
    }

    /** 按当前工艺路线重建工单工序 */
    private void rebuildProcesses(WorkOrder wo, String operator, LocalDateTime now) {
        workOrderProcessMapper.deleteByWoId(wo.getWoId());
        RouteProcessQueryDTO query = new RouteProcessQueryDTO();
        query.setRouteId(wo.getRouteId());
        List<RouteProcessVO> routeProcesses = routeProcessMapper.selectRouteProcessList(query);
        List<WorkOrderProcess> list = new ArrayList<>();
        int seq = 0;
        for (RouteProcessVO rp : routeProcesses) {
            seq++;
            WorkOrderProcess p = new WorkOrderProcess();
            p.setWoId(wo.getWoId());
            p.setProcessId(rp.getProcessId());
            p.setSeqNo(rp.getSeqNo() == null ? seq : rp.getSeqNo());
            p.setPlanQty(wo.getPlanQty());
            p.setFinishQty(BigDecimal.ZERO);
            p.setGoodQty(BigDecimal.ZERO);
            p.setDefectQty(BigDecimal.ZERO);
            p.setStatus(Constants.WOP_STATUS_NOT_STARTED);
            p.setCreateBy(operator);
            p.setCreateTime(now);
            p.setUpdateBy(operator);
            p.setUpdateTime(now);
            list.add(p);
        }
        if (!list.isEmpty()) {
            workOrderProcessMapper.insertBatch(list);
        }
    }

    private void validateBomAndRouteForDraft(Long productId, Long bomId, Long routeId) {
        BasBom bom = bomMapper.selectById(bomId);
        if (bom == null) {
            throw new BusinessException("BOM 不存在");
        }
        if (!productId.equals(bom.getProductId())) {
            throw new BusinessException("所选 BOM 不属于订单产品");
        }
        if (bomItemMapper.countByBomId(bomId) == 0) {
            throw new BusinessException("所选 BOM 尚未配置明细");
        }
        PrcRoute route = routeMapper.selectById(routeId);
        if (route == null) {
            throw new BusinessException("工艺路线不存在");
        }
        if (!productId.equals(route.getProductId())) {
            throw new BusinessException("所选工艺路线不属于订单产品");
        }
        if (routeProcessMapper.countByRouteId(routeId) == 0) {
            throw new BusinessException("所选工艺路线尚未配置工序");
        }
    }

    private String generateWoNo(LocalDate day) {
        String prefix = "WO" + DAY_FORMATTER.format(day);
        String max = workOrderMapper.selectMaxWoNoByPrefix(prefix);
        int seq = 1;
        if (max != null && max.length() > prefix.length()) {
            try {
                seq = Integer.parseInt(max.substring(prefix.length())) + 1;
            } catch (NumberFormatException ignored) {
                seq = 1;
            }
        }
        return prefix + String.format("%03d", seq);
    }

    private Long currentUserId() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserId() == null) {
            throw new BusinessException("未获取到当前登录用户");
        }
        return loginUser.getUserId();
    }

    private LocalDateTime parseDateTime(String text, String label) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessException(label + "不能为空");
        }
        String s = text.trim().replace('T', ' ');
        if (s.length() == 10) {
            s = s + " 00:00:00";
        } else if (s.length() == 16) {
            s = s + ":00";
        }
        try {
            return DateUtils.parseDateTime(s);
        } catch (DateTimeParseException e) {
            throw new BusinessException(label + "格式不正确，应为 yyyy-MM-dd HH:mm");
        }
    }

    private BigDecimal normalizeQty(BigDecimal qty) {
        if (qty == null || qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("计划数量必须大于 0");
        }
        return qty.setScale(4, RoundingMode.HALF_UP);
    }

    private static String plain(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
