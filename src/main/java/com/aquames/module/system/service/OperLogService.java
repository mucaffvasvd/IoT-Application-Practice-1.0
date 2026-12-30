package com.aquames.module.system.service;

import com.aquames.common.PageResult;
import com.aquames.module.system.dto.LogQueryDTO;
import com.aquames.module.system.entity.SysOperLog;

import java.util.List;

/**
 * 操作日志服务。
 */
public interface OperLogService {

    PageResult<SysOperLog> pageLogs(LogQueryDTO query);

    /** 导出查询（最多 5000 条） */
    List<SysOperLog> listForExport(LogQueryDTO query);

    void record(SysOperLog log);
}
