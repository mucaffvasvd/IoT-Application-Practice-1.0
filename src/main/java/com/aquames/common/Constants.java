package com.aquames.common;

/**
 * 全局常量。状态取值与《设计规格说明书》第 3.4 节字段说明保持一致。
 */
public final class Constants {

    private Constants() {
    }

    /** 会话中保存当前登录用户的键 */
    public static final String SESSION_USER = "aquames_login_user";
    /** 会话中保存当前登录用户菜单树的键 */
    public static final String SESSION_MENUS = "aquames_login_menus";

    /* ---------------- 公共状态（sys_user / sys_role / sys_dict_* / sys_menu） ---------------- */
    public static final int STATUS_NORMAL = 0;
    public static final int STATUS_DISABLED = 1;

    /** 超级管理员角色标识 */
    public static final String ROLE_KEY_ADMIN = "admin";
    /** 内置管理员账号 ID（初始化脚本固定为 1，禁止停用/删除/改角色） */
    public static final long ADMIN_USER_ID = 1L;
    /** 全部权限通配标识 */
    public static final String PERM_ALL = "*:*:*";

    /* ---------------- 操作日志业务类型 sys_oper_log.business_type ---------------- */
    public static final int LOG_BIZ_OTHER = 0;
    public static final int LOG_BIZ_ADD = 1;
    public static final int LOG_BIZ_UPDATE = 2;
    public static final int LOG_BIZ_DELETE = 3;
    public static final int LOG_BIZ_AUTH = 4;
    public static final int LOG_BIZ_OUT = 5;

    /** 操作日志状态：0 成功 / 1 失败 */
    public static final int LOG_STATUS_SUCCESS = 0;
    public static final int LOG_STATUS_FAIL = 1;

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

    /* ---------------- 保养计划状态 eqm_maintenance_plan.status ---------------- */
    public static final int PLAN_STATUS_DISABLED = 0;
    public static final int PLAN_STATUS_ENABLED = 1;
    public static final int PLAN_STATUS_DUE = 2;

    /* ---------------- 采集类型 col_record.collect_type ---------------- */
    public static final int COLLECT_TYPE_CARD = 1;
    public static final int COLLECT_TYPE_WEIGHT = 2;
    public static final int COLLECT_TYPE_COUNT = 3;

    /* ---------------- 数据来源 col_record.source ---------------- */
    public static final int COLLECT_SOURCE_MODBUS = 1;
    public static final int COLLECT_SOURCE_CSV = 2;
    public static final int COLLECT_SOURCE_MANUAL = 3;

    /* ---------------- 记录状态 col_record.status ---------------- */
    public static final int COLLECT_STATUS_NORMAL = 0;
    public static final int COLLECT_STATUS_PARSE_FAIL = 1;
    public static final int COLLECT_STATUS_VOID = 2;

    /* ---------------- 基础资料状态 ---------------- */
    /** 物料状态：0 停用 / 1 启用 */
    public static final int MATERIAL_DISABLED = 0;
    public static final int MATERIAL_ENABLED = 1;
    /** 物料类型：1 成品 / 2 半成品 / 3 原料 / 4 包材 */
    public static final int MATERIAL_TYPE_FINISHED = 1;
    /** BOM 状态：0 草稿 / 1 启用 / 2 停用 */
    public static final int BOM_DRAFT = 0;
    public static final int BOM_ENABLED = 1;
    public static final int BOM_DISABLED = 2;
    /** 员工在职状态：0 在职 / 1 离职 */
    public static final int EMP_ON_JOB = 0;
    public static final int EMP_LEFT = 1;
    /** 组织类型：1 企业 / 2 工厂 / 3 车间 / 4 产线 / 5 工站 / 6 工位 */
    public static final int ORG_TYPE_ENTERPRISE = 1;
    public static final int ORG_TYPE_STATION = 5;
    public static final int ORG_TYPE_WORKSTATION = 6;

    /* ---------------- 工艺管理（prc_process / prc_route / prc_process_station） ---------------- */
    /** 工序状态：0 停用 / 1 启用 */
    public static final int PROCESS_DISABLED = 0;
    public static final int PROCESS_ENABLED = 1;
    /** 工艺路线状态：0 草稿 / 1 启用 / 2 停用 */
    public static final int ROUTE_DRAFT = 0;
    public static final int ROUTE_ENABLED = 1;
    public static final int ROUTE_DISABLED = 2;
    /** 工序工站采集方式：0 人工录入 / 1 刷卡 / 2 称重 / 3 计数 */
    public static final int COLLECT_MODE_MANUAL = 0;
    public static final int COLLECT_MODE_CARD = 1;
    public static final int COLLECT_MODE_WEIGHT = 2;
    public static final int COLLECT_MODE_COUNT = 3;

    /* ---------------- 生产管理（prod_order / prod_work_order / prod_dispatch / prod_attendance / prod_report） ---------------- */
    /** 订单来源：1 手工 / 2 CSV-JSON 导入 / 3 初始化 */
    public static final int ORDER_SOURCE_MANUAL = 1;
    public static final int ORDER_SOURCE_IMPORT = 2;
    public static final int ORDER_SOURCE_INIT = 3;
    /** 工单物料备料状态：0 待备料 / 1 已备料 / 2 缺料 */
    public static final int WOM_STATUS_PENDING = 0;
    public static final int WOM_STATUS_PREPARED = 1;
    public static final int WOM_STATUS_SHORTAGE = 2;
    /** 派工状态：0 待接单 / 1 进行中 / 2 已完成 / 3 已取消 */
    public static final int DISPATCH_PENDING = 0;
    public static final int DISPATCH_RUNNING = 1;
    public static final int DISPATCH_DONE = 2;
    public static final int DISPATCH_CANCELLED = 3;
    /** 上岗记录状态：0 在岗 / 1 已下岗 / 2 异常 */
    public static final int ATTENDANCE_ON = 0;
    public static final int ATTENDANCE_OFF = 1;
    public static final int ATTENDANCE_ABNORMAL = 2;
    /** 上岗记录来源：1 刷卡 / 2 手工 / 3 采集 */
    public static final int ATTENDANCE_SOURCE_CARD = 1;
    public static final int ATTENDANCE_SOURCE_MANUAL = 2;
    public static final int ATTENDANCE_SOURCE_COLLECT = 3;
    /** 报工来源：1 手工 / 2 采集 / 3 补录 */
    public static final int REPORT_SOURCE_MANUAL = 1;
    public static final int REPORT_SOURCE_COLLECT = 2;
    public static final int REPORT_SOURCE_BACKFILL = 3;

    /* ---------------- 质量管理（qms_defect / qms_violation / qms_abnormal_process） ---------------- */
    /** 残次品处理状态：0 待处理 / 1 已处理 / 2 已报废 */
    public static final int DEFECT_STATUS_PENDING = 0;
    public static final int DEFECT_STATUS_HANDLED = 1;
    public static final int DEFECT_STATUS_SCRAPPED = 2;
    /** 违规记录状态：0 待处理 / 1 已处理 */
    public static final int VIOLATION_STATUS_PENDING = 0;
    public static final int VIOLATION_STATUS_HANDLED = 1;
    /** 异常工序处理状态：0 待处理 / 1 处理中 / 2 已关闭 */
    public static final int ABNORMAL_STATUS_PENDING = 0;
    public static final int ABNORMAL_STATUS_HANDLING = 1;
    public static final int ABNORMAL_STATUS_CLOSED = 2;
}