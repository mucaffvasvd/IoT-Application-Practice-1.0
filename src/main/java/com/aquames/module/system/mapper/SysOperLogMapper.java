package com.aquames.module.system.mapper;

import com.aquames.module.system.dto.LogQueryDTO;
import com.aquames.module.system.entity.SysOperLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 操作日志表 sys_oper_log 数据访问。
 */
@Mapper
public interface SysOperLogMapper {

    List<SysOperLog> selectLogList(LogQueryDTO query);

    SysOperLog selectLogById(@Param("operId") Long operId);

    int insertLog(SysOperLog log);
}
