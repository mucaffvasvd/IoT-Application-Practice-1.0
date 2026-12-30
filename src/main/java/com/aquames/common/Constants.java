package com.aquames.common;

/**
 * 全局常量。状态取值与《设计规格说明书》第 3.4 节字段说明保持一致。
 */
public final class Constants {

    private Constants() {
    }

    /** 会话中保存当前登录用户的键 */
    public static final String SESSION_USER = "aquames_login_user";

    /* ---------------- 工单状态 prod_work_order.wo_status ---------------- */
    public static final int WO_STATUS_DRAFT = 0;
    public static final int WO_STATUS_PUBLISHED = 1;
    public static final int WO_STATUS_PRODUCING = 2;
    public static final int WO_STATUS_FINISHED = 3;
    public static final int WO_STATUS_CLOSED = 4;

    /* ---------------- 订单状态 prod_order.order_status ---------------- */
    public static final int ORDER_STATUS_NEW = 0;
    public static final int ORDER_STATUS_WO_CREATED = 1;
    public static final int ORDER_STATUS_PRODUCING = 2;
    public static final int ORDER_STATUS_FINISHED = 3;
    public static final int ORDER_STATUS_CANCELLED = 4;

    /* ---------------- 库存流水业务类型 inv_transaction.biz_type ---------------- */
    public static final int BIZ_TYPE_IN = 1;
    public static final int BIZ_TYPE_OUT = 2;
    public static final int BIZ_TYPE_RETURN = 3;
    public static final int BIZ_TYPE_ADJUST = 4;

    /* ---------------- 批次状态 inv_batch.status ---------------- */
    public static final int BATCH_PENDING = 0;
    public static final int BATCH_QUALIFIED = 1;
    public static final int BATCH_FROZEN = 2;
    public static final int BATCH_EXPIRED = 3;

    /* ---------------- 工单工序状态 prod_wo_process.status ---------------- */
    public static final int WOP_STATUS_NOT_STARTED = 0;
    public static final int WOP_STATUS_RUNNING = 1;
    public static final int WOP_STATUS_DONE = 2;

    /* ---------------- 故障单状态 eqm_fault_report.status ---------------- */
    public static final int FAULT_STATUS_PENDING = 0;
    public static final int FAULT_STATUS_DISPATCHED = 1;
    public static final int FAULT_STATUS_REPAIRING = 2;
    public static final int FAULT_STATUS_FINISHED = 3;
    public static final int FAULT_STATUS_CLOSED = 4;

    /* ---------------- 派工维修单状态 eqm_repair_order.status ---------------- */
    public static final int REPAIR_STATUS_DISPATCHED = 0;
    public static final int REPAIR_STATUS_REPAIRING = 1;
    public static final int REPAIR_STATUS_FINISHED = 2;
    public static final int REPAIR_STATUS_CLOSED = 3;

    /* ---------------- 设备状态 eqm_equipment.status ---------------- */
    public static final int EQUIP_STATUS_NORMAL = 0;
    public static final int EQUIP_STATUS_REPAIRING = 1;
    public static final int EQUIP_STATUS_MAINTAINING = 2;
    public static final int EQUIP_STATUS_DISABLED = 3;
    public static final int EQUIP_STATUS_SCRAPPED = 4;

    /* ---------------- 采集类型 col_record.collect_type ---------------- */
    public static final int COLLECT_TYPE_CARD = 1;
    public static final int COLLECT_TYPE_WEIGHT = 2;
    public static final int COLLECT_TYPE_COUNT = 3;
}