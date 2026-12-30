-- ============================================================
-- AquaMES 数据库脚本 01_schema_sys.sql
-- 内容：公共平台模块（sys_），共 8 张表：sys_user、sys_role、sys_menu、sys_user_role、sys_role_menu、sys_dict_type、sys_dict_data、sys_oper_log
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.4 节（36 张表）
-- 设计口径：见 README 第 6 节（2026-12-30 已拍板口径）
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 注意：脚本会 DROP 并重建本模块的表（开发/初始化用途），请勿在存有正式数据的库执行
-- ============================================================
USE aquames;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` VARCHAR(32) NOT NULL COMMENT '登录账号',
  `nick_name` VARCHAR(50) NOT NULL COMMENT '用户姓名',
  `emp_no` VARCHAR(20) NULL DEFAULT NULL COMMENT '工号',
  `org_id` BIGINT NULL DEFAULT NULL COMMENT '所属组织ID',
  `password` VARCHAR(100) NOT NULL COMMENT '登录密码',
  `phone` VARCHAR(20) NULL DEFAULT NULL COMMENT '手机号码',
  `email` VARCHAR(64) NULL DEFAULT NULL COMMENT '邮箱',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '账号状态',
  `login_ip` VARCHAR(64) NULL DEFAULT NULL COMMENT '最近登录IP',
  `login_time` DATETIME NULL DEFAULT NULL COMMENT '最近登录时间',
  `pwd_update_time` DATETIME NULL DEFAULT NULL COMMENT '密码更新时间',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_sys_user_name` (`user_name`),
  UNIQUE KEY `uk_sys_user_emp_no` (`emp_no`),
  KEY `idx_sys_user_org` (`org_id`),
  CONSTRAINT `fk_sys_user_org_id` FOREIGN KEY (`org_id`) REFERENCES `bas_organization` (`org_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_key` VARCHAR(32) NOT NULL COMMENT '角色标识',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_sort` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `data_scope` TINYINT NOT NULL DEFAULT 1 COMMENT '数据范围',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `uk_sys_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色表';

DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `parent_id` BIGINT NOT NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `path` VARCHAR(200) NULL DEFAULT NULL COMMENT '路由地址',
  `component` VARCHAR(255) NULL DEFAULT NULL COMMENT '组件路径',
  `menu_type` CHAR(1) NOT NULL DEFAULT 'C' COMMENT '菜单类型',
  `perms` VARCHAR(100) NULL DEFAULT NULL COMMENT '权限标识',
  `icon` VARCHAR(100) NULL DEFAULT NULL COMMENT '图标',
  `visible` CHAR(1) NOT NULL DEFAULT '0' COMMENT '显示状态',
  `status` CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`menu_id`),
  KEY `idx_sys_menu_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜单权限表';

DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`),
  KEY `idx_sys_user_role_role` (`role_id`),
  CONSTRAINT `fk_sys_user_role_user_id` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`),
  CONSTRAINT `fk_sys_user_role_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色表';

DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`),
  KEY `idx_sys_role_menu_menu` (`menu_id`),
  CONSTRAINT `fk_sys_role_menu_role_id` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`),
  CONSTRAINT `fk_sys_role_menu_menu_id` FOREIGN KEY (`menu_id`) REFERENCES `sys_menu` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色菜单表';

DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type` (
  `dict_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '字典类型ID',
  `dict_name` VARCHAR(100) NOT NULL COMMENT '字典名称',
  `dict_type` VARCHAR(100) NOT NULL COMMENT '字典类型编码',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dict_id`),
  UNIQUE KEY `uk_sys_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典类型表';

DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data` (
  `dict_code` BIGINT NOT NULL AUTO_INCREMENT COMMENT '字典数据ID',
  `dict_sort` INT NOT NULL DEFAULT 0 COMMENT '显示排序',
  `dict_label` VARCHAR(100) NOT NULL COMMENT '字典标签',
  `dict_value` VARCHAR(100) NOT NULL COMMENT '字典键值',
  `dict_type` VARCHAR(100) NOT NULL COMMENT '字典类型编码',
  `css_class` VARCHAR(100) NULL DEFAULT NULL COMMENT '样式类名',
  `is_default` CHAR(1) NOT NULL DEFAULT '0' COMMENT '是否默认',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态',
  `remark` VARCHAR(500) NULL DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dict_code`),
  KEY `idx_sys_dict_data_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典数据表';

DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
  `oper_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `title` VARCHAR(50) NOT NULL COMMENT '模块标题',
  `business_type` TINYINT NOT NULL DEFAULT 0 COMMENT '业务类型',
  `method` VARCHAR(100) NULL DEFAULT NULL COMMENT '方法名称',
  `request_method` VARCHAR(10) NULL DEFAULT NULL COMMENT '请求方式',
  `oper_name` VARCHAR(50) NULL DEFAULT NULL COMMENT '操作人员',
  `dept_name` VARCHAR(50) NULL DEFAULT NULL COMMENT '操作部门',
  `oper_url` VARCHAR(255) NULL DEFAULT NULL COMMENT '请求地址',
  `oper_ip` VARCHAR(64) NULL DEFAULT NULL COMMENT '操作IP',
  `oper_param` VARCHAR(2000) NULL DEFAULT NULL COMMENT '请求参数',
  `json_result` VARCHAR(2000) NULL DEFAULT NULL COMMENT '返回结果',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '操作状态',
  `error_msg` VARCHAR(2000) NULL DEFAULT NULL COMMENT '错误信息',
  `oper_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `cost_time` BIGINT NOT NULL DEFAULT 0 COMMENT '耗时',
  `create_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '创建人',
  `create_time` DATETIME NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` VARCHAR(32) NULL DEFAULT NULL COMMENT '更新人',
  `update_time` DATETIME NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`oper_id`),
  KEY `idx_sys_oper_log_time` (`oper_time`),
  KEY `idx_sys_oper_log_name` (`oper_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

SET FOREIGN_KEY_CHECKS = 1;
