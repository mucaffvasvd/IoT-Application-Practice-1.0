package com.aquames.module.statistics.mapper;

import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公开追溯页专用查询（仅返回可公开的工位/设备配置，不查询人员与客户信息）。
 */
@Mapper
public interface PublicTraceMapper {

    List<ProcessEquipmentRow> selectProcessEquipment(@Param("woId") Long woId);

    @Data
    class ProcessEquipmentRow {
        private Integer seqNo;
        private String processName;
        private String stationName;
        private String equipmentCode;
        private String equipmentName;
    }
}
