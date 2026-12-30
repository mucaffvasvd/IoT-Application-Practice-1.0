-- ============================================================
-- AquaMES 数据库脚本 02_schema_base.sql
-- 内容：基础资料模块（bas_），共 6 张表：bas_organization、bas_employee、bas_employee_station、bas_material、bas_bom、bas_bom_item
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.4 节（36 张表）
-- 设计口径：见 README 第 6 节（2026-12-30 已拍板口径）
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 注意：脚本会 DROP 并重建本模块的表（开发/初始化用途），请勿在存有正式数据的库执行
-- ============================================================
USE aquames;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `bas_organization`;
CREATE TABLE `bas_organization` (
  `org_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '组织ID',
  `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '上级组织ID',
  `ancestors` VARCHAR(255) NULL DEFAULT NULL COMMENT '祖级路径',
  `org_code` VARCHAR(32) NOT NULL COMMENT '组织编码',
  `org_name` VARCHAR(100) NOT NULL COMMENT '组织名称',
  `org_type` TINYINT NOT NULL DEFAULT 5 COMMENT '组织类型',
  `order_num` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `leader` VARCHAR(50) NULL DEFAULT NULL COMMENT '负责人',
  `phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '联系电话',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`org_id`),
  UNIQUE KEY `uk_bas_org_code` (`org_code`),
  KEY `idx_bas_org_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='组织资源表';

DROP TABLE IF EXISTS `bas_employee`;
CREATE TABLE `bas_employee` (
  `emp_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '员工ID',
  `emp_no` VARCHAR(20) NOT NULL COMMENT '工号',
  `emp_name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `gender` TINYINT NOT NULL DEFAULT 0 COMMENT '性别',
  `card_no` VARCHAR(64) NULL DEFAULT NULL COMMENT '一卡通卡号',
  `phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '手机号码',
  `post` VARCHAR(50) NULL DEFAULT NULL COMMENT '岗位',
  `org_id` BIGINT NOT NULL COMMENT '所属产线ID',
  `station_id` BIGINT NULL DEFAULT NULL COMMENT '默认工位ID',
  `hire_date` DATE NULL DEFAULT NULL COMMENT '入职日期',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '在职状态',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`emp_id`),
  UNIQUE KEY `uk_bas_emp_no` (`emp_no`),
  UNIQUE KEY `uk_bas_emp_card` (`card_no`),
  KEY `idx_bas_emp_org` (`org_id`),
  KEY `idx_bas_emp_station` (`station_id`),
  CONSTRAINT `fk_bas_employee_org_id` FOREIGN KEY (`org_id`) REFERENCES `bas_organization` (`org_id`),
  CONSTRAINT `fk_bas_employee_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='员工表';

DROP TABLE IF EXISTS `bas_employee_station`;
CREATE TABLE `bas_employee_station` (
  `emp_id` BIGINT NOT NULL COMMENT '员工ID',
  `station_id` BIGINT NOT NULL COMMENT '工位ID',
  `is_primary` CHAR(1) NOT NULL DEFAULT '1' COMMENT '是否主岗',
  `bind_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  PRIMARY KEY (`emp_id`, `station_id`),
  KEY `idx_bas_es_station` (`station_id`),
  CONSTRAINT `fk_bas_employee_station_emp_id` FOREIGN KEY (`emp_id`) REFERENCES `bas_employee` (`emp_id`),
  CONSTRAINT `fk_bas_employee_station_station_id` FOREIGN KEY (`station_id`) REFERENCES `bas_organization` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='员工工位表';

DROP TABLE IF EXISTS `bas_material`;
CREATE TABLE `bas_material` (
  `material_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '物料ID',
  `material_code` VARCHAR(32) NOT NULL COMMENT '物料编码',
  `material_name` VARCHAR(100) NOT NULL COMMENT '物料名称',
  `material_type` TINYINT NOT NULL DEFAULT 3 COMMENT '物料类型',
  `spec` VARCHAR(100) NULL DEFAULT NULL COMMENT '规格',
  `unit` VARCHAR(10) NOT NULL DEFAULT 'kg' COMMENT '计量单位',
  `shelf_life_days` INT NULL DEFAULT NULL COMMENT '保质期天数',
  `safety_stock` DECIMAL(14,4) NOT NULL DEFAULT 0 COMMENT '安全库存',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`material_id`),
  UNIQUE KEY `uk_bas_material_code` (`material_code`),
  KEY `idx_bas_material_name` (`material_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='物料产品表';

DROP TABLE IF EXISTS `bas_bom`;
CREATE TABLE `bas_bom` (
  `bom_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'BOM ID',
  `bom_code` VARCHAR(32) NOT NULL COMMENT 'BOM 编码',
  `bom_name` VARCHAR(100) NOT NULL COMMENT 'BOM 名称',
  `product_id` BIGINT NOT NULL COMMENT '产品ID',
  `version` VARCHAR(10) NOT NULL DEFAULT 'V1.0' COMMENT '版本号',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `effective_date` DATE NULL DEFAULT NULL COMMENT '生效日期',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`bom_id`),
  UNIQUE KEY `uk_bas_bom_code` (`bom_code`),
  UNIQUE KEY `uk_bas_bom_prod_ver` (`product_id`, `version`),
  CONSTRAINT `fk_bas_bom_product_id` FOREIGN KEY (`product_id`) REFERENCES `bas_material` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='BOM主表';

DROP TABLE IF EXISTS `bas_bom_item`;
CREATE TABLE `bas_bom_item` (
  `item_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `bom_id` BIGINT NOT NULL COMMENT 'BOM ID',
  `material_id` BIGINT NOT NULL COMMENT '物料ID',
  `qty_per` DECIMAL(12,4) NOT NULL COMMENT '单位用量',
  `loss_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '损耗率',
  `seq_no` INT NOT NULL DEFAULT 1 COMMENT '投料顺序',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`item_id`),
  UNIQUE KEY `uk_bas_bom_item` (`bom_id`, `material_id`),
  KEY `idx_bas_bom_item_mat` (`material_id`),
  CONSTRAINT `fk_bas_bom_item_bom_id` FOREIGN KEY (`bom_id`) REFERENCES `bas_bom` (`bom_id`),
  CONSTRAINT `fk_bas_bom_item_material_id` FOREIGN KEY (`material_id`) REFERENCES `bas_material` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='BOM明细表';

SET FOREIGN_KEY_CHECKS = 1;
