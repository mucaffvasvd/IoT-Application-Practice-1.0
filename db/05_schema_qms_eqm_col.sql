-- ============================================================
-- AquaMES 数据库脚本 05_schema_qms_eqm_col.sql
-- 内容：质量、设备与采集模块（qms_ / eqm_ / col_），共 9 张表：qms_defect、qms_violation、qms_abnormal_process、eqm_equipment、eqm_maintenance_plan、eqm_maintenance_record、eqm_fault_report、eqm_repair_order、col_record
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.4 节（36 张表）
-- 设计口径：见 README 第 6 节（2026-12-30 已拍板口径）
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 注意：脚本会 DROP 并重建本模块的表（开发/初始化用途），请勿在存有正式数据的库执行
-- ============================================================
USE aquames;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `qms_defect`;
CREATE TABLE `qms_defect` (
  `defect_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '残次品ID',
  `defect_no` VARCHAR(32) NOT NULL COMMENT '残次品单号',
  `wo_id` BIGINT NOT NULL COMMENT '工单ID',
  `process_id` BIGINT NOT NULL COMMENT '工序ID',
  `emp_id` BIGINT NOT NULL COMMENT '责任员工ID',
  `defect_qty` DECIMAL(14,4) NOT NULL COMMENT '残次品数量',
  `defect_type` VARCHAR(50) NOT NULL COMMENT '缺陷类型',
  `handle_method` VARCHAR(100) NOT NULL COMMENT '处理方式',
  `handle_status` TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态',
  `reporter_id` BIGINT NOT NULL COMMENT '上报人ID',
  `report_time` DATETIME NOT NULL COMMENT '上报时间',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`defect_id`),
  UNIQUE KEY `uk_qms_defect_no` (`defect_no`),
  KEY `idx_qms_defect_wo` (`wo_id`),
  KEY `idx_qms_defect_emp` (`emp_id`),
  KEY `idx_qms_defect_time` (`report_time`),
  CONSTRAINT `fk_qms_defect_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`),
  CONSTRAINT `fk_qms_defect_process_id` FOREIGN KEY (`process_id`) REFERENCES `prc_process` (`process_id`),
  CONSTRAINT `fk_qms_defect_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_qms_defect_reporter_id` FOREIGN KEY (`reporter_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='残次品表';

DROP TABLE IF EXISTS `qms_violation`;
CREATE TABLE `qms_violation` (
  `violation_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '违规ID',
  `wo_id` BIGINT NOT NULL COMMENT '工单ID',
  `station_id` BIGINT NOT NULL COMMENT '工站ID',
  `emp_id` BIGINT NOT NULL COMMENT '员工ID',
  `violation_type` VARCHAR(50) NOT NULL COMMENT '违规类型',
  `violation_desc` VARCHAR(500) NULL DEFAULT NULL COMMENT '违规说明',
  `violation_time` DATETIME NOT NULL COMMENT '违规时间',
  `recorder_id` BIGINT NOT NULL COMMENT '记录人ID',
  `handle_result` VARCHAR(200) NULL DEFAULT NULL COMMENT '处理结果',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`violation_id`),
  KEY `idx_qms_viol_wo` (`wo_id`),
  KEY `idx_qms_viol_station` (`station_id`),
  KEY `idx_qms_viol_emp` (`emp_id`),
  CONSTRAINT `fk_qms_violation_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`),
  CONSTRAINT `fk_qms_violation_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`),
  CONSTRAINT `fk_qms_violation_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_qms_violation_recorder_id` FOREIGN KEY (`recorder_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='违规记录表';

DROP TABLE IF EXISTS `qms_abnormal_process`;
CREATE TABLE `qms_abnormal_process` (
  `abnormal_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '异常ID',
  `wo_id` BIGINT NOT NULL COMMENT '工单ID',
  `process_id` BIGINT NOT NULL COMMENT '工序ID',
  `abnormal_type` VARCHAR(50) NOT NULL COMMENT '异常类型',
  `abnormal_desc` VARCHAR(500) NULL DEFAULT NULL COMMENT '异常描述',
  `find_time` DATETIME NOT NULL COMMENT '发现时间',
  `finder_id` BIGINT NOT NULL COMMENT '发现人ID',
  `handler_id` BIGINT NULL DEFAULT NULL COMMENT '处理人ID',
  `handle_status` TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态',
  `handle_result` VARCHAR(500) NULL DEFAULT NULL COMMENT '处理结果',
  `close_time` DATETIME NULL DEFAULT NULL COMMENT '关闭时间',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`abnormal_id`),
  KEY `idx_qms_abn_wo` (`wo_id`),
  KEY `idx_qms_abn_process` (`process_id`),
  KEY `idx_qms_abn_find_time` (`find_time`),
  CONSTRAINT `fk_qms_abnormal_process_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`),
  CONSTRAINT `fk_qms_abnormal_process_process_id` FOREIGN KEY (`process_id`) REFERENCES `prc_process` (`process_id`),
  CONSTRAINT `fk_qms_abnormal_process_finder_id` FOREIGN KEY (`finder_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_qms_abnormal_process_handler_id` FOREIGN KEY (`handler_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='异常工序表';

DROP TABLE IF EXISTS `eqm_equipment`;
CREATE TABLE `eqm_equipment` (
  `equipment_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `equipment_code` VARCHAR(32) NOT NULL COMMENT '设备编码',
  `equipment_name` VARCHAR(100) NOT NULL COMMENT '设备名称',
  `equipment_type` VARCHAR(50) NOT NULL COMMENT '设备类型',
  `spec` VARCHAR(100) NULL DEFAULT NULL COMMENT '规格型号',
  `org_id` BIGINT NULL DEFAULT NULL COMMENT '安装位置ID',
  `purchase_date` DATE NULL DEFAULT NULL COMMENT '购置日期',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '设备状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`equipment_id`),
  UNIQUE KEY `uk_eqm_equipment_code` (`equipment_code`),
  KEY `idx_eqm_equip_type` (`equipment_type`),
  KEY `idx_eqm_equip_org` (`org_id`),
  CONSTRAINT `fk_eqm_equipment_org_id` FOREIGN KEY (`org_id`) REFERENCES `bas_organization` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='设备台账表';

DROP TABLE IF EXISTS `eqm_maintenance_plan`;
CREATE TABLE `eqm_maintenance_plan` (
  `plan_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `equipment_id` BIGINT NOT NULL COMMENT '设备ID',
  `plan_name` VARCHAR(100) NOT NULL COMMENT '计划名称',
  `content` VARCHAR(500) NULL DEFAULT NULL COMMENT '保养内容',
  `cycle_days` INT NOT NULL DEFAULT 30 COMMENT '保养周期',
  `last_date` DATE NULL DEFAULT NULL COMMENT '上次保养日期',
  `next_date` DATE NOT NULL COMMENT '下次保养日期',
  `owner_id` BIGINT NULL DEFAULT NULL COMMENT '负责人ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '计划状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`plan_id`),
  KEY `idx_eqm_plan_equip` (`equipment_id`),
  KEY `idx_eqm_plan_next` (`next_date`),
  CONSTRAINT `fk_eqm_maintenance_plan_equipment_id` FOREIGN KEY (`equipment_id`) REFERENCES `eqm_equipment` (`equipment_id`),
  CONSTRAINT `fk_eqm_maintenance_plan_owner_id` FOREIGN KEY (`owner_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='保养计划表';

DROP TABLE IF EXISTS `eqm_maintenance_record`;
CREATE TABLE `eqm_maintenance_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `plan_id` BIGINT NULL DEFAULT NULL COMMENT '计划ID',
  `equipment_id` BIGINT NOT NULL COMMENT '设备ID',
  `done_date` DATE NOT NULL COMMENT '保养日期',
  `executor_id` BIGINT NOT NULL COMMENT '执行人ID',
  `result` VARCHAR(50) NOT NULL COMMENT '保养结果',
  `cost` DECIMAL(10,2) NULL DEFAULT NULL COMMENT '保养费用',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `uk_eqm_mrec_plan_date` (`plan_id`, `done_date`),
  KEY `idx_eqm_mrec_plan` (`plan_id`),
  KEY `idx_eqm_mrec_equip` (`equipment_id`),
  CONSTRAINT `fk_eqm_maintenance_record_plan_id` FOREIGN KEY (`plan_id`) REFERENCES `eqm_maintenance_plan` (`plan_id`),
  CONSTRAINT `fk_eqm_maintenance_record_equipment_id` FOREIGN KEY (`equipment_id`) REFERENCES `eqm_equipment` (`equipment_id`),
  CONSTRAINT `fk_eqm_maintenance_record_executor_id` FOREIGN KEY (`executor_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='保养记录表';

DROP TABLE IF EXISTS `eqm_fault_report`;
CREATE TABLE `eqm_fault_report` (
  `fault_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '故障ID',
  `fault_no` VARCHAR(32) NOT NULL COMMENT '故障单号',
  `equipment_id` BIGINT NOT NULL COMMENT '设备ID',
  `fault_desc` VARCHAR(500) NOT NULL COMMENT '故障描述',
  `severity` TINYINT NOT NULL DEFAULT 1 COMMENT '紧急程度',
  `reporter_id` BIGINT NOT NULL COMMENT '上报人ID',
  `report_time` DATETIME NOT NULL COMMENT '上报时间',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '故障单状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`fault_id`),
  UNIQUE KEY `uk_eqm_fault_no` (`fault_no`),
  KEY `idx_eqm_fault_equip` (`equipment_id`),
  KEY `idx_eqm_fault_status` (`status`),
  CONSTRAINT `fk_eqm_fault_report_equipment_id` FOREIGN KEY (`equipment_id`) REFERENCES `eqm_equipment` (`equipment_id`),
  CONSTRAINT `fk_eqm_fault_report_reporter_id` FOREIGN KEY (`reporter_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='故障上报表';

DROP TABLE IF EXISTS `eqm_repair_order`;
CREATE TABLE `eqm_repair_order` (
  `repair_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '维修单ID',
  `repair_no` VARCHAR(32) NOT NULL COMMENT '维修单号',
  `fault_id` BIGINT NOT NULL COMMENT '故障ID',
  `repairer_id` BIGINT NOT NULL COMMENT '维修人ID',
  `dispatch_by` BIGINT NOT NULL COMMENT '派工人ID',
  `dispatch_time` DATETIME NOT NULL COMMENT '派工时间',
  `start_time` DATETIME NULL DEFAULT NULL COMMENT '开工时间',
  `finish_time` DATETIME NULL DEFAULT NULL COMMENT '完工时间',
  `repair_measure` VARCHAR(500) NULL DEFAULT NULL COMMENT '维修措施',
  `replaced_parts` VARCHAR(200) NULL DEFAULT NULL COMMENT '更换备件',
  `work_hours` DECIMAL(6,2) NULL DEFAULT NULL COMMENT '维修工时',
  `repair_result` VARCHAR(100) NULL DEFAULT NULL COMMENT '维修结果',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '派工单状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`repair_id`),
  UNIQUE KEY `uk_eqm_repair_no` (`repair_no`),
  KEY `idx_eqm_repair_fault` (`fault_id`),
  KEY `idx_eqm_repair_user` (`repairer_id`),
  KEY `idx_eqm_repair_status` (`status`),
  CONSTRAINT `fk_eqm_repair_order_fault_id` FOREIGN KEY (`fault_id`) REFERENCES `eqm_fault_report` (`fault_id`),
  CONSTRAINT `fk_eqm_repair_order_repairer_id` FOREIGN KEY (`repairer_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_eqm_repair_order_dispatch_by` FOREIGN KEY (`dispatch_by`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='派工维修表';

DROP TABLE IF EXISTS `col_record`;
CREATE TABLE `col_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `station_id` BIGINT NOT NULL COMMENT '工位ID',
  `equipment_id` BIGINT NULL DEFAULT NULL COMMENT '采集设备ID',
  `slave_id` INT NULL DEFAULT NULL COMMENT '从站地址',
  `register_addr` INT NULL DEFAULT NULL COMMENT '寄存器地址',
  `collect_type` TINYINT NOT NULL COMMENT '采集类型',
  `raw_value` VARCHAR(100) NULL DEFAULT NULL COMMENT '原始值',
  `parsed_value` VARCHAR(100) NULL DEFAULT NULL COMMENT '解析值',
  `parsed_unit` VARCHAR(20) NULL DEFAULT NULL COMMENT '解析单位',
  `collect_time` DATETIME NOT NULL COMMENT '采集时间',
  `source` TINYINT NOT NULL DEFAULT 1 COMMENT '数据来源',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '记录状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  KEY `idx_col_rec_station` (`station_id`),
  KEY `idx_col_rec_equip` (`equipment_id`),
  KEY `idx_col_rec_time` (`collect_time`),
  CONSTRAINT `fk_col_record_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`),
  CONSTRAINT `fk_col_record_equipment_id` FOREIGN KEY (`equipment_id`) REFERENCES `eqm_equipment` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采集记录表';

SET FOREIGN_KEY_CHECKS = 1;
