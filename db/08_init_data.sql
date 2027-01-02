-- ============================================================
-- AquaMES 数据库脚本 08_init_data.sql
-- 内容：初始化演示数据（账号/角色/菜单/字典/六级组织/员工/物料/BOM/工序/路线/设备/
--       库存批次与流水/模拟订单/工单/派工/上岗/报工/质量/设备保养/采集记录等）
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 与 2026-12-30 已拍板口径
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 初始账号（密码均为 123456，BCrypt 存储）：
--   admin 系统管理员 / planner 生产计划员 / warehouse 仓储管理员 / process 工艺数据员
--   operator 车间操作员 / qc 质检员 / repair 设备维修员
-- 演示数据要点：
--   · 工单 WO20261220001 已完工、WO20261228001 生产中，报工/残次/派工数据可直接出统计视图图表
--   · 库存批次 B20261201-001 / B20261210-001 / B20261219-001 为同物料不同 in_time，可演示 FIFO 扣减
--   · 订单 PO2026123001（300 袋）库存充足；PO2026123002（800 袋）发布时缺料，可演示拒发与缺料清单
--   · 故障单 FR20261230001 为待派工状态，可演示改派；保养计划 3 已到期可演示执行保养
-- 注意：脚本先清空 36 张表再写入，可重复执行以恢复初始状态
-- ============================================================
USE aquames;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 清空数据（结构保持不变）
TRUNCATE TABLE `bas_organization`;
TRUNCATE TABLE `sys_role`;
TRUNCATE TABLE `sys_menu`;
TRUNCATE TABLE `sys_user`;
TRUNCATE TABLE `sys_user_role`;
TRUNCATE TABLE `sys_role_menu`;
TRUNCATE TABLE `sys_dict_type`;
TRUNCATE TABLE `sys_dict_data`;
TRUNCATE TABLE `bas_employee`;
TRUNCATE TABLE `bas_employee_station`;
TRUNCATE TABLE `bas_material`;
TRUNCATE TABLE `bas_bom`;
TRUNCATE TABLE `bas_bom_item`;
TRUNCATE TABLE `prc_process`;
TRUNCATE TABLE `prc_route`;
TRUNCATE TABLE `prc_route_process`;
TRUNCATE TABLE `eqm_equipment`;
TRUNCATE TABLE `prc_process_station`;
TRUNCATE TABLE `inv_batch`;
TRUNCATE TABLE `inv_transaction`;
TRUNCATE TABLE `prod_order`;
TRUNCATE TABLE `prod_work_order`;
TRUNCATE TABLE `prod_wo_material`;
TRUNCATE TABLE `prod_wo_process`;
TRUNCATE TABLE `prod_dispatch`;
TRUNCATE TABLE `prod_attendance`;
TRUNCATE TABLE `prod_report`;
TRUNCATE TABLE `qms_defect`;
TRUNCATE TABLE `qms_violation`;
TRUNCATE TABLE `qms_abnormal_process`;
TRUNCATE TABLE `eqm_maintenance_plan`;
TRUNCATE TABLE `eqm_maintenance_record`;
TRUNCATE TABLE `eqm_fault_report`;
TRUNCATE TABLE `eqm_repair_order`;
TRUNCATE TABLE `col_record`;
TRUNCATE TABLE `sys_oper_log`;

SET FOREIGN_KEY_CHECKS = 1;

-- bas_organization（组织资源表）：20 条
INSERT INTO `bas_organization` (`org_id`, `parent_id`, `ancestors`, `org_code`, `org_name`, `org_type`, `order_num`, `leader`, `phone`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 0, '0', 'AQUAMES', 'AquaMES 水产品加工有限公司', 1, 1, '肖绍涵', '022-60200001', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1, '0,1', 'F01', '天津滨海加工厂', 2, 1, '肖绍涵', '022-60200002', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 2, '0,1,2', 'WS01', '鱼片加工车间', 3, 1, '郑洁', '022-60200003', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 3, '0,1,2,3', 'L01', '烤鱼片一线', 4, 1, '郑洁', '022-60200004', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 4, '0,1,2,3,4', 'ST01', '去头工站', 5, 1, '王强', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 4, '0,1,2,3,4', 'ST02', '开片工站', 5, 2, '张伟', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 4, '0,1,2,3,4', 'ST03', '挑刺工站', 5, 3, '刘洋', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, 4, '0,1,2,3,4', 'ST04', '切段工站', 5, 4, '陈静', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, 4, '0,1,2,3,4', 'ST05', '烘烤工站', 5, 5, '赵磊', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(10, 4, '0,1,2,3,4', 'ST06', '包装工站', 5, 6, '孙丽', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(11, 5, '0,1,2,3,4,5', 'ST01-01', '去头 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(12, 6, '0,1,2,3,4,6', 'ST02-01', '开片 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(13, 6, '0,1,2,3,4,6', 'ST02-02', '开片 2 号位', 6, 2, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(14, 7, '0,1,2,3,4,7', 'ST03-01', '挑刺 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(15, 8, '0,1,2,3,4,8', 'ST04-01', '切段 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(16, 9, '0,1,2,3,4,9', 'ST05-01', '烘烤 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(17, 10, '0,1,2,3,4,10', 'ST06-01', '包装 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(18, 10, '0,1,2,3,4,10', 'ST06-02', '包装 2 号位', 6, 2, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(19, 4, '0,1,2,3,4', 'ST07', '质检工站', 5, 7, '周涛', NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(20, 19, '0,1,2,3,4,19', 'QC01', '质检 1 号位', 6, 1, NULL, NULL, 0, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- sys_role（角色表）：7 条
INSERT INTO `sys_role` (`role_id`, `role_key`, `role_name`, `role_sort`, `data_scope`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'admin', '系统管理员', 1, '1', 0, '拥有全部菜单与操作权限', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'planner', '生产计划员', 2, '1', 0, '负责模拟订单、工单、派工、进度与完工管理', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'warehouse', '仓储管理员', 3, '1', 0, '负责库存批次与出入库流水', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'process', '工艺数据员', 4, '1', 0, '负责基础资料、产品、BOM、工序与工艺路线', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'operator', '车间操作员', 5, '3', 0, '负责上岗、报工、采集与异常上报', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'qc', '质检员', 6, '1', 0, '负责残次品、违规、异常工序与成品率统计', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 'repair', '设备维修员', 7, '1', 0, '负责设备台账、保养、故障上报与维修', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- sys_menu（菜单权限表）：130 条
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `perms`, `icon`, `visible`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1000, '系统管理', 0, 1, '/system', NULL, 'M', NULL, 'bi-gear', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2000, '基础资料', 0, 2, '/base', NULL, 'M', NULL, 'bi-database', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3000, '工艺管理', 0, 3, '/process', NULL, 'M', NULL, 'bi-diagram-3', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4000, '库存管理', 0, 4, '/inventory', NULL, 'M', NULL, 'bi-box-seam', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5000, '生产管理', 0, 5, '/production', NULL, 'M', NULL, 'bi-clipboard-check', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6000, '质量管理', 0, 6, '/quality', NULL, 'M', NULL, 'bi-patch-check', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7000, '设备管理', 0, 7, '/equipment', NULL, 'M', NULL, 'bi-tools', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8000, '数据采集', 0, 8, '/collection', NULL, 'M', NULL, 'bi-cpu', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9000, '统计分析', 0, 9, '/statistics', NULL, 'M', NULL, 'bi-bar-chart', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1100, '用户管理', 1000, 1, '/system/user', 'system/user/list', 'C', 'system:user:list', 'bi-people', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1101, '用户新增', 1100, 1, NULL, NULL, 'F', 'system:user:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1102, '用户修改', 1100, 2, NULL, NULL, 'F', 'system:user:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1103, '用户删除', 1100, 3, NULL, NULL, 'F', 'system:user:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1104, '重置密码', 1100, 4, NULL, NULL, 'F', 'system:user:resetPwd', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1200, '角色管理', 1000, 2, '/system/role', 'system/role/list', 'C', 'system:role:list', 'bi-person-badge', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1201, '角色新增', 1200, 1, NULL, NULL, 'F', 'system:role:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1202, '角色修改', 1200, 2, NULL, NULL, 'F', 'system:role:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1203, '角色删除', 1200, 3, NULL, NULL, 'F', 'system:role:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1204, '分配权限', 1200, 4, NULL, NULL, 'F', 'system:role:auth', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1300, '菜单管理', 1000, 3, '/system/menu', 'system/menu/list', 'C', 'system:menu:list', 'bi-list', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1301, '菜单新增', 1300, 1, NULL, NULL, 'F', 'system:menu:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1302, '菜单修改', 1300, 2, NULL, NULL, 'F', 'system:menu:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1303, '菜单删除', 1300, 3, NULL, NULL, 'F', 'system:menu:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1400, '数据字典', 1000, 4, '/system/dict', 'system/dict/list', 'C', 'system:dict:list', 'bi-book', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1401, '字典新增', 1400, 1, NULL, NULL, 'F', 'system:dict:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1402, '字典修改', 1400, 2, NULL, NULL, 'F', 'system:dict:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1403, '字典删除', 1400, 3, NULL, NULL, 'F', 'system:dict:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1500, '操作日志', 1000, 5, '/system/log', 'system/log/list', 'C', 'system:log:list', 'bi-journal-text', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(1501, '日志导出', 1500, 1, NULL, NULL, 'F', 'system:log:export', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2100, '组织资源', 2000, 1, '/base/organization', 'base/organization/list', 'C', 'base:org:list', 'bi-building', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2101, '组织新增', 2100, 1, NULL, NULL, 'F', 'base:org:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2102, '组织修改', 2100, 2, NULL, NULL, 'F', 'base:org:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2103, '组织删除', 2100, 3, NULL, NULL, 'F', 'base:org:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2200, '员工档案', 2000, 2, '/base/employee', 'base/employee/list', 'C', 'base:employee:list', 'bi-person-vcard', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2201, '员工新增', 2200, 1, NULL, NULL, 'F', 'base:employee:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2202, '员工修改', 2200, 2, NULL, NULL, 'F', 'base:employee:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2203, '员工删除', 2200, 3, NULL, NULL, 'F', 'base:employee:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2300, '员工工位', 2000, 3, '/base/employee-station', 'base/employeeStation/list', 'C', 'base:station:list', 'bi-pin-map', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2301, '工位绑定', 2300, 1, NULL, NULL, 'F', 'base:station:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2302, '工位修改', 2300, 2, NULL, NULL, 'F', 'base:station:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2303, '工位解绑', 2300, 3, NULL, NULL, 'F', 'base:station:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2400, '物料产品', 2000, 4, '/base/material', 'base/material/list', 'C', 'base:material:list', 'bi-box', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2401, '物料新增', 2400, 1, NULL, NULL, 'F', 'base:material:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2402, '物料修改', 2400, 2, NULL, NULL, 'F', 'base:material:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2403, '物料删除', 2400, 3, NULL, NULL, 'F', 'base:material:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2500, 'BOM 管理', 2000, 5, '/base/bom', 'base/bom/list', 'C', 'base:bom:list', 'bi-diagram-2', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2501, 'BOM 新增', 2500, 1, NULL, NULL, 'F', 'base:bom:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2502, 'BOM 修改', 2500, 2, NULL, NULL, 'F', 'base:bom:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2503, 'BOM 删除', 2500, 3, NULL, NULL, 'F', 'base:bom:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2504, 'BOM 启用', 2500, 4, NULL, NULL, 'F', 'base:bom:enable', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3100, '工序管理', 3000, 1, '/process/process', 'process/process/list', 'C', 'prc:process:list', 'bi-arrow-repeat', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3101, '工序新增', 3100, 1, NULL, NULL, 'F', 'prc:process:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3102, '工序修改', 3100, 2, NULL, NULL, 'F', 'prc:process:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3103, '工序删除', 3100, 3, NULL, NULL, 'F', 'prc:process:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3200, '工艺路线', 3000, 2, '/process/route', 'process/route/list', 'C', 'prc:route:list', 'bi-signpost-split', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3201, '路线新增', 3200, 1, NULL, NULL, 'F', 'prc:route:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3202, '路线修改', 3200, 2, NULL, NULL, 'F', 'prc:route:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3203, '路线删除', 3200, 3, NULL, NULL, 'F', 'prc:route:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3204, '路线启用', 3200, 4, NULL, NULL, 'F', 'prc:route:enable', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3300, '路线工序', 3000, 3, '/process/route-process', 'process/routeProcess/list', 'C', 'prc:routeProcess:list', 'bi-list-ol', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3301, '路线工序列新增', 3300, 1, NULL, NULL, 'F', 'prc:routeProcess:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3302, '路线工序列修改', 3300, 2, NULL, NULL, 'F', 'prc:routeProcess:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3303, '路线工序列删除', 3300, 3, NULL, NULL, 'F', 'prc:routeProcess:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3400, '工序工站', 3000, 4, '/process/process-station', 'process/processStation/list', 'C', 'prc:processStation:list', 'bi-grid-3x3-gap', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3401, '工序工站新增', 3400, 1, NULL, NULL, 'F', 'prc:processStation:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3402, '工序工站修改', 3400, 2, NULL, NULL, 'F', 'prc:processStation:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3403, '工序工站删除', 3400, 3, NULL, NULL, 'F', 'prc:processStation:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4100, '库存批次', 4000, 1, '/inventory/batch', 'inventory/batch/list', 'C', 'inv:batch:query', 'bi-layers', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4101, '入库登记', 4100, 1, NULL, NULL, 'F', 'inv:batch:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4102, '库存调整', 4100, 2, NULL, NULL, 'F', 'inv:batch:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4200, '库存流水', 4000, 2, '/inventory/transaction', 'inventory/transaction/list', 'C', 'inv:transaction:list', 'bi-receipt', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4201, '流水导出', 4200, 1, NULL, NULL, 'F', 'inv:transaction:export', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5100, '模拟订单', 5000, 1, '/production/order', 'production/order/list', 'C', 'prod:order:list', 'bi-file-earmark-text', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5101, '订单新增', 5100, 1, NULL, NULL, 'F', 'prod:order:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5102, '订单修改', 5100, 2, NULL, NULL, 'F', 'prod:order:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5103, '订单删除', 5100, 3, NULL, NULL, 'F', 'prod:order:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5104, '订单导入', 5100, 4, NULL, NULL, 'F', 'prod:order:import', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5200, '生产工单', 5000, 2, '/production/work-order', 'production/workOrder/list', 'C', 'prod:wo:list', 'bi-clipboard-check', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5201, '新增草稿', 5200, 1, NULL, NULL, 'F', 'prod:wo:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5202, '修改工单', 5200, 2, NULL, NULL, 'F', 'prod:wo:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5203, '删除草稿', 5200, 3, NULL, NULL, 'F', 'prod:wo:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5204, '发布工单', 5200, 4, NULL, NULL, 'F', 'prod:wo:publish', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5205, '状态流转', 5200, 5, NULL, NULL, 'F', 'prod:wo:changeStatus', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5300, '派工任务', 5000, 3, '/production/dispatch', 'production/dispatch/list', 'C', 'prod:dispatch:list', 'bi-person-workspace', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5301, '新增派工', 5300, 1, NULL, NULL, 'F', 'prod:dispatch:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5302, '修改派工', 5300, 2, NULL, NULL, 'F', 'prod:dispatch:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5400, '上岗记录', 5000, 4, '/production/attendance', 'production/attendance/list', 'C', 'prod:attendance:list', 'bi-clock-history', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5401, '上岗登记', 5400, 1, NULL, NULL, 'F', 'prod:attendance:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5402, '下岗登记', 5400, 2, NULL, NULL, 'F', 'prod:attendance:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5500, '生产报工', 5000, 5, '/production/report', 'production/report/list', 'C', 'prod:report:list', 'bi-check2-square', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5501, '新增报工', 5500, 1, NULL, NULL, 'F', 'prod:report:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5502, '删除报工', 5500, 2, NULL, NULL, 'F', 'prod:report:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6100, '残次品管理', 6000, 1, '/quality/defect', 'quality/defect/list', 'C', 'qms:defect:list', 'bi-exclamation-triangle', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6101, '上报残次品', 6100, 1, NULL, NULL, 'F', 'qms:defect:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6102, '处理残次品', 6100, 2, NULL, NULL, 'F', 'qms:defect:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6103, '删除残次品', 6100, 3, NULL, NULL, 'F', 'qms:defect:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6200, '违规记录', 6000, 2, '/quality/violation', 'quality/violation/list', 'C', 'qms:violation:list', 'bi-exclamation-octagon', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6201, '违规登记', 6200, 1, NULL, NULL, 'F', 'qms:violation:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6202, '违规处理', 6200, 2, NULL, NULL, 'F', 'qms:violation:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6203, '违规删除', 6200, 3, NULL, NULL, 'F', 'qms:violation:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6300, '异常工序', 6000, 3, '/quality/abnormal', 'quality/abnormal/list', 'C', 'qms:abnormal:list', 'bi-slash-circle', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6301, '上报异常', 6300, 1, NULL, NULL, 'F', 'qms:abnormal:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6302, '处理异常', 6300, 2, NULL, NULL, 'F', 'qms:abnormal:handle', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6400, '成品率统计', 6000, 4, '/quality/yield', 'quality/yield/list', 'C', 'qms:yield:query', 'bi-graph-up-arrow', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7100, '设备台账', 7000, 1, '/equipment/equipment', 'equipment/equipment/list', 'C', 'eqm:equipment:list', 'bi-hdd-network', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7101, '设备新增', 7100, 1, NULL, NULL, 'F', 'eqm:equipment:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7102, '设备修改', 7100, 2, NULL, NULL, 'F', 'eqm:equipment:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7103, '设备删除', 7100, 3, NULL, NULL, 'F', 'eqm:equipment:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7200, '保养计划', 7000, 2, '/equipment/plan', 'equipment/plan/list', 'C', 'eqm:plan:list', 'bi-calendar2-week', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7201, '计划新增', 7200, 1, NULL, NULL, 'F', 'eqm:plan:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7202, '计划修改', 7200, 2, NULL, NULL, 'F', 'eqm:plan:edit', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7203, '计划删除', 7200, 3, NULL, NULL, 'F', 'eqm:plan:delete', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7204, '执行保养', 7200, 4, NULL, NULL, 'F', 'eqm:plan:execute', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7300, '保养记录', 7000, 3, '/equipment/record', 'equipment/record/list', 'C', 'eqm:record:list', 'bi-clipboard2-pulse', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7400, '故障上报', 7000, 4, '/equipment/fault', 'equipment/fault/list', 'C', 'eqm:fault:list', 'bi-exclamation-diamond', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7401, '上报故障', 7400, 1, NULL, NULL, 'F', 'eqm:fault:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7500, '维修派工', 7000, 5, '/equipment/repair', 'equipment/repair/list', 'C', 'eqm:repair:list', 'bi-wrench-adjustable', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7501, '派工改派', 7500, 1, NULL, NULL, 'F', 'eqm:repair:dispatch', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7502, '维修开工', 7500, 2, NULL, NULL, 'F', 'eqm:repair:start', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7503, '维修完工', 7500, 3, NULL, NULL, 'F', 'eqm:repair:finish', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8100, '采集记录', 8000, 1, '/collection/record', 'collection/record/list', 'C', 'col:record:list', 'bi-collection', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8101, '手工补录', 8100, 1, NULL, NULL, 'F', 'col:record:add', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8102, 'CSV 回放', 8100, 2, NULL, NULL, 'F', 'col:record:replay', NULL, '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8200, '采集配置', 8000, 2, '/collection/config', 'collection/config/list', 'C', 'col:config:list', 'bi-hdd-network', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9100, '工单进度', 9000, 1, '/statistics/wo-progress', 'statistics/woProgress/list', 'C', 'stat:progress:list', 'bi-speedometer2', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9200, '物料库存', 9000, 2, '/statistics/stock', 'statistics/stock/list', 'C', 'stat:stock:list', 'bi-boxes', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9300, '订单工单汇总', 9000, 3, '/statistics/order-summary', 'statistics/orderSummary/list', 'C', 'stat:order:list', 'bi-clipboard-data', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9400, '残次品汇总', 9000, 4, '/statistics/defect', 'statistics/defect/list', 'C', 'stat:defect:list', 'bi-bar-chart-line', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9500, '质量追溯', 9000, 5, '/statistics/trace', 'statistics/trace/list', 'C', 'stat:trace:query', 'bi-search', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9600, '人员绩效', 9000, 6, '/statistics/performance', 'statistics/performance/list', 'C', 'stat:performance:list', 'bi-award', '0', '0', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- sys_user（用户表）：7 条
INSERT INTO `sys_user` (`user_id`, `user_name`, `nick_name`, `emp_no`, `org_id`, `password`, `phone`, `email`, `status`, `login_ip`, `login_time`, `pwd_update_time`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'admin', '系统管理员', NULL, 1, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000001', 'admin@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '系统管理员账号', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'planner', '郑洁', 'E010', 3, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000002', 'planner@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '生产计划员账号', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'warehouse', '冯军', 'E011', 3, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000003', 'warehouse@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '仓储管理员账号', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'process', '何敏', 'E012', 3, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000004', 'process@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '工艺数据员账号', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'operator', '张伟', 'E001', 4, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000005', 'operator@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '车间操作员账号', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'qc', '周涛', 'E008', 4, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000006', 'qc@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '质检员账号', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 'repair', '吴刚', 'E009', 4, '$2a$10$Qlyzo6lPNgbzwmYBljLqH.zIQhO3oZKJUrO2roU9a4mAx4EA6vzJ6', '13800000007', 'repair@aquames.local', 0, NULL, NULL, '2026-12-30 08:00:00', '设备维修员账号', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- sys_user_role（用户角色表）：7 条
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(6, 6),
(7, 7);

-- sys_role_menu（角色菜单表）：263 条
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 1000),
(1, 1100),
(1, 1101),
(1, 1102),
(1, 1103),
(1, 1104),
(1, 1200),
(1, 1201),
(1, 1202),
(1, 1203),
(1, 1204),
(1, 1300),
(1, 1301),
(1, 1302),
(1, 1303),
(1, 1400),
(1, 1401),
(1, 1402),
(1, 1403),
(1, 1500),
(1, 1501),
(1, 2000),
(1, 2100),
(1, 2101),
(1, 2102),
(1, 2103),
(1, 2200),
(1, 2201),
(1, 2202),
(1, 2203),
(1, 2300),
(1, 2301),
(1, 2302),
(1, 2303),
(1, 2400),
(1, 2401),
(1, 2402),
(1, 2403),
(1, 2500),
(1, 2501),
(1, 2502),
(1, 2503),
(1, 2504),
(1, 3000),
(1, 3100),
(1, 3101),
(1, 3102),
(1, 3103),
(1, 3200),
(1, 3201),
(1, 3202),
(1, 3203),
(1, 3204),
(1, 3300),
(1, 3301),
(1, 3302),
(1, 3303),
(1, 3400),
(1, 3401),
(1, 3402),
(1, 3403),
(1, 4000),
(1, 4100),
(1, 4101),
(1, 4102),
(1, 4200),
(1, 4201),
(1, 5000),
(1, 5100),
(1, 5101),
(1, 5102),
(1, 5103),
(1, 5104),
(1, 5200),
(1, 5201),
(1, 5202),
(1, 5203),
(1, 5204),
(1, 5205),
(1, 5300),
(1, 5301),
(1, 5302),
(1, 5400),
(1, 5401),
(1, 5402),
(1, 5500),
(1, 5501),
(1, 5502),
(1, 6000),
(1, 6100),
(1, 6101),
(1, 6102),
(1, 6103),
(1, 6200),
(1, 6201),
(1, 6202),
(1, 6203),
(1, 6300),
(1, 6301),
(1, 6302),
(1, 6400),
(1, 7000),
(1, 7100),
(1, 7101),
(1, 7102),
(1, 7103),
(1, 7200),
(1, 7201),
(1, 7202),
(1, 7203),
(1, 7204),
(1, 7300),
(1, 7400),
(1, 7401),
(1, 7500),
(1, 7501),
(1, 7502),
(1, 7503),
(1, 8000),
(1, 8100),
(1, 8101),
(1, 8102),
(1, 8200),
(1, 9000),
(1, 9100),
(1, 9200),
(1, 9300),
(1, 9400),
(1, 9500),
(1, 9600),
(2, 2000),
(2, 2400),
(2, 2500),
(2, 3000),
(2, 3200),
(2, 4000),
(2, 4100),
(2, 5000),
(2, 5100),
(2, 5101),
(2, 5102),
(2, 5103),
(2, 5104),
(2, 5200),
(2, 5201),
(2, 5202),
(2, 5203),
(2, 5204),
(2, 5205),
(2, 5300),
(2, 5301),
(2, 5302),
(2, 9000),
(2, 9100),
(2, 9200),
(2, 9300),
(2, 9400),
(2, 9500),
(2, 9600),
(3, 2000),
(3, 2400),
(3, 2500),
(3, 4000),
(3, 4100),
(3, 4101),
(3, 4102),
(3, 4200),
(3, 4201),
(3, 5000),
(3, 5200),
(3, 9000),
(3, 9200),
(4, 2000),
(4, 2100),
(4, 2101),
(4, 2102),
(4, 2103),
(4, 2200),
(4, 2201),
(4, 2202),
(4, 2203),
(4, 2300),
(4, 2301),
(4, 2302),
(4, 2303),
(4, 2400),
(4, 2401),
(4, 2402),
(4, 2403),
(4, 2500),
(4, 2501),
(4, 2502),
(4, 2503),
(4, 2504),
(4, 3000),
(4, 3100),
(4, 3101),
(4, 3102),
(4, 3103),
(4, 3200),
(4, 3201),
(4, 3202),
(4, 3203),
(4, 3204),
(4, 3300),
(4, 3301),
(4, 3302),
(4, 3303),
(4, 3400),
(4, 3401),
(4, 3402),
(4, 3403),
(5, 5000),
(5, 5400),
(5, 5401),
(5, 5402),
(5, 5500),
(5, 5501),
(5, 5502),
(5, 8000),
(5, 8100),
(5, 8101),
(5, 8102),
(5, 7000),
(5, 7400),
(5, 7401),
(6, 5000),
(6, 5200),
(6, 6000),
(6, 6100),
(6, 6101),
(6, 6102),
(6, 6103),
(6, 6200),
(6, 6201),
(6, 6202),
(6, 6203),
(6, 6300),
(6, 6301),
(6, 6302),
(6, 6400),
(6, 9000),
(6, 9100),
(6, 9400),
(6, 9500),
(6, 9600),
(7, 7000),
(7, 7100),
(7, 7101),
(7, 7102),
(7, 7103),
(7, 7200),
(7, 7201),
(7, 7202),
(7, 7203),
(7, 7204),
(7, 7300),
(7, 7400),
(7, 7401),
(7, 7500),
(7, 7501),
(7, 7502),
(7, 7503);

-- sys_dict_type（字典类型表）：32 条
INSERT INTO `sys_dict_type` (`dict_id`, `dict_name`, `dict_type`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, '工单状态', 'wo_status', 0, '工单状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, '订单状态', 'order_status', 0, '订单状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, '订单来源', 'order_source', 0, '订单来源', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, '工单工序状态', 'wo_process_status', 0, '工单工序状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, '备料状态', 'wo_material_status', 0, '备料状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, '批次状态', 'inv_batch_status', 0, '批次状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, '库存业务类型', 'inv_biz_type', 0, '库存业务类型', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, '派工状态', 'dispatch_status', 0, '派工状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, '上岗状态', 'attendance_status', 0, '上岗状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(10, '上岗来源', 'attendance_source', 0, '上岗来源', 'init', '2026-12-30 08:00:00', NULL, NULL),
(11, '报工来源', 'report_source', 0, '报工来源', 'init', '2026-12-30 08:00:00', NULL, NULL),
(12, '残次品处理状态', 'defect_handle_status', 0, '残次品处理状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(13, '违规处理状态', 'violation_status', 0, '违规处理状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(14, '异常处理状态', 'abnormal_status', 0, '异常处理状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(15, '设备状态', 'equipment_status', 0, '设备状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(16, '保养计划状态', 'maintenance_plan_status', 0, '保养计划状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(17, '故障单状态', 'fault_status', 0, '故障单状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(18, '派工单状态', 'repair_status', 0, '派工单状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(19, '紧急程度', 'severity', 0, '紧急程度', 'init', '2026-12-30 08:00:00', NULL, NULL),
(20, '物料类型', 'material_type', 0, '物料类型', 'init', '2026-12-30 08:00:00', NULL, NULL),
(21, '组织类型', 'org_type', 0, '组织类型', 'init', '2026-12-30 08:00:00', NULL, NULL),
(22, 'BOM 状态', 'bom_status', 0, 'BOM 状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(23, '路线状态', 'route_status', 0, '路线状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(24, '账号状态', 'user_status', 0, '账号状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(25, '在职状态', 'employee_status', 0, '在职状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(26, '性别', 'gender', 0, '性别', 'init', '2026-12-30 08:00:00', NULL, NULL),
(27, '采集类型', 'collect_type', 0, '采集类型', 'init', '2026-12-30 08:00:00', NULL, NULL),
(28, '采集来源', 'collect_source', 0, '采集来源', 'init', '2026-12-30 08:00:00', NULL, NULL),
(29, '采集记录状态', 'collect_status', 0, '采集记录状态', 'init', '2026-12-30 08:00:00', NULL, NULL),
(30, '采集方式', 'collect_mode', 0, '采集方式', 'init', '2026-12-30 08:00:00', NULL, NULL),
(31, '是否', 'yes_no', 0, '是否', 'init', '2026-12-30 08:00:00', NULL, NULL),
(32, '数据范围', 'data_scope', 0, '数据范围', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- sys_dict_data（字典数据表）：109 条
INSERT INTO `sys_dict_data` (`dict_code`, `dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `is_default`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, '草稿', '0', 'wo_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 2, '已发布', '1', 'wo_status', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 3, '生产中', '2', 'wo_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 4, '已完工', '3', 'wo_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 5, '已关闭', '4', 'wo_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 1, '待下工单', '0', 'order_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 2, '已下工单', '1', 'order_status', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, 3, '生产中', '2', 'order_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, 4, '已完成', '3', 'order_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(10, 5, '已取消', '4', 'order_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(11, 1, '手工', '1', 'order_source', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(12, 2, 'CSV/JSON 导入', '2', 'order_source', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(13, 3, '初始化', '3', 'order_source', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(14, 1, '未开始', '0', 'wo_process_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(15, 2, '进行中', '1', 'wo_process_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(16, 3, '已完成', '2', 'wo_process_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(17, 1, '待备料', '0', 'wo_material_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(18, 2, '已备料', '1', 'wo_material_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(19, 3, '缺料', '2', 'wo_material_status', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(20, 1, '待检', '0', 'inv_batch_status', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(21, 2, '合格', '1', 'inv_batch_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(22, 3, '冻结', '2', 'inv_batch_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(23, 4, '过期', '3', 'inv_batch_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(24, 1, '采购入库', '1', 'inv_biz_type', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(25, 2, '工单出库', '2', 'inv_biz_type', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(26, 3, '退料入库', '3', 'inv_biz_type', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(27, 4, '库存调整', '4', 'inv_biz_type', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(28, 1, '待接单', '0', 'dispatch_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(29, 2, '进行中', '1', 'dispatch_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(30, 3, '已完成', '2', 'dispatch_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(31, 4, '已取消', '3', 'dispatch_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(32, 1, '在岗', '0', 'attendance_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(33, 2, '已下岗', '1', 'attendance_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(34, 3, '异常', '2', 'attendance_status', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(35, 1, '刷卡', '1', 'attendance_source', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(36, 2, '手工', '2', 'attendance_source', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(37, 3, '采集', '3', 'attendance_source', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(38, 1, '手工', '1', 'report_source', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(39, 2, '采集', '2', 'report_source', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(40, 3, '补录', '3', 'report_source', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(41, 1, '待处理', '0', 'defect_handle_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(42, 2, '已处理', '1', 'defect_handle_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(43, 3, '已报废', '2', 'defect_handle_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(44, 1, '待处理', '0', 'violation_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(45, 2, '已处理', '1', 'violation_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(46, 1, '待处理', '0', 'abnormal_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(47, 2, '处理中', '1', 'abnormal_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(48, 3, '已关闭', '2', 'abnormal_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(49, 1, '正常', '0', 'equipment_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(50, 2, '维修中', '1', 'equipment_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(51, 3, '保养中', '2', 'equipment_status', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(52, 4, '停用', '3', 'equipment_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(53, 5, '报废', '4', 'equipment_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(54, 1, '停用', '0', 'maintenance_plan_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(55, 2, '启用', '1', 'maintenance_plan_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(56, 3, '已到期', '2', 'maintenance_plan_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(57, 1, '待派工', '0', 'fault_status', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(58, 2, '已派工', '1', 'fault_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(59, 3, '维修中', '2', 'fault_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(60, 4, '已完工', '3', 'fault_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(61, 5, '已关闭', '4', 'fault_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(62, 1, '已派工', '0', 'repair_status', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(63, 2, '维修中', '1', 'repair_status', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(64, 3, '已完工', '2', 'repair_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(65, 4, '已关闭', '3', 'repair_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(66, 1, '一般', '1', 'severity', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(67, 2, '重要', '2', 'severity', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(68, 3, '紧急', '3', 'severity', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(69, 1, '成品', '1', 'material_type', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(70, 2, '半成品', '2', 'material_type', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(71, 3, '原料', '3', 'material_type', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(72, 4, '包材', '4', 'material_type', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(73, 1, '企业', '1', 'org_type', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(74, 2, '工厂', '2', 'org_type', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(75, 3, '车间', '3', 'org_type', 'text-bg-warning', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(76, 4, '产线', '4', 'org_type', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(77, 5, '工站', '5', 'org_type', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(78, 6, '工位', '6', 'org_type', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(79, 1, '草稿', '0', 'bom_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(80, 2, '启用', '1', 'bom_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(81, 3, '停用', '2', 'bom_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(82, 1, '草稿', '0', 'route_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(83, 2, '启用', '1', 'route_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(84, 3, '停用', '2', 'route_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(85, 1, '正常', '0', 'user_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(86, 2, '停用', '1', 'user_status', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(87, 1, '在职', '0', 'employee_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(88, 2, '离职', '1', 'employee_status', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(89, 1, '未知', '0', 'gender', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(90, 2, '男', '1', 'gender', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(91, 3, '女', '2', 'gender', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(92, 1, '卡号', '1', 'collect_type', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(93, 2, '重量', '2', 'collect_type', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(94, 3, '盘数', '3', 'collect_type', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(95, 1, 'Modbus 轮询', '1', 'collect_source', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(96, 2, 'CSV 回放', '2', 'collect_source', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(97, 3, '手工补录', '3', 'collect_source', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(98, 1, '正常', '0', 'collect_status', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(99, 2, '解析失败', '1', 'collect_status', 'text-bg-danger', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(100, 3, '已作废', '2', 'collect_status', 'text-bg-dark', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(101, 1, '人工录入', '0', 'collect_mode', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(102, 2, '刷卡', '1', 'collect_mode', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(103, 3, '称重', '2', 'collect_mode', 'text-bg-primary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(104, 4, '计数', '3', 'collect_mode', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(105, 1, '否', '0', 'yes_no', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(106, 2, '是', '1', 'yes_no', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(107, 1, '全部', '1', 'data_scope', 'text-bg-success', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(108, 2, '本部门及以下', '2', 'data_scope', 'text-bg-info', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(109, 3, '本人', '3', 'data_scope', 'text-bg-secondary', '0', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- bas_employee（员工表）：12 条
INSERT INTO `bas_employee` (`emp_id`, `emp_no`, `emp_name`, `gender`, `card_no`, `phone`, `post`, `org_id`, `station_id`, `hire_date`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1001, 'E001', '张伟', 1, '1001', '13811110001', '切片工', 4, 12, '2025-03-01', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1002, 'E002', '李娜', 2, '1002', '13811110002', '切片工', 4, 13, '2025-03-01', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1003, 'E003', '王强', 1, '1003', '13811110003', '去头工', 4, 11, '2025-02-15', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1004, 'E004', '刘洋', 1, '1004', '13811110004', '挑刺工', 4, 14, '2025-04-10', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1005, 'E005', '陈静', 2, '1005', '13811110005', '切段工', 4, 15, '2025-04-10', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1006, 'E006', '赵磊', 1, '1006', '13811110006', '烘烤工', 4, 16, '2025-05-06', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1007, 'E007', '孙丽', 2, '1007', '13811110007', '包装工', 4, 17, '2025-05-06', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1008, 'E008', '周涛', 1, '1008', '13811110008', '质检员', 4, 20, '2025-01-08', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1009, 'E009', '吴刚', 1, '1009', '13811110009', '设备维修员', 4, NULL, '2024-12-01', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1010, 'E010', '郑洁', 2, '1010', '13811110010', '生产计划员', 3, NULL, '2024-11-15', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1011, 'E011', '冯军', 1, '1011', '13811110011', '仓储管理员', 3, NULL, '2024-11-15', 0, 'init', '2026-12-30 08:00:00', NULL, NULL),
(1012, 'E012', '何敏', 2, '1012', '13811110012', '工艺数据员', 3, NULL, '2024-11-15', 0, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- bas_employee_station（员工工位表）：8 条
INSERT INTO `bas_employee_station` (`emp_id`, `station_id`, `is_primary`, `bind_time`) VALUES
(1001, 12, '1', '2026-12-30 08:00:00'),
(1002, 13, '1', '2026-12-30 08:00:00'),
(1003, 11, '1', '2026-12-30 08:00:00'),
(1004, 14, '1', '2026-12-30 08:00:00'),
(1005, 15, '1', '2026-12-30 08:00:00'),
(1006, 16, '1', '2026-12-30 08:00:00'),
(1007, 17, '1', '2026-12-30 08:00:00'),
(1008, 20, '1', '2026-12-30 08:00:00');

-- bas_material（物料产品表）：6 条
INSERT INTO `bas_material` (`material_id`, `material_code`, `material_name`, `material_type`, `spec`, `unit`, `shelf_life_days`, `safety_stock`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'MP001', '烤鱼片', 1, '500g/袋', '袋', 180, '100.0000', 1, '成品，香脆烤鱼片', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'SF001', '去头鱼片（半成品）', 2, '去头鱼片', 'kg', 7, '20.0000', 1, '去头工序产出', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'SF002', '烤鱼片（半成品）', 2, '烘烤后待包装', 'kg', 30, '15.0000', 1, '烘烤工序产出', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'RM001', '冻原料鱼', 3, '去内脏冻鱼', 'kg', 365, '120.0000', 1, '主要原料，FIFO 演示物料', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'RM002', '烤鱼调味料', 3, '复合调味粉 1kg/袋', 'kg', 365, '10.0000', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'PK001', '包装袋', 4, '500g 复合包装袋', '个', NULL, '500.0000', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- bas_bom（BOM主表）：1 条
INSERT INTO `bas_bom` (`bom_id`, `bom_code`, `bom_name`, `product_id`, `version`, `status`, `effective_date`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'BOM-MP001-V1.0', '烤鱼片标准 BOM', 1, 'V1.0', 1, '2026-12-01', '每袋 500g 烤鱼片标准用料', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- bas_bom_item（BOM明细表）：3 条
INSERT INTO `bas_bom_item` (`item_id`, `bom_id`, `material_id`, `qty_per`, `loss_rate`, `seq_no`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, 4, '1.0000', '5.00', 1, '主要原料，含去头/开片损耗 5%', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1, 5, '0.0200', '2.00', 2, '调味料，损耗 2%', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 1, 6, '1.0000', '1.00', 3, '包装袋，损耗 1%', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prc_process（工序表）：6 条
INSERT INTO `prc_process` (`process_id`, `process_code`, `process_name`, `std_hours`, `is_qc`, `sort_no`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'CH', '去头', '0.50', 0, 1, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'CS', '开片', '0.80', 0, 2, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'RS', '挑刺', '0.60', 0, 3, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'CP', '切段', '0.40', 0, 4, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'Bake', '烘烤', '1.50', 1, 5, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'PKG', '包装', '0.30', 1, 6, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prc_route（工艺路线表）：1 条
INSERT INTO `prc_route` (`route_id`, `route_code`, `route_name`, `product_id`, `version`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'RT-MP001-V1.0', '烤鱼片标准工艺路线', 1, 'V1.0', 1, '去头→开片→挑刺→切段→烘烤→包装', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prc_route_process（路线工序表）：6 条
INSERT INTO `prc_route_process` (`rp_id`, `route_id`, `process_id`, `seq_no`, `std_hours`, `must_qc`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, 1, 1, '0.50', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1, 2, 2, '0.80', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 1, 3, 3, '0.60', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 1, 4, 4, '0.40', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 1, 5, 5, '1.50', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 1, 6, 6, '0.30', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- eqm_equipment（设备台账表）：6 条
INSERT INTO `eqm_equipment` (`equipment_id`, `equipment_code`, `equipment_name`, `equipment_type`, `spec`, `org_id`, `purchase_date`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'EQ001', '1 号开片电子秤', '电子秤', 'TCS-150 防潮型', 12, '2025-03-10', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'EQ002', '2 号开片电子秤', '电子秤', 'TCS-150 防潮型', 13, '2025-03-10', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'EQ003', '烘烤工站 PAD', 'PAD', '工业三防 10 英寸', 16, '2025-05-20', 1, '维修中（故障单 FR20261230001 待派工）', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'EQ004', '包装条码打印机', '条码打印机', 'ZT411 300dpi', 17, '2025-06-01', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'EQ005', '去头工站读卡器', '读卡器', 'M1 非接触读卡器', 11, '2025-04-15', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'EQ006', '质检工站扫码枪', '扫码枪', 'DS2278 无线', 20, '2025-07-08', 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prc_process_station（工序工站表）：6 条
INSERT INTO `prc_process_station` (`process_id`, `station_id`, `equipment_id`, `collect_mode`, `status`) VALUES
(1, 5, 5, 1, 1),
(2, 6, 1, 2, 1),
(3, 7, NULL, 0, 1),
(4, 8, NULL, 0, 1),
(5, 9, 3, 0, 1),
(6, 10, 4, 0, 1);

-- inv_batch（库存批次表）：9 条
INSERT INTO `inv_batch` (`batch_id`, `batch_no`, `material_id`, `warehouse`, `qty_in`, `qty_available`, `in_time`, `expiry_date`, `status`, `supplier`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'B20261120-001', 4, '原料库', '100.0000', '100.0000', '2026-11-20 08:00:00', '2026-12-19', 3, '天津渔港水产', '过期隔离演示批次，不参与备料', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'B20261201-001', 4, '原料库', '200.0000', '0.0000', '2026-12-01 08:00:00', '2027-11-30', 1, '天津渔港水产', 'WO20261220001 按 FIFO 先消耗本批 200', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'B20261210-001', 4, '原料库', '400.0000', '0.0000', '2026-12-10 09:00:00', '2027-12-09', 1, '天津渔港水产', 'WO20261220001 消耗 115，WO20261228001 消耗 285', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'B20261219-001', 4, '原料库', '600.0000', '360.0000', '2026-12-19 10:00:00', '2027-12-18', 1, '黄骅冷链水产', 'WO20261228001 消耗 240，剩余 360', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'B20261125-001', 5, '原料库', '30.0000', '13.6800', '2026-11-25 09:00:00', '2027-11-24', 1, '河北京味调味食品', 'WO20261220001 消耗 6.12，WO20261228001 消耗 10.2', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'B20261218-001', 5, '原料库', '15.0000', '15.0000', '2026-12-18 09:30:00', '2027-12-17', 1, '河北京味调味食品', '较新批次，尚未被消耗', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 'B20261205-001', 6, '原料库', '400.0000', '0.0000', '2026-12-05 08:30:00', NULL, 1, '雄县包装印刷', 'WO20261220001 消耗 303，WO20261228001 消耗 97', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, 'B20261222-001', 6, '原料库', '1000.0000', '592.0000', '2026-12-22 09:00:00', NULL, 1, '雄县包装印刷', 'WO20261228001 消耗 408，剩余 592', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, 'B20261221-001', 1, '成品库', '290.0000', '290.0000', '2026-12-21 17:00:00', '2027-06-19', 1, NULL, 'WO20261220001 完工入库 290 袋', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- inv_transaction（库存流水表）：18 条
INSERT INTO `inv_transaction` (`trans_id`, `trans_no`, `batch_id`, `material_id`, `biz_type`, `biz_no`, `qty_change`, `qty_balance`, `trans_time`, `operator_id`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'T20261120001', 1, 4, 1, 'IN-B20261120-001', '100.0000', '100.0000', '2026-11-20 08:05:00', 1011, '过期隔离批次入库（演示）', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'T20261125001', 5, 5, 1, 'IN-B20261125-001', '30.0000', '30.0000', '2026-11-25 09:05:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'T20261201001', 2, 4, 1, 'IN-B20261201-001', '200.0000', '200.0000', '2026-12-01 08:05:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'T20261205001', 7, 6, 1, 'IN-B20261205-001', '400.0000', '400.0000', '2026-12-05 08:35:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'T20261210001', 3, 4, 1, 'IN-B20261210-001', '400.0000', '400.0000', '2026-12-10 09:05:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 'T20261218001', 6, 5, 1, 'IN-B20261218-001', '15.0000', '15.0000', '2026-12-18 09:35:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 'T20261219001', 4, 4, 1, 'IN-B20261219-001', '600.0000', '600.0000', '2026-12-19 10:05:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, 'T20261220001', 2, 4, 2, 'WO20261220001', '-200.0000', '0.0000', '2026-12-20 08:05:01', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, 'T20261220002', 3, 4, 2, 'WO20261220001', '-115.0000', '285.0000', '2026-12-20 08:05:02', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(10, 'T20261220003', 5, 5, 2, 'WO20261220001', '-6.1200', '23.8800', '2026-12-20 08:05:03', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(11, 'T20261220004', 7, 6, 2, 'WO20261220001', '-303.0000', '97.0000', '2026-12-20 08:05:04', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(12, 'T20261221001', 9, 1, 4, 'WO20261220001', '290.0000', '290.0000', '2026-12-21 17:00:00', 1011, '完工成品入库（库存调整）', 'init', '2026-12-30 08:00:00', NULL, NULL),
(13, 'T20261222001', 8, 6, 1, 'IN-B20261222-001', '1000.0000', '1000.0000', '2026-12-22 09:05:00', 1011, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(14, 'T20261228001', 3, 4, 2, 'WO20261228001', '-285.0000', '0.0000', '2026-12-28 08:10:01', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(15, 'T20261228002', 4, 4, 2, 'WO20261228001', '-240.0000', '360.0000', '2026-12-28 08:10:02', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(16, 'T20261228003', 5, 5, 2, 'WO20261228001', '-10.2000', '13.6800', '2026-12-28 08:10:03', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(17, 'T20261228004', 7, 6, 2, 'WO20261228001', '-97.0000', '0.0000', '2026-12-28 08:10:04', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL),
(18, 'T20261228005', 8, 6, 2, 'WO20261228001', '-408.0000', '592.0000', '2026-12-28 08:10:05', 1011, '工单发布 FIFO 扣减', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_order（模拟订单表）：4 条
INSERT INTO `prod_order` (`order_id`, `order_no`, `product_id`, `qty`, `delivery_date`, `customer_name`, `source`, `order_status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'PO2026121801', 1, '300.0000', '2026-12-25', '天津海鲜超市连锁有限公司', 3, 3, '初始化演示：已完成订单（含完工工单与报工记录）', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'PO2026122601', 1, '500.0000', '2027-01-05', '京津冀冷链食品有限公司', 3, 2, '初始化演示：生产中订单', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'PO2026123001', 1, '300.0000', '2027-01-08', '华北连锁商超', 1, 0, '演示：生成工单草稿并发布（库存充足）', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'PO2026123002', 1, '800.0000', '2027-01-12', '滨海餐饮供应链', 1, 0, '演示：发布时原料库存不足（缺料提示）', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_work_order（生产工单表）：2 条
INSERT INTO `prod_work_order` (`wo_id`, `wo_no`, `order_id`, `product_id`, `bom_id`, `route_id`, `plan_qty`, `finished_qty`, `qualified_qty`, `plan_start_time`, `plan_end_time`, `wo_status`, `publish_by`, `published_time`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'WO20261220001', 1, 1, 1, 1, '300.0000', '300.0000', '290.0000', '2026-12-20 08:00:00', '2026-12-21 18:00:00', 3, 2, '2026-12-20 08:05:00', '初始化演示：已完工工单', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'WO20261228001', 2, 1, 1, 1, '500.0000', '180.0000', '172.0000', '2026-12-28 08:00:00', '2026-12-31 18:00:00', 2, 2, '2026-12-28 08:10:00', '初始化演示：生产中工单（包装工序进行中）', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_wo_material（工单物料需求表）：6 条
INSERT INTO `prod_wo_material` (`wom_id`, `wo_id`, `material_id`, `required_qty`, `allocated_qty`, `shortage_qty`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, 4, '315.0000', '315.0000', '0.0000', 1, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1, 5, '6.1200', '6.1200', '0.0000', 1, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 1, 6, '303.0000', '303.0000', '0.0000', 1, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 2, 4, '525.0000', '525.0000', '0.0000', 1, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 2, 5, '10.2000', '10.2000', '0.0000', 1, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 2, 6, '505.0000', '505.0000', '0.0000', 1, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_wo_process（工单工序表）：12 条
INSERT INTO `prod_wo_process` (`wop_id`, `wo_id`, `process_id`, `seq_no`, `plan_qty`, `finish_qty`, `good_qty`, `defect_qty`, `status`, `start_time`, `end_time`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, 1, 1, '300.0000', '300.0000', '300.0000', '0.0000', 2, '2026-12-20 08:30:00', '2026-12-20 10:00:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1, 2, 2, '300.0000', '300.0000', '290.0000', '10.0000', 2, '2026-12-20 10:10:00', '2026-12-20 15:30:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 1, 3, 3, '300.0000', '300.0000', '290.0000', '0.0000', 2, '2026-12-20 15:40:00', '2026-12-20 17:30:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 1, 4, 4, '300.0000', '300.0000', '290.0000', '0.0000', 2, '2026-12-21 08:00:00', '2026-12-21 09:30:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 1, 5, 5, '300.0000', '300.0000', '290.0000', '0.0000', 2, '2026-12-21 09:40:00', '2026-12-21 12:30:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 1, 6, 6, '300.0000', '300.0000', '290.0000', '0.0000', 2, '2026-12-21 13:00:00', '2026-12-21 16:00:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 2, 1, 1, '500.0000', '500.0000', '500.0000', '0.0000', 2, '2026-12-28 08:20:00', '2026-12-28 10:00:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, 2, 2, 2, '500.0000', '500.0000', '485.0000', '15.0000', 2, '2026-12-28 10:10:00', '2026-12-28 16:30:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, 2, 3, 3, '485.0000', '485.0000', '480.0000', '5.0000', 2, '2026-12-28 16:40:00', '2026-12-28 18:10:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(10, 2, 4, 4, '480.0000', '470.0000', '460.0000', '10.0000', 2, '2026-12-29 08:00:00', '2026-12-29 11:40:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(11, 2, 5, 5, '460.0000', '460.0000', '455.0000', '5.0000', 2, '2026-12-29 12:00:00', '2026-12-29 14:00:00', 'init', '2026-12-30 08:00:00', NULL, NULL),
(12, 2, 6, 6, '500.0000', '180.0000', '172.0000', '8.0000', 1, '2026-12-29 14:30:00', NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_dispatch（派工表）：9 条
INSERT INTO `prod_dispatch` (`dispatch_id`, `wo_process_id`, `station_id`, `emp_id`, `plan_qty`, `dispatch_time`, `dispatcher_id`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 2, 12, 1001, '160.0000', '2026-12-20 08:10:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 2, 13, 1002, '140.0000', '2026-12-20 08:10:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 7, 11, 1003, '500.0000', '2026-12-28 08:15:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 8, 12, 1001, '260.0000', '2026-12-28 08:16:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 8, 13, 1002, '240.0000', '2026-12-28 08:16:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 9, 14, 1004, '485.0000', '2026-12-28 08:20:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(7, 10, 15, 1005, '470.0000', '2026-12-28 08:20:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(8, 11, 16, 1006, '460.0000', '2026-12-28 08:25:00', 2, 2, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(9, 12, 17, 1007, '180.0000', '2026-12-29 08:00:00', 2, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_attendance（上岗记录表）：6 条
INSERT INTO `prod_attendance` (`att_id`, `emp_id`, `card_no`, `station_id`, `wo_id`, `on_time`, `off_time`, `work_hours`, `source`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1003, '1003', 11, 2, '2026-12-28 07:50:00', '2026-12-28 17:20:00', '9.50', 1, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1001, '1001', 12, 2, '2026-12-28 07:55:00', '2026-12-28 17:30:00', '9.58', 1, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 1002, '1002', 13, 2, '2026-12-28 07:57:00', '2026-12-28 17:35:00', '9.63', 1, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 1001, '1001', 12, 2, '2026-12-29 07:58:00', NULL, NULL, 1, 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 1007, '1007', 17, 2, '2026-12-29 08:00:00', NULL, NULL, 1, 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(6, 1006, '1006', 16, 2, '2026-12-29 08:02:00', NULL, NULL, 1, 0, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- prod_report（生产报工表）：5 条
INSERT INTO `prod_report` (`report_id`, `wo_id`, `wo_process_id`, `process_id`, `emp_id`, `station_id`, `total_pieces`, `good_pieces`, `defect_pieces`, `weight`, `pallet_count`, `work_hours`, `report_time`, `source`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, 2, 2, 1001, 12, 160, 155, 5, '78.0000', 20, '5.50', '2026-12-20 14:10:00', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 1, 2, 2, 1002, 13, 140, 135, 5, '68.0000', 18, '5.00', '2026-12-20 14:20:00', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 2, 8, 2, 1001, 12, 260, 252, 8, '126.0000', 30, '7.50', '2026-12-28 14:30:00', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 2, 8, 2, 1002, 13, 240, 233, 7, '116.0000', 28, '7.20', '2026-12-28 14:40:00', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 2, 12, 6, 1007, 17, 180, 172, 8, '88.0000', 22, '4.00', '2026-12-29 16:00:00', 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- qms_defect（残次品表）：5 条
INSERT INTO `qms_defect` (`defect_id`, `defect_no`, `wo_id`, `process_id`, `emp_id`, `defect_qty`, `defect_type`, `handle_method`, `handle_status`, `reporter_id`, `report_time`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'DF20261220001', 1, 2, 1001, '5.0000', '规格不符', '返工', 1, 1008, '2026-12-20 14:35:00', '开片切片规格偏差', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'DF20261220002', 1, 2, 1002, '5.0000', '破损', '报废', 2, 1008, '2026-12-20 14:40:00', '开片过程鱼片破损', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 'DF20261228001', 2, 2, 1001, '8.0000', '规格不符', '返工', 0, 1008, '2026-12-28 15:00:00', NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 'DF20261228002', 2, 2, 1002, '7.0000', '破损', '降级', 1, 1008, '2026-12-28 15:05:00', NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 'DF20261229001', 2, 6, 1007, '8.0000', '破损', '返工', 0, 1008, '2026-12-29 16:20:00', '包装袋封口破损', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- qms_violation（违规记录表）：1 条
INSERT INTO `qms_violation` (`violation_id`, `wo_id`, `station_id`, `emp_id`, `violation_type`, `violation_desc`, `violation_time`, `recorder_id`, `handle_result`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 2, 6, 1001, '未按 SOP 佩戴发网', '12 月 28 日巡查发现开片 1 号位未佩戴发网', '2026-12-28 09:20:00', 1008, '现场纠正并口头警告', 1, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- qms_abnormal_process（异常工序表）：1 条
INSERT INTO `qms_abnormal_process` (`abnormal_id`, `wo_id`, `process_id`, `abnormal_type`, `abnormal_desc`, `find_time`, `finder_id`, `handler_id`, `handle_status`, `handle_result`, `close_time`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 2, 5, '温度异常', '烘烤一区温度波动超过 ±3℃，暂停烘烤 10 分钟', '2026-12-29 10:30:00', 1006, 1006, 2, '调整温控参数后恢复正常，复测合格', '2026-12-29 11:20:00', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- eqm_maintenance_plan（保养计划表）：3 条
INSERT INTO `eqm_maintenance_plan` (`plan_id`, `equipment_id`, `plan_name`, `content`, `cycle_days`, `last_date`, `next_date`, `owner_id`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, '电子秤月度校准', '标准砝码校准、秤台清洁与零点检查', 30, '2026-12-01', '2026-12-31', 1009, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 3, '烘烤 PAD 季度点检', '触摸屏、电池与接口检查', 90, '2026-10-15', '2027-01-13', 1009, 1, NULL, 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 4, '条码打印机月度保养', '清洁打印头并检查走纸机构', 30, '2026-11-20', '2026-12-20', 1009, 2, '已到期待保养', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- eqm_maintenance_record（保养记录表）：2 条
INSERT INTO `eqm_maintenance_record` (`record_id`, `plan_id`, `equipment_id`, `done_date`, `executor_id`, `result`, `cost`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 1, 1, '2026-12-01', 1009, '合格', '0.00', '月度校准完成，误差在允许范围', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 3, 4, '2026-11-20', 1009, '合格', '120.00', '清洁打印头并更换色带', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- eqm_fault_report（故障上报表）：2 条
INSERT INTO `eqm_fault_report` (`fault_id`, `fault_no`, `equipment_id`, `fault_desc`, `severity`, `reporter_id`, `report_time`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'FR20261229001', 1, '称重数值漂移，空秤显示 0.32kg', 2, 1001, '2026-12-29 10:15:00', 3, '已修复并校准', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 'FR20261230001', 3, '开机后触摸屏无响应，无法录入烘烤温度', 3, 1006, '2026-12-30 08:40:00', 0, '待派工（演示用）', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- eqm_repair_order（派工维修表）：1 条
INSERT INTO `eqm_repair_order` (`repair_id`, `repair_no`, `fault_id`, `repairer_id`, `dispatch_by`, `dispatch_time`, `start_time`, `finish_time`, `repair_measure`, `replaced_parts`, `work_hours`, `repair_result`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 'RP20261229001', 1, 1009, 1, '2026-12-29 10:40:00', '2026-12-29 11:00:00', '2026-12-29 12:10:00', '重新校准电子秤零点并紧固秤台，标准砝码复测 5 次', '称重传感器 1 只', '1.20', '已修复', 2, '故障已排除，设备恢复正常', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- col_record（采集记录表）：5 条
INSERT INTO `col_record` (`record_id`, `station_id`, `equipment_id`, `slave_id`, `register_addr`, `collect_type`, `raw_value`, `parsed_value`, `parsed_unit`, `collect_time`, `source`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, 11, 5, 1, 0, 1, '0x03E9', '1001', NULL, '2026-12-29 07:58:01', 1, 0, '去头工站刷卡上岗', 'init', '2026-12-30 08:00:00', NULL, NULL),
(2, 12, 1, 1, 1, 2, '0x092E', '2.350', 'kg', '2026-12-29 08:30:15', 1, 0, '开片 1 号位称重', 'init', '2026-12-30 08:00:00', NULL, NULL),
(3, 17, 4, 2, 2, 3, '0x000C', '12', '盘', '2026-12-29 14:05:22', 1, 0, '包装 1 号位盘数采集', 'init', '2026-12-30 08:00:00', NULL, NULL),
(4, 13, 2, 1, 1, 2, '0x08FC', '2.300', 'kg', '2026-12-29 15:10:08', 2, 0, 'CSV 回放', 'init', '2026-12-30 08:00:00', NULL, NULL),
(5, 20, 6, 3, 0, 1, '1008', '1008', NULL, '2026-12-29 16:30:00', 3, 0, '手工补录质检刷卡', 'init', '2026-12-30 08:00:00', NULL, NULL);

-- sys_oper_log（操作日志表）：1 条
INSERT INTO `sys_oper_log` (`oper_id`, `title`, `business_type`, `method`, `request_method`, `oper_name`, `dept_name`, `oper_url`, `oper_ip`, `oper_param`, `json_result`, `status`, `error_msg`, `oper_time`, `cost_time`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(1, '工单发布', 5, 'com.aquames.module.production.controller.WorkOrderController.publish', 'POST', 'planner', '鱼片加工车间', '/production/work-order/1/publish', '127.0.0.1', '{"woId":1}', '{"code":200,"msg":"操作成功"}', 0, NULL, '2026-12-20 08:05:00', 86, 'init', '2026-12-30 08:00:00', NULL, NULL);

-- ============================================================
-- V1.1 安全加固与功能补齐（D-12）：备件目录 / 故障诊断菜单、字典与种子数据
-- 说明：复用 bas_material（material_type=5 备件）与现有菜单表，不新增业务表。
-- ============================================================
INSERT INTO `sys_dict_data` (`dict_sort`, `dict_label`, `dict_value`, `dict_type`, `css_class`, `is_default`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(5, '备件', '5', 'material_type', 'text-bg-dark', '0', 0, '备件目录专用物料类型（设备管理-备件目录）', 'init', '2027-01-02 08:00:00', NULL, NULL);

INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `perms`, `icon`, `visible`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(7600, '备件目录', 7000, 6, '/equipment/spare-part', 'equipment/sparePart/list', 'C', 'eqm:spare:list', 'bi-box-seam', '0', '0', 'init', '2027-01-02 08:00:00', NULL, NULL),
(7601, '备件新增', 7600, 1, NULL, NULL, 'F', 'eqm:spare:add', NULL, '0', '0', 'init', '2027-01-02 08:00:00', NULL, NULL),
(7602, '备件修改', 7600, 2, NULL, NULL, 'F', 'eqm:spare:edit', NULL, '0', '0', 'init', '2027-01-02 08:00:00', NULL, NULL),
(7603, '备件删除', 7600, 3, NULL, NULL, 'F', 'eqm:spare:delete', NULL, '0', '0', 'init', '2027-01-02 08:00:00', NULL, NULL),
(7700, '故障诊断', 7000, 7, '/equipment/diagnosis', 'equipment/diagnosis/list', 'C', 'eqm:diagnosis:list', 'bi-activity', '0', '0', 'init', '2027-01-02 08:00:00', NULL, NULL);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 7600), (1, 7601), (1, 7602), (1, 7603), (1, 7700),
(3, 7600), (3, 7601), (3, 7602), (3, 7603),
(5, 7700),
(7, 7600), (7, 7601), (7, 7602), (7, 7603), (7, 7700);

INSERT INTO `bas_material` (`material_id`, `material_code`, `material_name`, `material_type`, `spec`, `unit`, `shelf_life_days`, `safety_stock`, `status`, `remark`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(7, 'SP001', '称重传感器', 5, 'MT1260-100kg 不锈钢', '只', NULL, '2.0000', 1, '电子秤维修备件', 'init', '2027-01-02 08:00:00', NULL, NULL),
(8, 'SP002', '色带/碳带', 5, '110mm×300m 蜡基', '卷', NULL, '5.0000', 1, '条码打印机耗材', 'init', '2027-01-02 08:00:00', NULL, NULL),
(9, 'SP003', 'USB 数据线', 5, '1.5m 屏蔽型', '根', NULL, '10.0000', 1, '读卡器/扫码枪/PAD 通用', 'init', '2027-01-02 08:00:00', NULL, NULL),
(10, 'SP004', '电源适配器', 5, '12V/3A 原装规格', '个', NULL, '3.0000', 1, 'PAD/采集网关供电', 'init', '2027-01-02 08:00:00', NULL, NULL);

-- ============================================================
-- V4.0 特色功能：预警中心菜单与 7 角色只读入口授权
-- 说明：首页生产指挥台沿用 /index（登录即可访问，数据按权限裁剪）；
--       风险预警页 /alert 受 alert:list 保护，预警内容仍按各业务读权限过滤。
-- ============================================================
INSERT INTO `sys_menu` (`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `menu_type`, `perms`, `icon`, `visible`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES
(500, '预警中心', 0, 0, '/alert-center', NULL, 'M', NULL, 'bi-bell', '0', '0', 'init', '2027-01-02 18:00:00', NULL, NULL),
(510, '风险预警', 500, 1, '/alert', 'alert/list', 'C', 'alert:list', 'bi-exclamation-triangle', '0', '0', 'init', '2027-01-02 18:00:00', NULL, NULL);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 500), (1, 510),
(2, 500), (2, 510),
(3, 500), (3, 510),
(4, 500), (4, 510),
(5, 500), (5, 510),
(6, 500), (6, 510),
(7, 500), (7, 510);

-- ============================================================
-- 初始化完成。可用以下语句核对：
--   SELECT COUNT(*) FROM sys_menu;  SELECT COUNT(*) FROM sys_role_menu;
--   SELECT * FROM v_material_stock;  SELECT * FROM v_wo_progress;  SELECT * FROM v_emp_yield;
-- ============================================================
