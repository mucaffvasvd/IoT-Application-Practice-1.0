package com.aquames.module.collection.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV 回放结果。
 */
@Data
public class CollectReplayResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 数据总行数 */
    private int total;
    /** 成功入库条数（= normalCount + parseFailCount） */
    private int successCount;
    /** 正常记录条数（status=0） */
    private int normalCount;
    /** 解析失败但仍入库条数（status=1） */
    private int parseFailCount;
    /** 校验失败跳过条数 */
    private int failCount;
    private List<String> errors = new ArrayList<>();
}
