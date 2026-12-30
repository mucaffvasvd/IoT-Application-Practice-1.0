-- ============================================================
-- AquaMES 数据库脚本 07_trigger.sql
-- 内容：2 个防御性触发器（只做校验、不修改业务数据）
--   trg_inv_batch_nonneg  BEFORE UPDATE ON inv_batch
--   trg_defect_wo_check   BEFORE INSERT ON qms_defect
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.6 节
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- 说明：mysql 客户端需支持 DELIMITER（mysql CLI / SQLyog / Navicat 均可）
--       若实例开启 binlog 且 log_bin_trust_function_creators=0，
--       需以 root 执行或先 SET GLOBAL log_bin_trust_function_creators = 1;
-- ============================================================
USE aquames;
SET NAMES utf8mb4;

DROP TRIGGER IF EXISTS trg_inv_batch_nonneg;
DROP TRIGGER IF EXISTS trg_defect_wo_check;

DELIMITER $$
CREATE TRIGGER trg_inv_batch_nonneg
BEFORE UPDATE ON inv_batch
FOR EACH ROW
BEGIN
    IF NEW.qty_available < 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '库存可用数量不能为负数';
    END IF;
    IF NEW.qty_available > NEW.qty_in THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '可用数量不能大于入库数量';
    END IF;
END$$
DELIMITER ;

DELIMITER $$
CREATE TRIGGER trg_defect_wo_check
BEFORE INSERT ON qms_defect
FOR EACH ROW
BEGIN
    DECLARE v_status TINYINT;
    SELECT wo_status INTO v_status FROM prod_work_order WHERE wo_id = NEW.wo_id;
    IF v_status IS NULL OR v_status NOT IN (1, 2, 3) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '残次品必须关联已发布或执行中的工单';
    END IF;
END$$
DELIMITER ;
