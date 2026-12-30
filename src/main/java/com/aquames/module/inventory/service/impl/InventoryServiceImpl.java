package com.aquames.module.inventory.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.Constants;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.aquames.framework.security.LoginUser;
import com.aquames.framework.security.SecurityUtils;
import com.aquames.module.base.entity.BasEmployee;
import com.aquames.module.base.entity.BasMaterial;
import com.aquames.module.base.mapper.EmployeeMapper;
import com.aquames.module.base.mapper.MaterialMapper;
import com.aquames.module.inventory.dto.BatchAdjustDTO;
import com.aquames.module.inventory.dto.BatchCreateDTO;
import com.aquames.module.inventory.dto.BatchQueryDTO;
import com.aquames.module.inventory.dto.TransactionQueryDTO;
import com.aquames.module.inventory.entity.InvBatch;
import com.aquames.module.inventory.entity.InvTransaction;
import com.aquames.module.inventory.mapper.InvBatchMapper;
import com.aquames.module.inventory.mapper.InvTransactionMapper;
import com.aquames.module.inventory.service.InventoryService;
import com.aquames.module.inventory.vo.InvBatchVO;
import com.aquames.module.inventory.vo.InvTransactionVO;
import com.aquames.module.system.entity.SysUser;
import com.aquames.module.system.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 库存批次与库存流水服务实现。
 * <p>入库登记生成批次号 B&lt;yyyyMMdd&gt;-NNN 与流水号 T&lt;yyyyMMdd&gt;NNN；
 * 库存调整在可用数量变化时写入库存调整流水（biz_type=4）。</p>
 */
@Service
public class InventoryServiceImpl implements InventoryService {

    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final InvBatchMapper batchMapper;
    private final InvTransactionMapper transactionMapper;
    private final MaterialMapper materialMapper;
    private final EmployeeMapper employeeMapper;
    private final SysUserMapper sysUserMapper;

    public InventoryServiceImpl(InvBatchMapper batchMapper, InvTransactionMapper transactionMapper,
                                MaterialMapper materialMapper, EmployeeMapper employeeMapper,
                                SysUserMapper sysUserMapper) {
        this.batchMapper = batchMapper;
        this.transactionMapper = transactionMapper;
        this.materialMapper = materialMapper;
        this.employeeMapper = employeeMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public PageResult<InvBatchVO> pageBatches(BatchQueryDTO query) {
        query.setKeyword(trimToNull(query.getKeyword()));
        query.setBatchNo(trimToNull(query.getBatchNo()));
        query.setWarehouse(trimToNull(query.getWarehouse()));
        query.setStartDate(normalizeDate(query.getStartDate()));
        query.setEndDate(normalizeDate(query.getEndDate()));
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<InvBatchVO> list = batchMapper.selectBatchList(query);
        PageInfo<InvBatchVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public InvBatchVO getBatch(Long batchId) {
        InvBatchVO vo = batchMapper.selectBatchVoById(batchId);
        if (vo == null) {
            throw new BusinessException("库存批次不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createInbound(BatchCreateDTO dto) {
        BasMaterial material = materialMapper.selectById(dto.getMaterialId());
        if (material == null) {
            throw new BusinessException("物料不存在");
        }
        if (material.getStatus() == null || material.getStatus() != Constants.MATERIAL_ENABLED) {
            throw new BusinessException("物料「" + material.getMaterialName() + "」已停用，不能入库");
        }
        BigDecimal qtyIn = dto.getQtyIn();
        if (qtyIn == null || qtyIn.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("入库数量必须大于 0");
        }
        LocalDateTime inTime = parseInTime(dto.getInTime());
        if (dto.getExpiryDate() != null && dto.getExpiryDate().isBefore(inTime.toLocalDate())) {
            throw new BusinessException("到期日不能早于入库日期");
        }
        String warehouse = dto.getWarehouse().trim();

        String batchNo = trimToNull(dto.getBatchNo());
        if (batchNo != null) {
            if (batchNo.length() > 24) {
                throw new BusinessException("批次号长度不能超过 24 个字符");
            }
            if (batchMapper.countByBatchNo(batchNo) > 0) {
                throw new BusinessException("批次号已存在");
            }
        } else {
            batchNo = nextBatchNo(inTime.toLocalDate());
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        int status = dto.getStatus() == null ? Constants.BATCH_QUALIFIED : dto.getStatus();

        InvBatch batch = new InvBatch();
        batch.setBatchNo(batchNo);
        batch.setMaterialId(dto.getMaterialId());
        batch.setWarehouse(warehouse);
        batch.setQtyIn(qtyIn);
        batch.setQtyAvailable(qtyIn);
        batch.setInTime(inTime);
        batch.setExpiryDate(dto.getExpiryDate());
        batch.setStatus(status);
        batch.setSupplier(trimToNull(dto.getSupplier()));
        batch.setRemark(trimToNull(dto.getRemark()));
        batch.setCreateBy(operator);
        batch.setCreateTime(now);
        batch.setUpdateBy(operator);
        batch.setUpdateTime(now);
        try {
            batchMapper.insert(batch);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("批次号已存在，请重新提交");
        }

        InvTransaction trans = new InvTransaction();
        trans.setTransNo(nextTransNo(inTime.toLocalDate()));
        trans.setBatchId(batch.getBatchId());
        trans.setMaterialId(dto.getMaterialId());
        trans.setBizType(Constants.BIZ_TYPE_IN);
        trans.setBizNo("IN-" + batchNo);
        trans.setQtyChange(qtyIn);
        trans.setQtyBalance(qtyIn);
        trans.setTransTime(inTime);
        trans.setOperatorId(resolveOperatorId());
        trans.setRemark(trimToNull(dto.getRemark()) == null ? "采购入库登记" : dto.getRemark().trim());
        trans.setCreateBy(operator);
        trans.setCreateTime(now);
        trans.setUpdateBy(operator);
        trans.setUpdateTime(now);
        try {
            transactionMapper.insert(trans);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("流水号生成冲突，请重新提交");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustBatch(BatchAdjustDTO dto) {
        InvBatch batch = batchMapper.selectById(dto.getBatchId());
        if (batch == null) {
            throw new BusinessException("库存批次不存在");
        }
        BigDecimal newQty = dto.getQtyAvailable();
        if (newQty == null || newQty.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("可用数量不能为负数");
        }
        if (newQty.compareTo(batch.getQtyIn()) > 0) {
            throw new BusinessException("可用数量不能超过入库数量（"
                    + batch.getQtyIn().stripTrailingZeros().toPlainString() + "）");
        }
        int newStatus = dto.getStatus();
        BigDecimal oldQty = batch.getQtyAvailable() == null ? BigDecimal.ZERO : batch.getQtyAvailable();
        BigDecimal delta = newQty.subtract(oldQty);
        boolean statusChanged = batch.getStatus() == null || !batch.getStatus().equals(newStatus);
        if (delta.compareTo(BigDecimal.ZERO) == 0 && !statusChanged) {
            throw new BusinessException("可用数量与批次状态均未变化，无需调整");
        }

        LocalDateTime now = LocalDateTime.now();
        String operator = SecurityUtils.getCurrentUsername();
        batch.setQtyAvailable(newQty);
        batch.setStatus(newStatus);
        batch.setUpdateBy(operator);
        batch.setUpdateTime(now);
        batchMapper.update(batch);

        if (delta.compareTo(BigDecimal.ZERO) != 0) {
            String remark = trimToNull(dto.getRemark());
            String bizNo = "ADJ-" + batch.getBatchNo();
            if (bizNo.length() > 32) {
                bizNo = bizNo.substring(0, 32);
            }
            InvTransaction trans = new InvTransaction();
            trans.setTransNo(nextTransNo(now.toLocalDate()));
            trans.setBatchId(batch.getBatchId());
            trans.setMaterialId(batch.getMaterialId());
            trans.setBizType(Constants.BIZ_TYPE_ADJUST);
            trans.setBizNo(bizNo);
            trans.setQtyChange(delta);
            trans.setQtyBalance(newQty);
            trans.setTransTime(now);
            trans.setOperatorId(resolveOperatorId());
            trans.setRemark(remark == null ? "库存调整" : remark);
            trans.setCreateBy(operator);
            trans.setCreateTime(now);
            trans.setUpdateBy(operator);
            trans.setUpdateTime(now);
            try {
                transactionMapper.insert(trans);
            } catch (DuplicateKeyException e) {
                throw new BusinessException("流水号生成冲突，请重新提交");
            }
        }
    }

    @Override
    public PageResult<InvTransactionVO> pageTransactions(TransactionQueryDTO query) {
        normalizeTransactionQuery(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<InvTransactionVO> list = transactionMapper.selectTransactionList(query);
        PageInfo<InvTransactionVO> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public List<InvTransactionVO> listTransactionsForExport(TransactionQueryDTO query) {
        normalizeTransactionQuery(query);
        return transactionMapper.selectTransactionExportList(query);
    }

    @Override
    public BigDecimal getAvailableQty(Long materialId) {
        BigDecimal total = batchMapper.sumAvailable(materialId);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void allocateFifo(Long materialId, String bizNo, BigDecimal requiredQty, String operatorName) {
        if (requiredQty == null || requiredQty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = trimToNull(operatorName) == null ? "system" : operatorName.trim();
        Long operatorId = resolveOperatorId();
        BigDecimal remaining = requiredQty;
        List<InvBatch> batches = batchMapper.selectAvailableFifoForUpdate(materialId);
        for (InvBatch batch : batches) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal available = batch.getQtyAvailable() == null ? BigDecimal.ZERO : batch.getQtyAvailable();
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal take = available.min(remaining);
            int affected = batchMapper.deductAvailable(batch.getBatchId(), take, operator, now);
            if (affected != 1) {
                throw new BusinessException("库存批次「" + batch.getBatchNo() + "」可用数量已变化，请重试");
            }
            BigDecimal balance = available.subtract(take);
            InvTransaction trans = new InvTransaction();
            trans.setTransNo(nextTransNo(now.toLocalDate()));
            trans.setBatchId(batch.getBatchId());
            trans.setMaterialId(materialId);
            trans.setBizType(Constants.BIZ_TYPE_OUT);
            trans.setBizNo(bizNo);
            trans.setQtyChange(take.negate());
            trans.setQtyBalance(balance);
            trans.setTransTime(now);
            trans.setOperatorId(operatorId);
            trans.setRemark("工单发布备料出库");
            trans.setCreateBy(operator);
            trans.setCreateTime(now);
            trans.setUpdateBy(operator);
            trans.setUpdateTime(now);
            try {
                transactionMapper.insert(trans);
            } catch (DuplicateKeyException e) {
                throw new BusinessException("流水号生成冲突，请重新提交");
            }
            remaining = remaining.subtract(take);
        }
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("物料库存不足，FIFO 备料失败");
        }
    }

    private void normalizeTransactionQuery(TransactionQueryDTO query) {
        query.setTransNo(trimToNull(query.getTransNo()));
        query.setBizNo(trimToNull(query.getBizNo()));
        query.setKeyword(trimToNull(query.getKeyword()));
        query.setBatchNo(trimToNull(query.getBatchNo()));
        query.setStartDate(normalizeDate(query.getStartDate()));
        query.setEndDate(normalizeDate(query.getEndDate()));
    }

    /** 生成批次号：B + yyyyMMdd + "-" + 3 位当日流水 */
    private String nextBatchNo(LocalDate day) {
        String prefix = "B" + DAY_FORMATTER.format(day) + "-";
        String max = batchMapper.selectMaxBatchNoByPrefix(prefix);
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

    /** 生成流水号：T + yyyyMMdd + 3 位当日流水 */
    private String nextTransNo(LocalDate day) {
        String prefix = "T" + DAY_FORMATTER.format(day);
        String max = transactionMapper.selectMaxTransNoByPrefix(prefix);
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

    /** 当前登录账号通过 sys_user.emp_no 关联 bas_employee 得到操作人ID，无匹配时为 null */
    private Long resolveOperatorId() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getUserName() == null) {
            return null;
        }
        SysUser user = sysUserMapper.selectByUserName(loginUser.getUserName());
        if (user == null || user.getEmpNo() == null || user.getEmpNo().trim().isEmpty()) {
            return null;
        }
        BasEmployee employee = employeeMapper.selectByEmpNo(user.getEmpNo().trim());
        return employee == null ? null : employee.getEmpId();
    }

    private LocalDateTime parseInTime(String text) {
        if (text == null || text.trim().isEmpty()) {
            return LocalDateTime.now();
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
            throw new BusinessException("入库时间格式不正确，应为 yyyy-MM-dd HH:mm");
        }
    }

    private String normalizeDate(String text) {
        String s = trimToNull(text);
        if (s == null) {
            return null;
        }
        try {
            return DateUtils.format(DateUtils.parseDate(s));
        } catch (DateTimeParseException e) {
            throw new BusinessException("日期格式不正确，应为 yyyy-MM-dd");
        }
    }

    private static String trimToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}