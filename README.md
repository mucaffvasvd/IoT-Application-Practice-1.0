# AquaMES 水产品加工 MES 生产执行管理系统

《物联网应用系统实践2》课程项目（河北工业大学 物联网工程）。本仓库为**代码工程**，对应《项目开发计划书》W06 及之后的开发工作。当前正式发布版本：**v4.0**（AquaMES 4.0.0，新增角色化生产指挥台、规则预警中心、成品一物一码签名溯源与打印报告）。

## 1. 当前进度

- [x] W06 环境与仓库：JDK 8 / Maven / IDEA / MySQL / Git 仓库 / Spring Boot 2.7 工程骨架
- [x] 01～08 数据库脚本（36 表 / 5 视图 / 2 触发器 / 初始化数据），位于 `db/`，已在本机 MySQL 执行验证（2026-12-30）
- [x] W07 公共平台（RBAC、登录、菜单权限、数据字典、操作日志）—— 已完成并通过接口/页面/权限实测（2026-12-30）
- [x] W08 基础资料 / BOM（组织资源、员工档案、员工工位、物料产品、BOM 管理、库存批次/流水查询与导出、设备台账）—— 已完成并通过接口/页面/权限实测（2026-12-30）
- [x] W09 工艺管理（工序字典、工艺路线、路线工序配置、工序工站配置）—— 已完成并通过接口/页面/权限实测（2026-12-30）
- [x] W10 生产管理（订单 → 工单 → 派工/上岗/报工）—— 已完成并通过接口/页面/权限/全流程实测（2026-12-30）
- [x] W11 质量管理（残次品管理、违规记录、异常工序）—— 已完成并通过接口/页面/权限/业务实测（2026-12-30）
- [x] W12 设备管理（保养计划、保养记录、故障上报、维修派工）—— 已完成并通过接口/页面/权限/业务实测（2026-12-30）
- [x] W13 数据采集（采集记录查询/手工补录/CSV 回放、采集配置与 Modbus 轮询仿真）—— 已完成并通过接口/页面/权限/业务实测（2026-12-30）
- [x] W14 统计与追溯（成品率统计、工单进度、物料库存、订单工单汇总、残次品汇总、质量追溯、人员绩效）—— 已完成并通过接口/页面/权限/业务实测（2026-12-30）
- [x] W16 系统集成、联调与缺陷修复（全量回归 + 跨模块端到端联调 + 时间精度缺陷修复，候选发布版 `v1.0-rc`）—— 已完成（2026-12-30）
- [x] V1.1 深度测试问题整改（D-01～D-12：选项接口权限与字段脱敏、登录失败锁定、CSRF 与同源校验、保养补录/周期/同日唯一、HTTP 状态语义、文案/favicon/安全响应头，以及个人中心/自助改密、备件目录、故障诊断辅助）—— 已完成并通过 81 项回归断言（2027-01-02）
- [x] V2.0 正式版（2027-01-02）：工程版本升级为 `2.0.0`，整合 W06～W16 全部业务模块与 V1.1 深度测试整改，完成编译打包、演示库重置与冒烟验证，发布 GitHub Release `v2.0`
- [x] V3.0 正式版（2027-01-02）：在 V2.0 基础上新增公开的账号自助注册页 `/register` 与登录页注册入口；注册账号默认无角色、无法登录，需管理员在用户管理中分配角色后生效；用户管理突出显示“待分配角色”并提供“分配角色”入口；按 7 个角色落实菜单可见范围与读写权限隔离（页面/接口无权限均返回 403）；工程版本升级为 `3.0.0`，发布 GitHub Release `v3.0`
- [x] V3.0 深度测试整改（2027-01-02，dev）：修复 V3-01～V3-06（工单修改路径 404、GET 注销、伪造 XFF/X-Real-IP、未知 /api 默认错误 JSON、弱口令与 HTTPS/HSTS/Secure Cookie 加固、注册限流/开关/审计日志），并新增单元测试与 57 项 HTTP 验证断言
- [x] V3.1 正式版（2027-01-02）：整合 V3.0 深度测试整改（V3-01～V3-06）与全部安全加固；工程版本升级为 `3.1.0`，登录页、注册页、侧边栏显示 `AquaMES V3.1`；通过 Maven 全量测试、57 项 V3 修复 HTTP 断言、28 项注册与角色隔离回归、生产配置与注册关闭验证；发布 GitHub Release `v3.1`
- [x] V4.0 正式版（2027-01-02）：① 角色化“生产指挥台”首页（KPI 卡片 + ECharts 图表 + 预警待办 + 按权限快捷入口）；② 规则预警中心（库存/工单/质量/设备/账号安全 7 类规则实时计算 + 个人已读/忽略状态）；③ 成品“一物一码”HMAC 签名溯源页 + 本地生成二维码 + 可打印脱敏追溯报告。不新增数据库业务表（保持 36 表 / 5 视图 / 2 触发器），初始化菜单 137 条、角色菜单 292 条（新增 500 预警中心、510 风险预警并授权 7 个角色）；工程版本升级为 `4.0.0`，登录页、注册页、侧边栏显示 `AquaMES V4.0`；通过 22 项 Maven 测试与 133 项 HTTP 回归断言，发布 GitHub Release `v4.0`

### V1.1 深度测试问题整改说明（2027-01-02）

| 编号 | 问题 | 整改结果 |
|---|---|---|
| D-01 | 下拉选项接口只校验登录导致越权读取 | 各选项接口按业务权限使用 `@RequiresPerm` / `@RequiresAnyPerm` 精确放行；维修人选项仅 `eqm:repair:list/dispatch` 可读，待派工故障仅维修业务权限可读；员工/设备/组织/物料统一经 `OptionSanitizer` 裁剪敏感与审计字段；物料选项默认排除备件（`material_type=5`） |
| D-02 | 连续错误密码不锁定 | 新增 `LoginAttemptService`：同账号 10 分钟窗口失败 5 次锁定 120 秒，继续失败按 2× 递增至最长 900 秒；同 IP 失败 20 次锁定 300 秒；登录成功清零；失败/锁定仍写登录日志 |
| D-03 | 写操作无 CSRF 防护 | 新增 `CsrfFilter` + `CsrfModelAdvice`：会话级随机 Token，表单 `_csrf` / AJAX `X-CSRF-TOKEN` 双通道常量时间校验，并校验 Origin/Referer 同源；登录成功 `changeSessionId()`；Cookie 配置 `HttpOnly` + `SameSite=Lax` |
| D-04～D-06 | 保养补录覆盖计划、周期/下次日期不一致、同日重复执行 | 历史日期（早于本周期起始）自动识别为补录，仅写保养记录不回写计划；无上次日期时下次日期强制等于今日+周期（前后端双重校验）；执行前查重 + 数据库唯一索引 `uk_eqm_mrec_plan_date(plan_id, done_date)`，重复返回 409 |
| D-07/D-08 | 非法 JSON / 不存在 / 重复 / 冲突均返回 HTTP 200 + code=500 | `GlobalExceptionHandler` 统一返回 `ResponseEntity`：参数校验/非法 JSON/类型错误 → 400，未认证 → 401，无权限 → 403，不存在 → 404，重复/状态冲突 → 409，未知异常 → 500，响应体 `Result.code` 与 HTTP 状态一致 |
| D-09～D-11 | 工作台旧文案、favicon 404、缺安全响应头 | 工作台/登录页/错误页文案更新为全部模块已上线；新增 `static/favicon.ico` 并在各页面引用；新增 `SecurityHeaderFilter` 设置 `X-Frame-Options: DENY`、`Content-Security-Policy`、`X-Content-Type-Options: nosniff`、`Referrer-Policy`、`Permissions-Policy`、`Cross-Origin-Opener-Policy` |
| D-12 | 缺备件基础资料管理、个人信息管理/自助改密、故障诊断 | 备件目录复用 `bas_material(material_type=5)` 不新增表，提供独立菜单 `/equipment/spare-part`、分页与增删改、启用停用、维修完工备件下拉；所有登录用户可通过右上角“个人信息与修改密码”进入 `/profile` 修改姓名/手机/邮箱及自助改密；新增规则诊断辅助 `/equipment/diagnosis`，按设备类型+故障关键词输出可能原因、排查步骤、建议备件、安全提示及同设备历史故障，并可一键按诊断结果上报故障单 |

> V1.1 回归验证（2027-01-02）：重置演示库并重启 `target/aquames.jar` 后执行 81 项 HTTP 断言全部通过，覆盖登录页安全头与 favicon、CSRF 缺失/跨源 403、登录失败锁定、7 个角色选项接口权限与字段裁剪、保养历史补录/周期校验/同日唯一/正常推进、400/404/409 语义、个人资料与改密、备件 CRUD 与维修集成、故障诊断规则/高风险判定/历史病例/一键上报故障单、404 旧文案清理。初始化菜单 135 条、角色菜单 278 条（新增 7600～7603 备件目录、7700 故障诊断）。

### V3.0 账号注册与角色读写隔离（2027-01-02）

- **自助注册：** 登录页新增“立即注册”入口，公开页面 `/register` 填写登录账号（3-32 位字母/数字/下划线）、姓名、密码（8-32 位且同时包含字母和数字，禁止常见弱口令与登录账号，两次确认）、选填手机号与邮箱；服务端通过 Bean Validation + BCrypt 校验并写入 `sys_user`，**不写入 `sys_user_role`**，表单中伪造的 `roleIds`/`status` 等字段不会被绑定。
- **待管理员分配：** 未分配角色的账号登录会被 `AuthServiceImpl` 拒绝，提示“账号未分配角色或角色已停用，请联系管理员”，不会建立登录会话；管理员在“系统管理 → 用户管理”中看到“待分配角色”标识与“分配角色”按钮，打开编辑弹窗勾选角色并保存（`POST /api/system/user/edit`，需 `system:user:edit`），用户即可登录且只看到该角色被授权的菜单和操作。
- **隔离机制：** 菜单由 `sys_user_role → sys_role_menu → sys_menu` 动态加载；页面按钮由 `loginUser.hasPerm(...)` 控制显示，前端脚本由 `AQ_PERMS` 控制；后端页面与接口均通过 `PermissionInterceptor` 校验 `@RequiresPerm` / `@RequiresAnyPerm`，读权限（`list`/`query`）与写权限（`add`/`edit`/`delete`/`enable`/`execute`/`dispatch`/`finish`/`start`/`import`/`export`/`replay`/`handle`）分离，越权页面返回 403 提示页、越权接口返回 HTTP 403 + `Result(403)`。
- **角色读写划分：**
  | 角色 | 只读范围 | 读写范围 |
  |---|---|---|
  | `admin` 系统管理员 | 全部模块与系统管理 | 全部功能（代码走 `*:*:*`） |
  | `planner` 生产计划员 | 基础资料（物料/BOM）、库存批次、工艺路线、统计分析 | 生产订单、生产工单、派工任务 |
  | `warehouse` 仓储管理员 | 基础资料（物料/BOM）、生产工单、物料库存、库存流水查询/导出 | 库存批次入库/修改、备件目录维护 |
  | `process` 工艺数据员 | — | 组织/员工/工位/物料/BOM、工序/工艺路线/路线工序/工序工站维护 |
  | `operator` 车间操作员 | 故障诊断、设备故障查询、采集记录查询 | 生产报工、上岗登记/下岗、采集记录补录/回放、故障上报 |
  | `qc` 质检员 | 生产工单、成品率与统计分析 | 残次品、违规记录、异常工序处理 |
  | `repair` 设备维修员 | 故障诊断、保养记录、设备故障查询 | 设备台账、保养计划/执行、维修派工/开工/完工、备件目录维护 |

### V3.0 深度测试整改（V3-01～V3-06，2027-01-02）

| 编号 | 问题 | 整改结果 |
|---|---|---|
| V3-01 | 工单列表“修改”请求 `GET /api/production/work-order/{id}` 返回 404 | `static/js/production/workOrder.js` 的 `openEdit` 改为请求正确路径 `/api/production/workOrder/{id}`；旧错误路径由统一错误处理返回 404 `Result` |
| V3-02 | `GET /logout` 不带 CSRF 也能注销 | `AuthController.logout` 改为仅接受 `POST /logout`（GET 返回 405），顶栏退出改为带隐藏 `_csrf` 的 POST 表单；`WebMvcConfig` 将 `/logout` 从公开路径移除，退出必须经过登录态与 CSRF 校验 |
| V3-03 | 无条件信任 `X-Forwarded-For` 首值 / `X-Real-IP`，可伪造 IP 触发锁定、绕过限流、污染审计 | 新增 `ClientIpResolver`，`AuthController`、`LogAspect`、`RegisterController` 统一使用。默认 `aquames.security.trusted-proxies` 为空，只使用 `remoteAddr`，不采信任何代理头；配置可信代理 IP/CIDR（`AQUAMES_TRUSTED_PROXIES`）后，从 `X-Forwarded-For` 右向左跳过可信代理取首个不可信地址，全为可信代理时回退 `remoteAddr`；`X-Real-IP` 仅在直连对端为可信代理且无 XFF 时使用 |
| V3-04 | 未知 `/api` 路由返回 Spring 默认 JSON（timestamp/status/error/path） | 新增 `AppErrorController` 接管 `/error`：对 `/api/**` 或 Accept JSON 的请求返回 HTTP 404/405/500 等对应状态 + 统一 `Result{code,message}`；普通页面仍渲染 `error/403`、`error/404`、`error` 模板 |
| V3-05 | 密码最小长度 6 且允许 `123456` 等弱口令；HTTP 部署无 HSTS / Secure Cookie | 新增 `PasswordPolicy`：新密码 8-32 位、必须同时含字母和数字、禁止空白字符/常见弱口令字典/包含登录账号，已接入注册、管理员新增用户、管理员重置密码、个人自助改密；管理员重置密码不再允许留空或默认 `123456`；所有前端密码提示与校验同步。新增 `application-prod.yml`：`prod` profile 开启 `server.servlet.session.cookie.secure=true` 与 `aquames.security.hsts-enabled=true`，HTTPS 请求或开启开关时 `SecurityHeaderFilter` 输出 `Strict-Transport-Security: max-age=31536000; includeSubDomains`；本地 HTTP 默认不启用 Secure/HSTS，避免影响本机调试 |
| V3-06 | 公开 `/register` 无限流、验证码、邮箱验证或开关，可批量注册垃圾账号 | 新增 `RegisterGuard`：`aquames.register.enabled`（`AQUAMES_REGISTER_ENABLED`，默认 `true`）控制注册开关；同一 IP 在 600 秒窗口内最多提交 5 次（`ip-max-per-window`、`window-seconds`），超限锁定 600 秒（`lock-seconds`），返回 HTTP 429 与剩余秒数提示。关闭开关时 `GET/POST /register` 重定向 `/login?registerDisabled=1`，登录页隐藏“立即注册”并提示未开放。注册成功与失败尝试均写入 `sys_oper_log`（标题“用户注册”、含来源 IP、状态、失败原因，不记录密码） |

> V3.0 深度测试整改验证（2027-01-02）：新增单元测试 `PasswordPolicyTest`、`ClientIpResolverTest`、`RegisterGuardTest` 共 15 项全部通过；`test_v3_fixes.py` 57 项 HTTP 断言全部通过（覆盖 V3-01～V3-06 及前端同步检查）；原 `test_register.py` 28 项注册与角色隔离回归全部通过；另以 `--spring.profiles.active=prod --aquames.register.enabled=false` 在 8081 端口启动验证：响应带 HSTS、`JSESSIONID` 带 `Secure`、登录页隐藏注册入口、`GET/POST /register` 均被拦截并跳转提示页。演示种子账号密码仍保持 `123456`，不影响课堂演示登录。上述整改已全部纳入 **V3.1 正式版（AquaMES 3.1.0）**。

### V4.0 正式版特色功能（2027-01-02，AquaMES 4.0.0）

1. **角色化生产指挥台（`/index`，登录即可访问）**
   - 后端 `/api/dashboard/overview` 完全按当前登录用户权限实时裁剪，前端只渲染服务端返回内容；`admin`、`planner`、`warehouse`、`process`、`operator`、`qc`、`repair` 七类角色分别返回 6 / 5 / 3 / 2 / 3 / 4 / 2 张 KPI 卡片（预警、工单、成品率、低库存、残次、设备待办、工艺基础数据等）。
   - 图表使用本地 ECharts：最近 7 个有报工记录的生产日报工/成品率趋势（有 `prod:report:list` 等报工或统计读权限即可见）、工单状态分布（`prod:wo:list` / `stat:progress:list`）、残次品类型分布（`qms:defect:list` / `stat:defect:list`）；“最近操作动态”仅 `system:log:list` 可见。
   - 页面同时展示当前用户可见的未读/高优先级预警前 6 条与“预警中心”入口，以及按权限生成的最多 8 个快捷入口（`admin` 固定 8 项常用管理入口）。
2. **规则预警中心（`/alert`，`alert:list`，7 个角色均已授权）**
   - 7 条可解释实时规则，全部复用现有业务表与统计视图，不新增数据库业务表：
     - 库存低于安全库存（`v_material_stock.stock_flag='低于安全库存'`）；
     - 工单逾期未完工（`v_wo_progress` 状态 1/2 且计划结束早于当前时间）；
     - 保养计划到期（`eqm_maintenance_plan` 状态 1/2 且 `next_date <= CURDATE()`）；
     - 设备故障待派工（`eqm_fault_report.status=0`）；
     - 残次品待处理（`qms_defect.handle_status=0`）；
     - 异常工序未关闭（`qms_abnormal_process.handle_status IN (0,1)`）；
     - 账号登录异常（`sys_oper_log` 近 24 小时同一账号 + 来源 IP 登录失败 ≥ 5 次）。
   - 预警内容在服务端按当前用户业务读权限过滤（库存需 `stat:stock:list` 或 `inv:batch:query`；工单需 `prod:wo:list` 或 `stat:progress:list`；保养需 `eqm:plan:list` 或 `eqm:repair:list`；故障需 `eqm:fault:list` 或 `eqm:repair:list`；残次需 `qms:defect:list`；异常需 `qms:abnormal:list`；登录异常需 `system:log:list`），当前演示数据下各角色可见预警总数为 admin 12、planner 7、warehouse 7、process 0、operator 1、qc 3、repair 3。
   - 个人已读（`ACK`）/忽略（`IGNORED`，24 小时自动失效）/恢复未读按“用户 + 预警业务键”独立持久化到本地 JSON 文件（`aquames.alert.state-file`，默认 `data/alert-state.json`，已加入 `.gitignore`；30 天自动清理，读写失败自动降级为进程内存）。`POST /api/alert/ack|ignore|restore` 需 CSRF，并校验该预警对当前用户可见，否则返回业务码 404。
3. **成品“一物一码”签名溯源与打印报告**
   - 质量追溯页 `/statistics/trace` 新增第三个页签“成品溯源码”：选择成品生产工单后调用 `GET /api/statistics/trace-code?woNo=...`（`stat:trace:query`）生成签名 token、二维码 URL 与公开追溯链接；`GET /api/statistics/trace-code/qr?woNo=...` 返回 PNG 二维码，`download=true` 带附件下载。
   - token 采用 `base64url(工单号) + "." + base64url(HMAC-SHA256(工单号) 前 16 字节)`，密钥配置 `aquames.trace.secret`（环境变量 `AQUAMES_TRACE_SECRET`，默认开发串仅用于本地演示，部署前请覆盖）；二维码由 ZXing 3.5.3 纯 Java 本地生成，不访问外部网络。
   - 公开只读追溯页 `GET /trace/{token}`（已加入 `WebMvcConfig.PUBLIC_PATHS`，无需登录、无写操作）由 `PublicTraceServiceImpl` 组装白名单脱敏数据：产品、批次、工单状态、工艺路线、工序进度、原料/包材批次、报工（不含员工姓名）、工序工位与设备、质量摘要与残次品列表（不含内部备注、责任人和客户信息）；无效或篡改 token 返回 HTTP 404 页面 `trace/invalid`。
   - 页面适配手机端，提供“打印追溯报告”按钮与 `@media print` 打印样式；从内部页“打印追溯报告”打开 `?print=1` 时自动调起打印对话框，可输出 A4 脱敏追溯报告。
4. **验证记录（2027-01-02）**
   - `mvn test`：22 项测试全部通过（原有 16 项 + 新增 `AlertStateStoreTest` 2 项、`TraceCodeServiceTest` 4 项）；`mvn -DskipTests clean package` 成功生成 `target/aquames.jar`（约 39 MB）。
   - `test_v32.py`：133 项 HTTP 断言全部通过，覆盖 7 个角色登录与首页/预警页 200、各角色 KPI 数量与权限裁剪（非管理员无最近日志、未授权图表为空）、预警统计/状态流转/个人状态隔离/CSRF 拒绝/不可见预警 404、溯源码生成/二维码 PNG 与下载头/公开页免登录 200/打印模式/篡改与随机 token 404/角色接口 403/原追溯接口回归。
   - 数据库：`sys_menu` 137 条、`sys_role_menu` 292 条（500/510 已授权角色 1～7），表/视图/触发器数量保持 36 / 5 / 2；当前服务已按 V4.0 重启并监听 8080。

## 2. 开发环境（本机已配置）

| 组件 | 版本 | 安装位置 | 说明 |
|---|---|---|---|
| JDK | Temurin 8 (1.8.0_514) | `D:\dev\jdk8` | 用户环境变量 `JAVA_HOME=D:\dev\jdk8`；`D:\dev\jdk8\bin` 已加入用户 PATH |
| Maven | 3.9.16 | `D:\dev\apache-maven-3.9.16` | 阿里云镜像，本地仓库 `D:\maven\repository`；用户变量 `MAVEN_HOME` |
| IDEA | IntelliJ IDEA Community 2025.3 | `D:\dev\idea\bin\idea64.exe` | 桌面/开始菜单已有快捷方式；首次打开选择工程根目录 `AquaMES`，Project SDK 选 `D:\dev\jdk8` |
| MySQL | 8.4.9（服务名 `MySQL`，端口 3306） | `D:\MySQL\server` | 库 `aquames`，字符集 `utf8mb4 / utf8mb4_general_ci` |
| 数据库账号 | `aquames` / `aquames123` | 仅本地开发用 | 只对 `aquames.*` 有权限；正式部署请改密并写入 `application-local.yml` |
| Git | 2.55 | 系统安装 | 分支 `main`（稳定）/ `dev`（集成）/ `feature/Wxx-*` |

> 说明：系统里还装有 JDK 25（Oracle javapath），`java -version` 在普通命令行里可能仍显示 25，不要用它编译本项目。Maven 会读取用户变量 `JAVA_HOME` 使用 JDK 8；IDEA 里手动把 Project SDK 设为 `D:\dev\jdk8`；命令行启动请用根目录的 `run.bat`。

### 首次启动

```bat
:: 方式一：双击 / 命令行运行（已固定 JAVA_HOME 与 Maven 路径）
run.bat

:: 方式二：自己先设好 JAVA_HOME 后
mvn spring-boot:run

:: 方式三：IDEA 打开工程根目录，运行 com.aquames.AquaMesApplication
```

启动后访问 <http://localhost:8080/login>，使用初始化账号登录（密码均为 `123456`）：
`admin`（系统管理员，全部权限）、`planner`（计划员）、`warehouse`（仓库员）、`process`（工艺员）、`operator`（操作工）、`qc`（质检员）、`repair`（维修工）。
也可访问 <http://localhost:8080/>，未登录会被重定向到登录页；登录页点击“立即注册”或直接访问 <http://localhost:8080/register> 可自助注册账号，注册后需管理员在“系统管理 → 用户管理”中分配角色才能登录。

> W07 已验证内容：BCrypt 登录与停用校验、RBAC 用户/角色/菜单（含授权树自动补全祖先、admin 保护）、数据字典（类型/数据、样式类名、启停用过滤）、操作日志（`@OperLog` 自动记录、密码脱敏、失败留痕、CSV 导出带 UTF-8 BOM）；页面与接口均按权限标识拦截（页面 403 提示页、接口 `Result(403)`）。
> W08 已验证内容：组织六级树（根唯一、父子类型校验、ancestors 子树维护、删除引用检查）、员工档案（工号/卡号唯一、默认工位同步主岗绑定、删除清理）、员工工位绑定（主岗唯一且与员工默认工位双向同步）、物料产品、BOM（草稿/启用/停用，整体保存明细，启用自动停用同产品旧版，启用禁改删）、库存批次（入库自动批次号 `B<日期>-NNN` 与采购入库流水 `IN-`、库存调整写调整流水 `ADJ-`）、库存流水查询与 CSV 导出（UTF-8 BOM）、设备台账（安装位置限工位）；8 个业务页面对应角色权限实测通过。
> W09 已验证内容：工序管理（编码唯一、标准工时/必检/排序、被路线/工站/生产/质量引用时禁删）、工艺路线（产品须为成品、产品+版本唯一、草稿/启用/停用，启用需至少一道工序且工序均启用，启用自动停用同产品旧版、启用状态禁改删及禁调明细）、路线工序（顺序号路线内唯一、工序不可重复、工时/必检缺省继承工序、修改不可更换所属路线或工序）、工序工站（工站须为组织第 5 级工站、联合主键防重复、采集设备可空、采集方式 0~3）；4 个页面及对应角色权限实测通过。
> W10 已验证内容：模拟订单（手工/CSV/JSON 导入、500 条上限、逐行校验部分成功、草稿修改、状态取消不物理删除）、生产工单（草稿按 BOM 展开物料需求并按路线展开 6 道工序、计划数量校验、修改重算、删除草稿、发布前缺料清单校验与整单回滚、FIFO 扣减并写 3 笔工单出库流水、库存不足整单回滚；发布/完工确认/关闭归档状态机，全部工序完工才可确认，未处理残次品或未关闭异常阻止归档）、派工（工位工站工序配置、员工工位绑定、可派数量上限、待接单→进行中→已完成/已取消，首次接单自动推动工序/工单/订单进入生产中）、上岗（卡号或员工登记、未知卡号生成异常记录、重复上岗/重复未知卡号拦截、绑定工位校验、下岗工时计算）、报工（工位/工站/员工校验、片数校验、累计不超计划、原子更新工序完工/合格/残次、完工同步派工、删除报工重算并回退工序状态、完工确认后汇总取末道工序）；6 个页面、对应角色权限与 168 项接口/业务断言全部通过。
> W11 已验证内容：残次品管理（单号服务端生成 `DFyyyyMMddNNN`、仅可关联已发布/生产中/已完工工单且工序属于该工单、责任员工/上报人在职校验、数量不超过该工单工序累计报工总片数、待处理→已处理/已报废、仅待处理可删除）、违规记录（工单/启用工站/在职员工校验、记录人缺省取当前账号绑定员工、按工站名称/员工/类型/状态/日期筛选、处理结果必填、仅待处理可删除）、异常工序（工序属于工单、发现人在职校验、0 待处理→1 处理中→2 已关闭、允许直接关闭、关闭必须填写处理结果并记录关闭时间、关闭后不可再处理）、质量记录工单/当前员工选项接口；3 个页面、对应角色权限与 131 项接口/业务断言全部通过。
> W12 已验证内容：保养计划（设备停用/报废拦截、周期 1~3650 天、有上次保养日期时下次日期必须等于上次+周期并自动计算、启用且下次日期≤今天自动标记到期、计划状态 0 停用/1 启用/2 已到期、停用不可执行、已有保养记录禁删）、保养执行（生成保养记录并回写上次/下次日期与状态，保养结果限合格/不合格/需复检、费用非负、日期不晚于今天、执行保养不改设备状态）、保养记录只读查询（设备/计划/执行人/结果/日期筛选与日期区间校验）、故障上报（设备非停用/报废、同一设备只允许一张处理中故障单、单号 `FRyyyyMMddNNN`、上报人缺省取绑定在职员工、admin 未绑定须手选、上报时间不晚于当前时间、严重级 1~3）、维修派工（故障 0→1→2→3→4 与派工单 0→1→2→3 并行状态机；派工写派工单并置设备 1 维修中；仅未开工可改派，原单置 3 并记原因、新单记“改派自 原单号”，新维修人不能同原维修人且须为在职并绑定启用账号员工；开工写开始时间；完工必须填写维修措施与处理结果并写备件/工时/结果，完工后设备 1→0；关闭归档登记故障 4 与派工单 3，重复/越级操作拒绝）；4 个页面、对应角色权限与 146 项接口/业务断言全部通过。
> W13 已验证内容：采集记录分页查询（工位/设备关键字、类型、来源、状态、日期区间与严格日期校验、分页）、手工补录（卡号/重量/盘数解析与规范化、raw 与 parsed 一致性校验、工位须为正常工位且设备非停用/报废、从站 1~247 与寄存器 0~65535、采集时间缺省当前且不晚于当前时间、严格拒绝 2026-02-30 等非法日期、来源 3 状态 0）、CSV 回放（UTF-8/GBK 自动识别与 BOM、双引号转义、中英文表头别名、按编码/名称解析工位设备、结构错误行跳过、仅原始值解析失败行仍入库 status=1、单次 1000 行上限、来源 2）、采集配置（`enabled=false`、串口参数、3 个从站映射与解析规则、统计口径）、立即轮询（无硬件时 3 个从站均返回串口 COM1 打开失败且不写记录、运行状态计数与摘要、默认不自动轮询）、操作日志记录；2 个页面、对应角色权限（admin 全部；operator 采集记录查询/补录/回放，无配置；其余角色无权）与 161 项接口/业务断言全部通过。
> W14 已验证内容：统计查询统一只读 5 个数据库视图（`v_emp_yield`/`v_wo_progress`/`v_material_stock`/`v_order_wo_summary`/`v_defect_summary`），人员绩效与工单/批次追溯只读业务表，不写业务数据也不记 `@OperLog`。成品率页按员工/工单/日期过滤，前端汇总综合成品率并绘制 ECharts 柱状图；工单进度、物料库存、订单工单汇总、残次品汇总均提供分页筛选、KPI 汇总与 ECharts 图表（订单汇总含数量柱+完工率线双轴，残次品含缺陷类型饼图与明细柱图，库存为可用/安全库存对比）；人员绩效按日期区间、工号/姓名、组织过滤，统计上岗次数/在岗中人数/上岗时长/报工片数/成品率，汇总卡整体成品率按“成品片数÷总片数”而非简单平均；质量追溯提供按工单（基本信息+BOM 物料需求+批次出库流水+工序进度+报工+残次品+异常工序+违规记录）与按批次（批次信息+关联领用工单+全部库存流水）双面板，支持从工单进度页跳转。日期参数严格按 `uuuu-MM-dd` 校验并拒绝 2026-02-30 等非法日期，区间反序提示“开始日期不能晚于结束日期”。7 个页面、对应角色权限（admin 全部；planner 除成品率外全部统计；warehouse 仅物料库存；qc 成品率+工单进度/残次品汇总/追溯/绩效；operator/process/repair 无统计权限）与 297 项接口/业务断言全部通过；测试后已重置演示库并重启验证。
> W16 已验证内容（2026-12-30）：在候选包上对 W08～W14 全部回归脚本逐项重跑（每轮先重置演示库并重启应用），并新增跨模块端到端联调：W08 48、W09 87、W10-A 53、W10-B 115、W11 131、W12 146、W13 161、W14 297、W16 端到端 47，合计 1085 项断言全部通过（列表/接口/权限/业务规则与只读统计均无失败）。端到端链路以新订单 `PO-W16-E2E`（10 件）走通“订单→工单草稿展开 6 工序/3 物料→发布按 FIFO 扣减三批库存并写 3 笔出库流水（合计 -20.804）→派工并开工→刷卡上岗/下岗→6 道工序报工（末道 10/8/2）→完工→质量残次品 2 条（3 件，分别已处理/已报废）、违规 1 条、异常工序 1 条→设备 EQ004 故障上报→立即派工→维修完工关闭→采集补录 1 条卡号记录”；随后 `/api/statistics/trace` 返回 3 物料/3 流水/6 工序/6 报工/2 残次/1 异常/1 违规，工单进度 100%，订单汇总计划/完工 10/10、平均完工率 100%，成品率 11 行汇总 1040/1005/35，绩效汇总 1040/1005/35、综合成品率 96.63%；同时校验全部 38 个业务菜单页面和 42 个页面引用的本地 JS 均返回 200、7 个角色账号均可登录进入工作台。W16 发现并修复 1 项缺陷 D-W16-01（详见 `docs/W16-integration-and-defect-list.md`）：`LocalDateTime.now()` 带纳秒写入 MySQL `DATETIME(0)` 发生秒级进位时，设备故障“上报→立即派工”或上岗“签到→立即下岗”会被误判为“派工时间不能早于故障上报时间”/“下岗时间必须晚于上岗时间”；在设备维修与上岗服务统一以 `withNano(0)` 截断到秒后再写入与比较，W12 由修复前 138/8 变为 146/0。测试后已重置演示库、重启候选包并验证登录与主要页面 200。
> 截至 W16 全部业务菜单（W08～W14）均已开放；普通角色访问未授权菜单仍显示 403 提示页。候选发布版由 `dev` 合入 `main` 并打标签 `v1.0-rc`。
> 重置演示库可执行 `db\run_all.bat`（会重建全部表/视图/触发器并恢复初始化数据）。

### 建库 SQL（已执行）

```sql
CREATE DATABASE IF NOT EXISTS aquames DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE USER IF NOT EXISTS 'aquames'@'localhost' IDENTIFIED BY 'aquames123';
CREATE USER IF NOT EXISTS 'aquames'@'%' IDENTIFIED BY 'aquames123';
GRANT ALL PRIVILEGES ON aquames.* TO 'aquames'@'localhost';
GRANT ALL PRIVILEGES ON aquames.* TO 'aquames'@'%';
FLUSH PRIVILEGES;
```

## 3. 目录结构

```text
AquaMES
├── pom.xml                       Spring Boot 2.7.18 + MyBatis 2.3.2 + PageHelper 1.4.7 + Druid 1.2.23 + mysql-connector-j 8.3.0
├── run.bat                       开发启动脚本（固定 JDK 8）
├── db/                           数据库脚本：01～08 + run_all.bat + README.md
├── src/main/java/com/aquames
│   ├── AquaMesApplication.java
│   ├── common/                   Result、PageResult、PageQuery、BaseEntity、BusinessException、Constants、DateUtils
│   ├── framework/
│   │   ├── annotation/           @RequiresPerm、@OperLog
│   │   ├── config/               WebMvcConfig、MybatisConfig、PasswordConfig（BCrypt）
│   │   ├── controller/           ErrorPageController（/error/403 等错误页）
│   │   ├── exception/            GlobalExceptionHandler
│   │   ├── interceptor/          LoginInterceptor、PermissionInterceptor
│   │   └── security/             LoginUser、SecurityUtils
│   └── module/
│       ├── system/               W07 公共平台
│       │   ├── aspect/           LogAspect（@OperLog 切面：参数脱敏、耗时、成功/失败留痕）
│       │   ├── controller/       AuthController、UserController、RoleController、MenuController、DictController、LogController
│       │   ├── service/          AuthService、UserService、RoleService、MenuService、DictService、OperLogService 及 impl
│       │   ├── mapper/           8 个 Mapper 接口（加 @Mapper，XML 放 resources/mapper/system/）
│       │   ├── entity/           SysUser、SysRole、SysMenu、SysUserRole、SysRoleMenu、SysDictType、SysDictData、SysOperLog
│       │   ├── dto/              Query/Save DTO、RoleAuthDTO、LogQueryDTO 等
│       │   └── vo/               UserVO、OrgOptionVO、MenuTreeVO、RoleAuthVO
│       ├── base/                 W08 基础资料与 BOM（组织/员工/工位/物料/BOM）
│       ├── inventory/            W08 库存查询（批次/流水）
│       ├── equipment/            W08 设备台账 / W12 设备管理（保养计划、保养记录、故障上报、维修派工）
│       ├── process/              W09 工艺管理（工序/路线/路线工序/工序工站）
│       ├── production/           W10 生产管理（模拟订单/生产工单/派工/上岗/报工）
│       ├── quality/              W11 质量管理（残次品记录/违规记录/异常工序）
│       ├── collection/           W13 数据采集（采集记录查询/手工补录/CSV 回放/Modbus 轮询/解析器/采集配置）
│       ├── dashboard/            V4.0 角色化生产指挥台（首页聚合接口、按权限裁剪 KPI/图表/快捷入口/日志）
│       ├── alert/                V4.0 规则预警中心（实时规则、个人状态 JSON 存储、/alert 页面）
│       └── statistics/           W14 统计与追溯（YieldController、StatisticsController、TraceController、StatisticsService、StatisticsMapper、DTO/VO）；V4.0 新增 TraceCodeService/PublicTraceService/PublicTraceController（/trace/{token} 与二维码 PNG）
├── src/main/resources
│   ├── application.yml           数据源、MyBatis、PageHelper、Thymeleaf、日志（默认 include collect 配置）
│   ├── application-collect.yml   数据采集配置（串口/从站映射；aquames.collect.enabled 默认 false 不自动轮询）
│   ├── mapper/                   MyBatis XML（system/ 等各模块 Mapper 映射，W14 新增 statistics/StatisticsMapper.xml）
│   ├── static/
│   │   ├── css/app.css
│   │   ├── js/                   aquames.js 公共工具；system/user|role|menu|dict|log.js
│   │   └── lib/                  bootstrap 5.3.3 / bootstrap-icons 1.11.3 / jquery 3.7.1 / echarts 5.5.1（本地化，断网可用）
│   └── templates/
│       ├── login.html            登录页
│       ├── index.html            工作台
│       ├── error.html            通用错误页
│       ├── error/                403.html、404.html
│       ├── layout/               main.html（head/topbar/scripts 片段）、menu.html（按权限动态菜单）
│       ├── alert/                V4.0 list.html（风险预警中心）
│       ├── trace/                V4.0 public.html（公开脱敏追溯/打印页）、invalid.html（无效追溯码 404）
│       └── system/               user/、role/、menu/、dict/、log/ 列表页
└── src/test/java/com/aquames     AquaMesApplicationTests（上下文冒烟测试）及 V4.0 新增 AlertStateStoreTest、TraceCodeServiceTest
```

## 4. 编码约束（摘自《设计规格说明书》）

- 根包 `com.aquames`；业务包 `com.aquames.module.<域>.<层>`，层固定为 controller / service / mapper / entity / dto / vo。
- 类名：`XxxController`、`XxxService`、`XxxServiceImpl`、`XxxMapper`、`Xxx`（实体）、`XxxQueryDTO`、`XxxSaveDTO`、`XxxVO`、`XxxVOList`。
- URL：页面 `/模块/实体/动作`（kebab-case），JSON `/api/模块/实体/动作`；统一返回 `Result{code,message,data}`，分页 `PageResult{total,pageNum,pageSize,list}`。
- 表名 `模块前缀_实体`，字段 snake_case；状态值用整数并在 `Constants` 中定义。
- 密码 BCrypt 存储（`spring-security-crypto` 已引入）；禁止明文密码、禁止拼接 SQL（统一 `#{}`）。
- 关键操作加 `@RequiresPerm("模块:实体:动作")`（如 `prod:wo:publish`）；登录后写入 Session（`Constants.SESSION_USER`）。
- 数据库脚本（`db/`，执行顺序）：`01_schema_sys.sql` → `02_schema_base.sql` → `03_schema_inv_prc.sql` → `04_schema_prod.sql` → `05_schema_qms_eqm_col.sql` → `06_view.sql` → `07_trigger.sql` → `08_init_data.sql`；一键执行用 `db\run_all.bat`，说明见 `db/README.md`。

## 5. Git 规范

- 分支：`main`（稳定可演示）/ `dev`（日常集成）/ `feature/Wxx-模块名`（功能分支，合并前 rebase dev）。
- 提交信息：`类型(模块): 简述 [W编号]`，如 `feat(production): 工单创建与库存 FIFO 扣减 [W10]`。类型：feat / fix / docs / style / refactor / test / chore。
- 每次提交只做一件事；数据库脚本变更与对应代码同一次提交；不提交 `target/`、`.idea/`、本地密码。

## 6. 已拍板口径（2026-12-30）

1. **库存扣减时机：发布时扣减。** 创建工单只校验并生成草稿（`wo_status=0`），不扣库存、订单保持 `0 待下工单`；`publish` 时在同一事务内：校验 BOM/路线启用 → 再校验库存（不足则拒绝并返回缺料清单）→ 按 `in_time, batch_id` 升序 FIFO 扣减并写 `inv_transaction(biz_type=2, qty_change<0)` → 回写 `prod_wo_material.allocated_qty/status=1` → 工单置 1、写 `publish_by/published_time` → 订单置 1。修改/删除草稿只重算或级联删除需求与工序明细，不动库存；删除草稿后按该订单是否仍有有效工单（1/2/3）回写订单状态，无则回 `0`。
2. **设备改派：`eqm_repair_order.fault_id` 建普通索引 `idx_eqm_repair_fault`，去掉 UNIQUE。** 改派时原单置 `3 已关闭`（记录改派原因）再新建派工单；“同一故障单只允许一张未关闭维修单（status ∈ 0/1/2）”由 Service 层校验。
3. **复合唯一以索引清单为准。** 字段行里下列“唯一索引”改为“—（见复合唯一索引）”，建表用复合唯一：`uk_bas_bom_prod_ver(product_id, version)`、`uk_bas_bom_item(bom_id, material_id)`、`uk_prc_route_prod_ver(product_id, version)`、`uk_prc_rp_seq(route_id, seq_no)`、`uk_prc_rp_proc(route_id, process_id)`、`uk_prod_wom(wo_id, material_id)`、`uk_prod_wop_seq(wo_id, seq_no)`。
4. **W10 生产执行实现口径：** 工单草稿要求订单为 `0 待下工单` 且该订单不存在状态 0/1/2/3 的工单（比“仅统计 1/2/3”更严格，防止同一订单同时存在多张草稿）；订单取消为状态置 `4`，仅待下工单且无任何工单引用时可取消。派工默认 `0 待接单`，不推动工单开工；修改为进行中/已完成或首次报工时推动工序、工单、订单进入生产中。报工删除按剩余报工重算：累计小于计划且大于 0 为进行中，降到 0 回退未开始并清空开始时间。未知卡号上岗生成 `2 异常` 记录（员工为空、备注提示补绑），同一未知卡号未下岗前不可重复登记。订单 JSON 导入字段名大小写与下划线不敏感（`orderNo`/`order_no` 等均可）。
5. **W11 质量管理实现口径：** 质量记录仅可关联状态 1 已发布 / 2 生产中 / 3 已完工 的工单；残次品与异常工序的工序必须属于所选工单的工单工序；违规工站须为启用的工站（`org_type=5`，不含工位）。残次品单号由服务端按 `DF + yyyyMMdd + 3 位流水` 生成；残次品数量不得超过该工单工序累计报工总片数（取 `prod_wo_process.finish_qty`，由报工汇总维护），超出提示核对。上报人/记录人/发现人可在表单选择，未传时取当前账号绑定的在职员工；`admin` 未绑定员工须手动选择，异常工序处理人则可保留原处理人或当前账号绑定员工。残次品仅 0 待处理 → 1 已处理 / 2 已报废；违规记录仅 0 待处理 → 1 已处理（处理结果必填）；二者仅待处理状态可删除，已处理/已报废不可重复处理或删除，保留追溯并经操作日志留痕。异常工序流 0 待处理 → 1 处理中 → 2 已关闭（允许 0→2 直接关闭），关闭须有处理结果并写 `close_time`，关闭后不可再处理，不提供删除入口。菜单 `6400 成品率统计`（`qms:yield:query`）归 W14 切片成品率图表，W11 不提供其页面。
6. **W12 设备管理实现口径：** 故障单状态 `0 待派工 → 1 已派工 → 2 维修中 → 3 已完工 → 4 已关闭`；派工单状态 `0 已派工 → 1 维修中 → 2 已完工 → 3 已关闭`。派工时故障 0→1、设备置 `1 维修中`，仅故障 0 可派工；仅故障 1 且原派工单仍为 0 已派工（未开工）时可改派，改派新维修人不能与原维修人相同，原派工单置 3 且备注写“改派关闭：<原因>”，新派工单备注写“改派自 <原单号>”，故障与设备保持原状态；开工仅派工单 0 且故障 1，写 `start_time` 后派工单→1、故障→2；完工仅派工单 1 且故障 2，维修措施与维修结果必填（结果为空提示“维修报告未填写处理结果时不能完工”），写完工时间/更换备件/工时/结果，派工单→2、故障→3，设备为 1 时恢复 0 正常；关闭归档仅故障 3 且存在已完工未关闭派工单，派工单→3、故障→4，关闭不动设备。派工/改派可选维修人为**在职且绑定启用 `sys_user` 账号的员工**（岗位含“维修”优先），不限于 `repair` 角色，以支持改派演示；`admin` 未绑定员工，故障上报人/保养执行人缺省取当前账号绑定在职员工，未绑定时须手选。保养计划：设备停用/报废不可设计划，周期 1~3650 天，有上次保养日期时下次日期必须等于上次+周期（缺省自动算），无上次日期时下次日期缺省为今天+周期；状态只可设 0 停用/1 启用，查询与详情前将启用且下次日期≤今天自动标记为 2 已到期；已有保养记录的 plan 不可删除。执行保养：计划不可停用、设备不可停用/报废或维修中，保养结果仅“合格/不合格/需复检”，费用可空且非负，日期不可晚于今天，写保养记录并回写计划上次日期、下次日期（执行日+周期）与启用/到期状态；**执行保养不改变设备状态**。保养记录页只读（菜单仅 `eqm:record:list` 无按钮，暂不做临时保养新增入口）。故障上报：设备非停用/报废，同一设备同时只允许一张处理中（0/1/2）故障单，单号 `FR + yyyyMMdd + 3 位流水`，上报时间缺省当前时间且不可晚于当前时间+5 分钟；派工单号 `RP + yyyyMMdd + 3 位流水`。关闭归档复用 `eqm:repair:finish` 权限（菜单未设独立 `eqm:repair:close`）。按 FR-31 / UC-09“操作员上报故障”，`08_init_data.sql` 为 `operator` 追加菜单权限 `7000 设备管理`、`7400 故障上报`、`7401 故障上报按钮`（`sys_role_menu` 共 263 条），operator 仅可访问故障上报页及其列表/新增接口，其余设备页面与接口无权。
7. **W13 数据采集实现口径：** 直接使用既有 `col_record` 表、字典（`collect_type`/`collect_source`/`collect_status`/`collect_mode`）与菜单权限（`col:record:list/add/replay`、`col:config:list`），数据库脚本无需改动。解析规则与种子一致：原始值支持 `0x` 十六进制或十进制整数，卡号→十进制卡号（无单位，1~10 位且非零）；重量按 16 位寄存器克数 ÷1000 保留 3 位小数（kg，手工解析值上限 999.999）；盘数→整数（盘，0~999999999）。手工补录（source=3、status=0）只填解析值或原始值均可，两者同填时须一致；工位须为 `org_type=6` 且启用的工位，设备可空但非空时不得停用/报废，从站 1~247、寄存器 0~65535，采集时间缺省当前、不得晚于当前时间+5 分钟，日期时间按严格模式校验。CSV 回放（source=2）支持 UTF-8/GBK（含 BOM）、双引号转义、中英文表头别名与工位/设备按 ID/编码/名称解析，单次最多 1000 条；表头缺工位/类型/原始值（或解析值）列直接拒绝；结构校验失败行跳过计入 failCount，仅原始值解析失败行仍入库 `status=1`（parsed 为空、备注记录“原始值解析失败：…”、计入 parseFailCount 与 errors）；仅解析值列非法按行跳过。Modbus 轮询（source=1）使用 `jSerialComm 2.11.0`，功能码 03 读保持寄存器、CRC16 校验、读取超时 800ms；`application.yml` 默认 `spring.profiles.include: collect` 加载 `application-collect.yml`（COM1/9600/8/1/none，3 个从站映射：card 从站1 工位11 EQ005、weight 从站2 工位12 EQ001、count 从站3 工位17 EQ004），`aquames.collect.enabled=false` 默认只支持页面“立即轮询一次”，开启定时轮询需改为 `true` 或启动参数 `--aquames.collect.enabled=true`，轮询间隔 `poll-interval-ms=2000`。采集配置页“立即轮询一次”复用 `col:config:list` 权限（仅 admin 有配置页权限）；operator 可访问采集记录页并补录/回放，不能访问采集配置。W13 已重置演示库并重启应用验证（`col_record` 种子 5 条，admin `/collection/record`、`/collection/config` 200，operator `/collection/record` 200、`/collection/config` 403）。
8. **W14 统计与追溯实现口径：** 复用既有 5 个统计视图、菜单与 `sys_role_menu` 授权，数据库脚本无需改动；统计与追溯方法全部只读，不加 `@OperLog`、不写业务表。页面/接口权限严格沿用菜单种子：6400 成品率 `/quality/yield`（`qms:yield:query`，admin/qc），9100 工单进度 `/statistics/wo-progress`（`stat:progress:list`），9200 物料库存 `/statistics/stock`（`stat:stock:list`），9300 订单工单汇总 `/statistics/order-summary`（`stat:order:list`），9400 残次品汇总 `/statistics/defect`（`stat:defect:list`），9500 质量追溯 `/statistics/trace`（`stat:trace:query`），9600 人员绩效 `/statistics/performance`（`stat:performance:list`）；模板路径按菜单 `component`（`quality/yield/list`、`statistics/woProgress/list`、`stock/list`、`orderSummary/list`、`defect/list`、`trace/list`、`performance/list`），ECharts 使用本地 `static/lib/echarts/echarts.min.js`。日期参数为 `yyyy-MM-dd` 字符串，Service 用 `DateTimeFormatter.ofPattern("uuuu-MM-dd")` + `ResolverStyle.STRICT` 严格解析，错误提示“开始日期格式应为 yyyy-MM-dd”/“结束日期格式应为 yyyy-MM-dd”/“开始日期不能晚于结束日期”。成品率查询 `v_emp_yield`，按 `report_date`、`emp_id`、`wo_id` 过滤并按日期/工单/工号排序，返回全量列表不分页；前端汇总卡综合成品率按 `SUM(good)/SUM(total)*100` 保留 2 位（总片数 0 显示 `-`）。工单进度/物料库存/订单工单汇总/残次品汇总分页查询（PageHelper），同时提供 `/summary` 汇总接口，汇总与列表使用同一筛选条件；库存 `stockFlag` 仅接受空/“正常”/“低于安全库存”，其余拒绝；订单汇总 `avg_progress` 无工单时为 null（汇总 `AVG` 忽略 null，无数据时返回 null，前端显示“未下工单”/`-`）；残次品汇总 `recordCount` 为视图 `record_count` 合计（5 条），缺陷类型占比饼图与柱图按当前页明细聚合并明确标注“当前页”。人员绩效以 `bas_employee`（`status=0`）为主表 LEFT JOIN 组织，用相关子查询按 `prod_attendance.on_time`、`prod_report.report_time`、`qms_defect.report_time` 聚合，结束日期按 `< DATE_ADD(endDate, INTERVAL 1 DAY)`；考勤时长已下岗取 `work_hours`，在岗中（`status=0 AND off_time IS NULL`）按 `TIMESTAMPDIFF(SECOND, on_time, IFNULL(off_time, NOW()))/3600` 折算并保留 2 位；`yieldRate=good/total*100`（总片数 0 为 null），汇总整体成品率用总成品片数/总片数而非简单平均；页面与 README 注明仅课程数据分析、不计算工资，不返回 salary/payroll 字段。质量追溯按工单：基本信息 + BOM 物料需求 + `inv_transaction`（`biz_type=2 AND biz_no=woNo`）+ 工序进度 + 报工 + 残次品 + 异常工序 + 违规记录；空工单号提示“请输入工单号”，不存在提示“未找到工单：<工单号>”。按批次：批次基本信息 + 该批次全部库存流水（`operator_id` 左连接 `bas_employee` 取操作人）+ 关联领用工单（`biz_type=2` 流水关联 `prod_work_order`/`prod_order`/成品物料，领用量取 `ABS(qty_change)`）；空/不存在分别提示“请输入批次号”/“未找到批次：<批次号>”。W14 已重置演示库并重启验证（admin 7 个页面与接口均 200，`v_emp_yield` 5 行综合成品率 96.63%，`prod_work_order` 2、`prod_report` 5、`qms_defect` 5、`inv_transaction` 18、`col_record` 5 条种子及 `sys_oper_log` 仅保留登录日志，无统计类操作日志）。
9. **W16 集成联调与时间精度口径：** 本次 W16 不新增业务功能、不改数据库脚本与接口契约；全量回归沿用既有 W08～W14 断言口径，并补充一条真实 HTTP 端到端链路验证跨模块状态与统计追溯一致性。Java 侧写库并参与先后校验的“当前时间”统一截断到秒（`LocalDateTime.now().withNano(0)`），与 MySQL `DATETIME(0)` 对齐，避免写入时秒级进位造成同秒内后续操作的 `isBefore` 误判；改动范围仅 `MaintenanceServiceImpl`（故障上报/派工/开工/完工/关闭等）与 `AttendanceServiceImpl`（上岗/下岗）。W16 缺陷台账与候选发布检查项见 `docs/W16-integration-and-defect-list.md`；当前无未关闭的产品缺陷。
10. **V4.0 特色功能口径：** 为保持课程评分基线“36 表 / 5 视图 / 2 触发器”不变，三个特色功能均不新增数据库业务表：预警个人已读/忽略状态落本地 JSON 文件（`data/alert-state.json`，忽略 24 小时自动失效、30 天清理，文件异常降级内存）；指挥台与预警按“服务端按 `LoginUser.hasPerm` 裁剪、前端只渲染返回内容”实现，`/api/dashboard/overview` 仅要求登录，`/alert` 与 `/api/alert/*` 要求 `alert:list`；溯源码使用 HMAC-SHA256 截断 16 字节签名防止枚举，公开 `/trace/{token}` 仅返回 `PublicTraceVO` 白名单字段（不含员工姓名、客户与内部备注），公开路径与登录拦截器/权限拦截器白名单同步放行；`db/08_init_data.sql` 末尾追加 500 预警中心（目录）与 510 风险预警（`alert:list`），并授权角色 1～7。
