-- ============================================================
-- AquaMES 数据库脚本 03_schema_inv_prc.sql
-- 内容：库存与工艺模块（inv_ / prc_），共 6 张表：inv_batch、inv_transaction、prc_process、prc_route、prc_route_process、prc_process_station
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.4 节（36 张表）
-- 设计口径：见 README 第 6 节（2026-12-30 已拍板口径）
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 注意：脚本会 DROP 并重建本模块的表（开发/初始化用途），请勿在存有正式数据的库执行
-- ============================================================
USE aquames;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `inv_batch`;
CREATE TABLE `inv_batch` (
  `batch_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '批次ID',
  `batch_no` VARCHAR(32) NOT NULL COMMENT '批次号',
  `material_id` BIGINT NOT NULL COMMENT '物料ID',
  `warehouse` VARCHAR(50) NOT NULL DEFAULT '原料库' COMMENT '仓库',
  `qty_in` DECIMAL(14,4) NOT NULL COMMENT '入库数量',
  `qty_available` DECIMAL(14,4) NOT NULL COMMENT '可用数量',
  `in_time` DATETIME NOT NULL COMMENT '入库时间',
  `expiry_date` DATE NULL DEFAULT NULL COMMENT '到期日',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '批次状态',
  `supplier` VARCHAR(100) NULL DEFAULT NULL COMMENT '供应商',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`batch_id`),
  UNIQUE KEY `uk_inv_batch_no` (`batch_no`),
  KEY `idx_inv_batch_fifo` (`material_id`, `in_time`),
  KEY `idx_inv_batch_status` (`status`),
  CONSTRAINT `fk_inv_batch_material_id` FOREIGN KEY (`material_id`) REFERENCES `bas_material` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='库存批次表';

DROP TABLE IF EXISTS `inv_transaction`;
CREATE TABLE `inv_transaction` (
  `trans_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  `trans_no` VARCHAR(32) NOT NULL COMMENT '流水号',
  `batch_id` BIGINT NOT NULL COMMENT '批次ID',
  `material_id` BIGINT NOT NULL COMMENT '物料ID',
  `biz_type` TINYINT NOT NULL COMMENT '业务类型',
  `biz_no` VARCHAR(32) NULL DEFAULT NULL COMMENT '业务单号',
  `qty_change` DECIMAL(14,4) NOT NULL COMMENT '变动数量',
  `qty_balance` DECIMAL(14,4) NOT NULL COMMENT '变动后结存',
  `trans_time` DATETIME NOT NULL COMMENT '变动时间',
  `operator_id` BIGINT NULL DEFAULT NULL COMMENT '操作人ID',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`trans_id`),
  UNIQUE KEY `uk_inv_trans_no` (`trans_no`),
  KEY `idx_inv_trans_batch` (`batch_id`),
  KEY `idx_inv_trans_biz` (`biz_no`),
  KEY `idx_inv_trans_material` (`material_id`),
  CONSTRAINT `fk_inv_transaction_batch_id` FOREIGN KEY (`batch_id`) REFERENCES `inv_batch` (`batch_id`),
  CONSTRAINT `fk_inv_transaction_material_id` FOREIGN KEY (`material_id`) REFERENCES `bas_material` (`material_id`),
  CONSTRAINT `fk_inv_transaction_operator_id` FOREIGN KEY (`operator_id`) REFERENCES `bas_employee` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='库存流水表';

DROP TABLE IF EXISTS `prc_process`;
CREATE TABLE `prc_process` (
  `process_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工序ID',
  `process_code` VARCHAR(20) NOT NULL COMMENT '工序编码',
  `process_name` VARCHAR(50) NOT NULL COMMENT '工序名称',
  `std_hours` DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '标准工时',
  `is_qc` TINYINT NOT NULL DEFAULT 0 COMMENT '是否必检',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`process_id`),
  UNIQUE KEY `uk_prc_process_code` (`process_code`),
  KEY `idx_prc_process_name` (`process_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='工序表';

DROP TABLE IF EXISTS `prc_route`;
CREATE TABLE `prc_route` (
  `route_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '路线ID',
  `route_code` VARCHAR(32) NOT NULL COMMENT '路线编码',
  `route_name` VARCHAR(100) NOT NULL COMMENT '路线名称',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `version` VARCHAR(10) NOT NULL DEFAULT 'V1.0' COMMENT '版本号',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`route_id`),
  UNIQUE KEY `uk_prc_route_code` (`route_code`),
  UNIQUE KEY `uk_prc_route_prod_ver` (`product_id`, `version`),
  CONSTRAINT `fk_prc_route_product_id` FOREIGN KEY (`product_id`) REFERENCES `bas_material` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='工艺路线表';

DROP TABLE IF EXISTS `prc_route_process`;
CREATE TABLE `prc_route_process` (
  `rp_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '路线工序ID',
  `route_id` BIGINT NOT NULL COMMENT '路线ID',
  `process_id` BIGINT NOT NULL COMMENT '工序ID',
  `seq_no` INT NOT NULL COMMENT '工序顺序号',
  `std_hours` DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT '标准工时',
  `must_qc` TINYINT NOT NULL DEFAULT 0 COMMENT '是否必检',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`rp_id`),
  UNIQUE KEY `uk_prc_rp_seq` (`route_id`, `seq_no`),
  UNIQUE KEY `uk_prc_rp_proc` (`route_id`, `process_id`),
  KEY `idx_prc_rp_process` (`process_id`),
  CONSTRAINT `fk_prc_route_process_route_id` FOREIGN KEY (`route_id`) REFERENCES `prc_route` (`route_id`),
  CONSTRAINT `fk_prc_route_process_process_id` FOREIGN KEY (`process_id`) REFERENCES `prc_process` (`process_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='路线工序表';

DROP TABLE IF EXISTS `prc_process_station`;
CREATE TABLE `prc_process_station` (
  `process_id` BIGINT NOT NULL COMMENT '工序ID',
  `station_id` BIGINT NOT NULL COMMENT '工站ID',
  `equipment_id` BIGINT NULL DEFAULT NULL COMMENT '采集设备ID',
  `collect_mode` TINYINT NOT NULL DEFAULT 0 COMMENT '采集方式',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  PRIMARY KEY (`process_id`, `station_id`),
  KEY `idx_prc_ps_station` (`station_id`),
  KEY `idx_prc_ps_equipment` (`equipment_id`),
  CONSTRAINT `fk_prc_process_station_process_id` FOREIGN KEY (`process_id`) REFERENCES `prc_process` (`process_id`),
  CONSTRAINT `fk_prc_process_station_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`),
  CONSTRAINT `fk_prc_process_station_equipment_id` FOREIGN KEY (`equipment_id`) REFERENCES `eqm_equipment` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='工序工站表';

SET FOREIGN_KEY_CHECKS = 1;
