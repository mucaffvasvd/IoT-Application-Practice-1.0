package com.aquames.module.collection.dto;

import com.aquames.common.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 采集记录分页查询参数。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CollectRecordQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 工位编码或名称关键字 */
    private String stationKeyword;
    /** 设备编码或名称关键字 */
    private String equipmentKeyword;
    /** 采集类型：1 卡号 / 2 重量 / 3 盘数 */
    private Integer collectType;
    /** 数据来源：1 Modbus 轮询 / 2 CSV 回放 / 3 手工补录 */
    private Integer source;
    /** 记录状态：0 正常 / 1 解析失败 / 2 已作废 */
    private Integer status;
    /** 采集日期区间，格式 yyyy-MM-dd */
    private String startDate;
    private String endDate;
}
