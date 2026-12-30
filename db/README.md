# AquaMES 数据库脚本（db/）

对应《物联网应用系统实践2》设计规格说明书 V1.1 3.4～3.6 节：**36 张表、5 个视图、2 个触发器 + 初始化演示数据**。
已在本机 MySQL 8.4.9 的 `aquames` 库执行并验证通过（2026-12-30）。

## 1. 文件清单与执行顺序

| 顺序 | 文件 | 内容 | 对象数 |
|---|---|---|---|
| 1 | `01_schema_sys.sql` | 公共平台：用户/角色/菜单/关联表/字典/操作日志 | 8 张表 |
| 2 | `02_schema_base.sql` | 基础资料：组织、员工、员工工位、物料、BOM、BOM 明细 | 6 张表 |
| 3 | `03_schema_inv_prc.sql` | 库存与工艺：库存批次、库存流水、工序、工艺路线、路线工序、工序工站 | 6 张表 |
| 4 | `04_schema_prod.sql` | 生产执行：模拟订单、工单、物料需求、工单工序、派工、上岗、报工 | 7 张表 |
| 5 | `05_schema_qms_eqm_col.sql` | 质量/设备/采集：残次品、违规记录、异常工序、设备台账、保养计划/记录、故障上报、派工维修、采集记录 | 9 张表 |
| 6 | `06_view.sql` | 5 个统计视图（`SQL SECURITY DEFINER`）：`v_emp_yield`、`v_wo_progress`、`v_material_stock`、`v_order_wo_summary`、`v_defect_summary` | 5 个视图 |
| 7 | `07_trigger.sql` | 2 个防御性触发器：`trg_inv_batch_nonneg`、`trg_defect_wo_check` | 2 个触发器 |
| 8 | `08_init_data.sql` | 初始化演示数据（先清空 36 张表再写入，可重复执行） | 约 600 行 |

> 数据库结构口径（2026-12-30 已拍板）：库存扣减在**发布时**执行；`eqm_repair_order.fault_id` 改为普通索引 `idx_eqm_repair_fault`；复合唯一与索引清单一致。
> W13 数据采集直接复用既有 `col_record` 表、`collect_*` 字典与 `col:*` 菜单权限，未改动 01～08 脚本（采集记录 5 条种子数据仍由 `08_init_data.sql` 写入）。
> W14 统计与追溯直接读取既有 5 个视图及业务表（`prod_attendance`/`prod_report`/`qms_defect` 等）完成成品率、工单进度、库存、订单汇总、残次品汇总、人员绩效与工单/批次追溯，未改动 01～08 脚本（视图定义、菜单与角色授权保持原样，演示库仍为 36 表/5 视图/2 触发器）。
> 69 个物理外键按设计规格书 3.3 节建立实线关系；`bas_organization.parent_id`（0=根节点自关联）与 `sys_dict_data.dict_type`（逻辑关联字典类型）不建物理外键。

## 2. 执行方式

### 方式一：一键执行（推荐，cmd 窗口）

```bat
cd /d C:\Users\Lenovo\DoubaoWork\chats\2026-12-30\new-chat\AquaMES\db
run_all.bat
```

默认以 `root / 123456` 连接本机 MySQL（需要 DROP/CREATE/TRIGGER 权限，且实例开启 binlog 时创建触发器需要 root），也可传参：`run_all.bat root 你的密码`。

### 方式二：手工逐个执行

```bat
set MYSQL=D:\MySQL\server\bin\mysql.exe
for %f in (01_schema_sys.sql 02_schema_base.sql 03_schema_inv_prc.sql 04_schema_prod.sql 05_schema_qms_eqm_col.sql 06_view.sql 07_trigger.sql 08_init_data.sql) do "%MYSQL%" -u root -p123456 --default-character-set=utf8mb4 aquames < %f
```

> 注意：`07_trigger.sql` 包含 `DELIMITER $$`，请用 `mysql` 命令行 / Navicat / DataGrip 等支持客户端分隔符的工具执行，不要在 JDBC ScriptRunner 中执行。
> 01～05 会先 `DROP TABLE` 再重建本模块的表，`08` 会 `TRUNCATE` 全部 36 张表，均为开发/初始化用途；重建请从 01 按顺序执行到 08。

## 3. 初始账号（密码统一 `123456`，库内为 BCrypt 摘要）

| 账号 | 角色 | 姓名 | 工号 | 说明 |
|---|---|---|---|---|
| `admin` | 系统管理员 | 系统管理员 | — | 全部菜单与按钮权限（130 项菜单/权限点全授权） |
| `planner` | 生产计划员 | 郑洁 | E010 | 订单、工单、派工、工单进度/订单汇总/成品率/残次品统计（只读基础资料与库存） |
| `warehouse` | 仓储管理员 | 冯军 | E011 | 库存批次（查询/入库/调整）、库存流水、物料库存汇总 |
| `process` | 工艺数据员 | 何敏 | E012 | 组织/员工/物料/BOM、工序、路线、路线工序、工序工站 |
| `operator` | 车间操作员 | 张伟 | E001 | 上岗/下岗登记、生产报工、采集记录补录/回放、设备故障上报 |
| `qc` | 质检员 | 周涛 | E008 | 残次品、违规记录、异常工序、成品率、残次品汇总、追溯、绩效、工单只读 |
| `repair` | 设备维修员 | 吴刚 | E009 | 设备台账、保养计划/记录、故障上报、维修派工 |

菜单/权限点按 `模块:实体:动作` 命名（如 `prod:wo:publish`、`qms:defect:add`、`inv:batch:query`），`sys_menu` 共 130 条（9 个目录、38 个菜单、83 个按钮），`sys_role_menu` 共 263 条（含 `operator` 设备故障上报 3 项权限）。字典 `sys_dict_type` 32 类、`sys_dict_data` 109 条（含 `wo_status`、`order_status`、`inv_biz_type`、`fault_status`、`repair_status`、`equipment_status`、`collect_type` 等）。

## 4. 演示数据要点

- **六级组织树（20 个节点）**：企业（AQUAMES）→ 工厂（F01）→ 车间（WS01）→ 产线（L01）→ 6 个工序工站（ST01～ST06）+ 质检工站（ST07）→ 8 个工位（ST01-01…QC01）。
- **主数据**：6 种物料（成品烤鱼片 MP001、2 种半成品、原料冻鱼 RM001、调味料 RM002、包装袋 PK001）；BOM「烤鱼片标准 BOM」：每袋 500g 用冻原料鱼 1.0kg（损耗 5%）、调味料 0.02kg（损耗 2%）、包装袋 1 个（损耗 1%）；6 道工序（去头 CH→开片 CS→挑刺 RS→切段 CP→烘烤 Bake→包装 PKG）与标准工艺路线 RT-MP001-V1.0；6 台设备（电子秤、PAD、条码打印机、读卡器、扫码枪）。
- **FIFO 库存演示**：`冻原料鱼` 有 3 个合格批次（`B20261201-001` 200kg→0、`B20261210-001` 400kg→0、`B20261219-001` 600kg→360）及 1 个过期隔离批次 `B20261120-001`（status=3，不参与备料）；当前可用 360kg。调味料可用 28.68kg（2 批），包装袋可用 592 个（2 批）。`inv_transaction` 18 条流水完整记录 9 次采购入库、2 张工单发布出库（9 条）与 1 次完工成品入库，可逐条核对结存。
- **订单与工单**：
  - `PO2026121801`（300 袋）→ `WO20261220001` 已完工，完工 300 / 合格 290，6 道工序全部完工，5 条报工；
  - `PO2026122601`（500 袋）→ `WO20261228001` 生产中，完工 180 / 合格 172，前 5 道工序已完工、包装进行中，3 条报工；
  - `PO2026123001`（300 袋，待下工单）：**库存充足**，可演示生成草稿→发布（需原料鱼 315kg、调味料 6.12kg、包装袋 303 个）；
  - `PO2026123002`（800 袋，待下工单）：**发布时缺料**（原料鱼需 840kg 缺 480kg，包装袋需 808 个缺 216 个），可演示缺料清单与拒绝发布。
- **质量/设备/采集**：残次品 5 条（已通过 `trg_defect_wo_check` 校验，含待处理/已处理/已报废状态）、违规记录 1 条、异常工序 1 条（已关闭）；保养计划 3 条（其中 3 号「条码打印机月度保养」已到期 status=2）、保养记录 2 条；故障单 2 张（FR20261229001 已完工并关联维修单 RP20261229001；FR20261230001 待派工，可演示派工/改派）；采集记录 5 条（Modbus/CSV 回放/手工补录，含十六进制原始值 0x03E9→1001、0x092E→2.350kg 等）。

## 5. 验证记录（2026-12-30 实测）

- 对象数：36 张基表、5 个视图、2 个触发器、69 个物理外键。
- 视图抽样：`v_emp_yield` 5 行（成品率 95.56%～97.08%）；`v_wo_progress` 2 行（WO20261220001 完工率 100%、6/6 工序；WO20261228001 36%、5/6 工序）；`v_material_stock` 6 行（原料鱼 360kg 正常、包装袋 592 正常）；`v_order_wo_summary` 4 行；`v_defect_summary` 5 行。
- 触发器实测：
  - `UPDATE inv_batch SET qty_available = -1` → `ERROR 1644 (45000): 库存可用数量不能为负数`（数据未变）；
  - `UPDATE inv_batch SET qty_available = qty_in + 1` → `ERROR 1644 (45000): 可用数量不能大于入库数量`（数据未变）；
  - 向不存在/非 1-2-3 状态工单插入 `qms_defect` → `ERROR 1644 (45000): 残次品必须关联已发布或执行中的工单`。
- W13 采集记录实测：重置后 `col_record` 5 条种子（id1 card 0x03E9→1001 来源1；id2 weight 0x092E→2.350kg 来源1；id3 count 0x000C→12盘 来源1；id4 weight 0x08FC→2.300kg 来源2；id5 card 1008 来源3），手工补录/CSV 回放入库后字段与来源、状态、单位一致；测试结束已重置演示库恢复 5 条种子，`eqm_equipment.equipment_id=6` 为 status=0 正常。
- W14 统计视图实测（重置后经 `/api/statistics/*` 核对）：`v_emp_yield` 5 行（总片数 980、成品 947、综合成品率 96.63%）；`v_wo_progress` 2 行（合计计划 800/完工 480、平均完工率 68.00%）；`v_material_stock` 6 行（2 种低于安全库存、有效批次合计 8）；`v_order_wo_summary` 4 行（订单 1900、完工合计 480、平均完工率 68.00%）；`v_defect_summary` 5 行（残次 33、记录 5 条、2 张工单、2 种缺陷类型）；测试后已重置演示库，表数据与视图输出均保持种子状态。
