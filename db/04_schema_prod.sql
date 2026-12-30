-- ============================================================
-- AquaMES 数据库脚本 04_schema_prod.sql
-- 内容：生产执行模块（prod_），共 7 张表：prod_order、prod_work_order、prod_wo_material、prod_wo_process、prod_dispatch、prod_attendance、prod_report
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.4 节（36 张表）
-- 设计口径：见 README 第 6 节（2026-12-30 已拍板口径）
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 注意：脚本会 DROP 并重建本模块的表（开发/初始化用途），请勿在存有正式数据的库执行
-- ============================================================
USE aquames;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `prod_order`;
CREATE TABLE `prod_order` (
  `order_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `qty` DECIMAL(14,4) NOT NULL COMMENT '订单数量',
  `delivery_date` DATE NOT NULL COMMENT '交货日期',
  `customer_name` VARCHAR(100) NULL DEFAULT NULL COMMENT '客户名称',
  `source` TINYINT NOT NULL DEFAULT 1 COMMENT '订单来源',
  `order_status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_prod_order_no` (`order_no`),
  KEY `idx_prod_order_product` (`product_id`),
  KEY `idx_prod_order_status` (`order_status`),
  CONSTRAINT `fk_prod_order_product_id` FOREIGN KEY (`product_id`) REFERENCES `bas_material` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='模拟订单表';

DROP TABLE IF EXISTS `prod_work_order`;
CREATE TABLE `prod_work_order` (
  `wo_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单ID',
  `wo_no` VARCHAR(32) NOT NULL COMMENT '工单号',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `bom_id` BIGINT NOT NULL COMMENT 'BOM ID',
  `route_id` BIGINT NOT NULL COMMENT '路线ID',
  `plan_qty` DECIMAL(14,4) NOT NULL COMMENT '计划数量',
  `finished_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '完工数量',
  `qualified_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '合格数量',
  `plan_start_time` DATETIME NOT NULL COMMENT '计划开始时间',
  `plan_end_time` DATETIME NOT NULL COMMENT '计划结束时间',
  `wo_status` TINYINT NOT NULL DEFAULT 0 COMMENT '工单状态',
  `publish_by` BIGINT NULL DEFAULT NULL COMMENT '发布人ID',
  `published_time` DATETIME NULL DEFAULT NULL COMMENT '发布时间',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`wo_id`),
  UNIQUE KEY `uk_prod_wo_no` (`wo_no`),
  KEY `idx_prod_wo_order` (`order_id`),
  KEY `idx_prod_wo_status` (`wo_status`),
  KEY `idx_prod_wo_product` (`product_id`),
  CONSTRAINT `fk_prod_work_order_order_id` FOREIGN KEY (`order_id`) REFERENCES `prod_order` (`order_id`),
  CONSTRAINT `fk_prod_work_order_product_id` FOREIGN KEY (`product_id`) REFERENCES `bas_material` (`material_id`),
  CONSTRAINT `fk_prod_work_order_bom_id` FOREIGN KEY (`bom_id`) REFERENCES `bas_bom` (`bom_id`),
  CONSTRAINT `fk_prod_work_order_route_id` FOREIGN KEY (`route_id`) REFERENCES `prc_route` (`route_id`),
  CONSTRAINT `fk_prod_work_order_publish_by` FOREIGN KEY (`publish_by`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='生产工单表';

DROP TABLE IF EXISTS `prod_wo_material`;
CREATE TABLE `prod_wo_material` (
  `wom_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '需求ID',
  `wo_id` BIGINT NOT NULL COMMENT '工单ID',
  `material_id` BIGINT NOT NULL COMMENT '物料ID',
  `required_qty` DECIMAL(14,4) NOT NULL COMMENT '需求量',
  `allocated_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '已分配量',
  `shortage_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '缺口量',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '备料状态',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`wom_id`),
  UNIQUE KEY `uk_prod_wom` (`wo_id`, `material_id`),
  KEY `idx_prod_wom_mat` (`material_id`),
  CONSTRAINT `fk_prod_wo_material_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`),
  CONSTRAINT `fk_prod_wo_material_material_id` FOREIGN KEY (`material_id`) REFERENCES `bas_material` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='工单物料需求表';

DROP TABLE IF EXISTS `prod_wo_process`;
CREATE TABLE `prod_wo_process` (
  `wop_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工单工序ID',
  `wo_id` BIGINT NOT NULL COMMENT '工单ID',
  `process_id` BIGINT NOT NULL COMMENT '工序ID',
  `seq_no` INT NOT NULL COMMENT '工序顺序号',
  `plan_qty` DECIMAL(14,4) NOT NULL COMMENT '计划数量',
  `finish_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '完工数量',
  `good_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '合格数量',
  `defect_qty` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '残次数量',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '工序状态',
  `start_time` DATETIME NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` DATETIME NULL DEFAULT NULL COMMENT '结束时间',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`wop_id`),
  UNIQUE KEY `uk_prod_wop_seq` (`wo_id`, `seq_no`),
  KEY `idx_prod_wop_process` (`process_id`),
  KEY `idx_prod_wop_status` (`status`),
  CONSTRAINT `fk_prod_wo_process_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`),
  CONSTRAINT `fk_prod_wo_process_process_id` FOREIGN KEY (`process_id`) REFERENCES `prc_process` (`process_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='工单工序表';

DROP TABLE IF EXISTS `prod_dispatch`;
CREATE TABLE `prod_dispatch` (
  `dispatch_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '派工ID',
  `wo_process_id` BIGINT NOT NULL COMMENT '工单工序ID',
  `station_id` BIGINT NOT NULL COMMENT '工位ID',
  `emp_id` BIGINT NOT NULL COMMENT '员工ID',
  `plan_qty` DECIMAL(14,4) NOT NULL COMMENT '派工数量',
  `dispatch_time` DATETIME NOT NULL COMMENT '派工时间',
  `dispatcher_id` BIGINT NOT NULL COMMENT '派工人ID',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '派工状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dispatch_id`),
  KEY `idx_prod_disp_wop` (`wo_process_id`),
  KEY `idx_prod_disp_emp` (`emp_id`),
  CONSTRAINT `fk_prod_dispatch_wo_process_id` FOREIGN KEY (`wo_process_id`) REFERENCES `prod_wo_process` (`wop_id`),
  CONSTRAINT `fk_prod_dispatch_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`),
  CONSTRAINT `fk_prod_dispatch_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_prod_dispatch_dispatcher_id` FOREIGN KEY (`dispatcher_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='派工表';

DROP TABLE IF EXISTS `prod_attendance`;
CREATE TABLE `prod_attendance` (
  `att_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '上岗记录ID',
  `emp_id` BIGINT NULL DEFAULT NULL COMMENT '员工ID',
  `card_no` VARCHAR(64) NULL DEFAULT NULL COMMENT '卡号',
  `station_id` BIGINT NOT NULL COMMENT '工位ID',
  `wo_id` BIGINT NULL DEFAULT NULL COMMENT '工单ID',
  `on_time` DATETIME NOT NULL COMMENT '上岗时间',
  `off_time` DATETIME NULL DEFAULT NULL COMMENT '下岗时间',
  `work_hours` DECIMAL(6,2) NULL DEFAULT NULL COMMENT '工作时长',
  `source` TINYINT NOT NULL DEFAULT 1 COMMENT '数据来源',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '记录状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`att_id`),
  KEY `idx_prod_att_emp` (`emp_id`),
  KEY `idx_prod_att_time` (`on_time`),
  KEY `idx_prod_att_card` (`card_no`),
  CONSTRAINT `fk_prod_attendance_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_prod_attendance_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`),
  CONSTRAINT `fk_prod_attendance_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='上岗记录表';

DROP TABLE IF EXISTS `prod_report`;
CREATE TABLE `prod_report` (
  `report_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报工ID',
  `wo_id` BIGINT NOT NULL COMMENT '工单ID',
  `wo_process_id` BIGINT NOT NULL COMMENT '工单工序ID',
  `process_id` BIGINT NOT NULL COMMENT '工序ID',
  `emp_id` BIGINT NOT NULL COMMENT '员工ID',
  `station_id` BIGINT NOT NULL COMMENT '工位ID',
  `total_pieces` INT NOT NULL DEFAULT 0 COMMENT '总片数',
  `good_pieces` INT NOT NULL DEFAULT 0 COMMENT '成品片数',
  `defect_pieces` INT NOT NULL DEFAULT 0 COMMENT '残次片数',
  `weight` DECIMAL(12,4) NULL DEFAULT NULL COMMENT '重量',
  `pallet_count` INT NULL DEFAULT NULL COMMENT '盘数',
  `work_hours` DECIMAL(6,2) NULL DEFAULT NULL COMMENT '工时',
  `report_time` DATETIME NOT NULL COMMENT '报工时间',
  `source` TINYINT NOT NULL DEFAULT 1 COMMENT '数据来源',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`report_id`),
  KEY `idx_prod_report_wo` (`wo_id`),
  KEY `idx_prod_report_emp_time` (`emp_id`, `report_time`),
  KEY `idx_prod_report_wop` (`wo_process_id`),
  CONSTRAINT `fk_prod_report_wo_id` FOREIGN KEY (`wo_id`) REFERENCES `prod_work_order` (`wo_id`),
  CONSTRAINT `fk_prod_report_wo_process_id` FOREIGN KEY (`wo_process_id`) REFERENCES `prod_wo_process` (`wop_id`),
  CONSTRAINT `fk_prod_report_process_id` FOREIGN KEY (`process_id`) REFERENCES `prc_process` (`process_id`),
  CONSTRAINT `fk_prod_report_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_prod_report_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='生产报工表';

SET FOREIGN_KEY_CHECKS = 1;
