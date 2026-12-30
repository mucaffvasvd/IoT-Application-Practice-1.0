-- ============================================================
-- AquaMES 数据库脚本 06_view.sql
-- 内容：5 个统计视图（均 SQL SECURITY DEFINER）
--   v_emp_yield、v_wo_progress、v_material_stock、
--   v_order_wo_summary、v_defect_summary
-- 依据：《物联网应用系统实践2》设计规格说明书 V1.1 3.5 节
-- 执行顺序：01 → 02 → 03 → 04 → 05 → 06 → 07 → 08
-- ============================================================
USE aquames;
SET NAMES utf8mb4;

-- 3.5.1 v_emp_yield：员工切片成品率视图（按员工、工单、日期聚合报工）
CREATE OR REPLACE SQL SECURITY DEFINER VIEW v_emp_yield AS
SELECT
    r.emp_id AS emp_id,
    e.emp_no AS emp_no,
    e.emp_name AS emp_name,
    r.wo_id AS wo_id,
    w.wo_no AS wo_no,
    DATE(r.report_time) AS report_date,
    SUM(r.total_pieces) AS total_pieces,
    SUM(r.good_pieces) AS good_pieces,
    SUM(r.defect_pieces) AS defect_pieces,
    ROUND(SUM(r.good_pieces) / NULLIF(SUM(r.total_pieces), 0) * 100, 2) AS yield_rate
FROM prod_report r
JOIN bas_employee e ON r.emp_id = e.emp_id
JOIN prod_work_order w ON r.wo_id = w.wo_id
WHERE r.total_pieces > 0
GROUP BY r.emp_id, e.emp_no, e.emp_name, r.wo_id, w.wo_no, DATE(r.report_time);

-- 3.5.2 v_wo_progress：工单进度视图
CREATE OR REPLACE SQL SECURITY DEFINER VIEW v_wo_progress AS
SELECT
    w.wo_id AS wo_id,
    w.wo_no AS wo_no,
    o.order_no AS order_no,
    m.material_name AS product_name,
    w.plan_qty AS plan_qty,
    w.finished_qty AS finished_qty,
    w.qualified_qty AS qualified_qty,
    ROUND(LEAST(w.finished_qty / NULLIF(w.plan_qty, 0), 1) * 100, 2) AS progress_rate,
    COUNT(p.wop_id) AS process_total,
    SUM(CASE WHEN p.status = 2 THEN 1 ELSE 0 END) AS process_done,
    w.wo_status AS wo_status,
    w.plan_end_time AS plan_end_time
FROM prod_work_order w
JOIN prod_order o ON w.order_id = o.order_id
JOIN bas_material m ON w.product_id = m.material_id
LEFT JOIN prod_wo_process p ON p.wo_id = w.wo_id
GROUP BY w.wo_id, w.wo_no, o.order_no, m.material_name, w.plan_qty, w.finished_qty, w.qualified_qty,
         w.wo_status, w.plan_end_time;

-- 3.5.3 v_material_stock：物料库存汇总视图（仅统计 status=1 且未过期的批次）
CREATE OR REPLACE SQL SECURITY DEFINER VIEW v_material_stock AS
SELECT
    m.material_id AS material_id,
    m.material_code AS material_code,
    m.material_name AS material_name,
    m.spec AS spec,
    m.unit AS unit,
    m.safety_stock AS safety_stock,
    COUNT(b.batch_id) AS batch_count,
    IFNULL(SUM(b.qty_available), 0) AS total_available,
    MIN(b.in_time) AS earliest_in_time,
    MIN(b.expiry_date) AS nearest_expiry,
    CASE WHEN IFNULL(SUM(b.qty_available), 0) < m.safety_stock THEN '低于安全库存' ELSE '正常' END AS stock_flag
FROM bas_material m
LEFT JOIN inv_batch b
       ON b.material_id = m.material_id
      AND b.status = 1
      AND (b.expiry_date IS NULL OR b.expiry_date >= CURDATE())
GROUP BY m.material_id, m.material_code, m.material_name, m.spec, m.unit, m.safety_stock;

-- 3.5.4 v_order_wo_summary：订单工单汇总视图
CREATE OR REPLACE SQL SECURITY DEFINER VIEW v_order_wo_summary AS
SELECT
    o.order_id AS order_id,
    o.order_no AS order_no,
    m.material_name AS product_name,
    o.qty AS order_qty,
    o.delivery_date AS delivery_date,
    o.order_status AS order_status,
    COUNT(w.wo_id) AS wo_count,
    IFNULL(SUM(CASE WHEN w.wo_status IN (1, 2, 3) THEN 1 ELSE 0 END), 0) AS active_wo_count,
    IFNULL(SUM(w.plan_qty), 0) AS total_plan_qty,
    IFNULL(SUM(w.finished_qty), 0) AS total_finished_qty,
    ROUND(AVG(LEAST(w.finished_qty / NULLIF(w.plan_qty, 0), 1)) * 100, 2) AS avg_progress
FROM prod_order o
JOIN bas_material m ON o.product_id = m.material_id
LEFT JOIN prod_work_order w ON w.order_id = o.order_id
GROUP BY o.order_id, o.order_no, m.material_name, o.qty, o.delivery_date, o.order_status;

-- 3.5.5 v_defect_summary：残次品汇总视图
CREATE OR REPLACE SQL SECURITY DEFINER VIEW v_defect_summary AS
SELECT
    d.wo_id AS wo_id,
    w.wo_no AS wo_no,
    m.material_name AS product_name,
    d.process_id AS process_id,
    p.process_name AS process_name,
    d.defect_type AS defect_type,
    SUM(d.defect_qty) AS defect_qty_total,
    COUNT(d.defect_id) AS record_count,
    MAX(d.report_time) AS latest_report_time
FROM qms_defect d
JOIN prod_work_order w ON d.wo_id = w.wo_id
JOIN bas_material m ON w.product_id = m.material_id
JOIN prc_process p ON d.process_id = p.process_id
GROUP BY d.wo_id, w.wo_no, m.material_name, d.process_id, p.process_name, d.defect_type;
