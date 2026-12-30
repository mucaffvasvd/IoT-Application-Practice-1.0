package com.aquames.module.system.service.impl;

import com.aquames.common.BusinessException;
import com.aquames.common.DateUtils;
import com.aquames.common.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.aquames.module.system.dto.LogQueryDTO;
import com.aquames.module.system.entity.SysOperLog;
import com.aquames.module.system.mapper.SysOperLogMapper;
import com.aquames.module.system.service.OperLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志服务实现。
 */
@Service
public class OperLogServiceImpl implements OperLogService {

    /** 单次导出最大条数 */
    private static final int EXPORT_LIMIT = 5000;

    private final SysOperLogMapper operLogMapper;

    public OperLogServiceImpl(SysOperLogMapper operLogMapper) {
        this.operLogMapper = operLogMapper;
    }

    @Override
    public PageResult<SysOperLog> pageLogs(LogQueryDTO query) {
        resolveDateRange(query);
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<SysOperLog> list = operLogMapper.selectLogList(query);
        PageInfo<SysOperLog> page = new PageInfo<>(list);
        return PageResult.of(page.getTotal(), page.getPageNum(), page.getPageSize(), page.getList());
    }

    @Override
    public List<SysOperLog> listForExport(LogQueryDTO query) {
        resolveDateRange(query);
        List<SysOperLog> list = operLogMapper.selectLogList(query);
        if (list.size() <= EXPORT_LIMIT) {
            return list;
        }
        return new ArrayList<>(list.subList(0, EXPORT_LIMIT));
    }

    @Override
    public void record(SysOperLog log) {
        if (log == null) {
            return;
        }
        if (log.getTitle() == null || log.getTitle().trim().isEmpty()) {
            log.setTitle("系统操作");
        }
        if (log.getBusinessType() == null) {
            log.setBusinessType(0);
        }
        if (log.getStatus() == null) {
            log.setStatus(0);
        }
        if (log.getCostTime() == null) {
            log.setCostTime(0L);
        }
        if (log.getOperTime() == null) {
            log.setOperTime(LocalDateTime.now());
        }
        if (log.getCreateTime() == null) {
            log.setCreateTime(log.getOperTime());
        }
        if (log.getCreateBy() == null) {
            log.setCreateBy(log.getOperName());
        }
        operLogMapper.insertLog(log);
    }

    private void resolveDateRange(LogQueryDTO query) {
        query.setStartTime(null);
        query.setEndTime(null);
        try {
            if (query.getStartDate() != null && !query.getStartDate().trim().isEmpty()) {
                query.setStartTime(DateUtils.startOfDay(query.getStartDate().trim()));
            }
            if (query.getEndDate() != null && !query.getEndDate().trim().isEmpty()) {
                query.setEndTime(DateUtils.endOfDay(query.getEndDate().trim()));
            }
        } catch (Exception e) {
            throw new BusinessException("日期格式不正确，应为 yyyy-MM-dd");
        }
        if (query.getStartTime() != null && query.getEndTime() != null
                && query.getStartTime().isAfter(query.getEndTime())) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
    }
}
