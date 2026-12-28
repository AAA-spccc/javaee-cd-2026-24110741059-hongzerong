# AI 协作与人工审查记录（AI_LOG）

- **课程名称**：Java EE 及高级开发课程设计
- **项目名称**：7A 自媒体团队管理系统（`javaee-cd-2026-24110741059-hongzerong`）
- **学生姓名 / 学号**：洪泽荣 / `24110741059`
- **记录规范**：按课程《设计方案》L1/L2 分级管理要求，逐条记录实质性 AI 协作的时间、工具、目的、提示要点、产出摘要、人工采纳/修改情况，以及**未采纳的 AI 建议及原因**，并与仓库 Git 提交历史严格对应。

---

## 协作记录台账

### 记录 01：项目骨架、数据库脚本与基础 MVC 初始化（对应提交 `1823104`）
- **时间**：2026-11-14
- **使用工具**：Antigravity（Gemini 编程助手）
- **所属级别**：L2（须声明）
- **协作目的**：搭建符合 Java EE 8 基线的自媒体团队管理系统初始工程，完成 5 张表建表脚本及基础增删改查链路。
- **提示要点（Prompt 摘要）**：
  > “基于 Java EE 8（javax.servlet 4.0、JSP/JSTL 1.2、JDK 1.8 编译目标、MySQL 8 JDBC），设计一个包含团队成员、器材台账、月度薪资、视频项目进度的管理系统，生成建库 SQL 与初始 MVC 代码。”
- **AI 产出摘要**：
  - 生成了 `sql/schema.sql`（5 张表及演示数据）、`pom.xml`、5 个 Model 实体类、5 个 DAO、7 个 Servlet 与对应 JSP 页面。
- **人工采纳与修改情况**：
  1. 采纳了整体三层目录结构与 `PreparedStatement` 参数化查询骨架。
  2. 人工补充了 `sql/schema.sql` 中 `team_equipment`、`team_salary`、`team_project` 与 `team_member` 之间的外键级联策略（如设备/项目关联成员采用 `ON DELETE SET NULL`，避免误删离职成员历史台账；薪资记录采用 `ON DELETE CASCADE`）。
  3. 人工核对了 `pom.xml` 中 `javax.servlet-api:4.0.1` 与 `javax.servlet.jsp-api:2.3.3` 的 `provided` 作用域，避免打入 WAR 包与 Tomcat 9 冲突。
- **未采纳的 AI 建议及原因**：
  - **拒绝升级 Jakarta EE / Tomcat 10+**：AI 初次生成模板时默认建议使用 `jakarta.servlet.*` 依赖并推荐 Tomcat 10.1；因课程基线严格锁定 Java EE 8 + Tomcat 9（`javax.servlet.*`），若采纳会导致类加载失败（`NoClassDefFoundError`），故明确拒绝并固定使用 `javax.*`。

---

### 记录 02：配置外置化与部署探活接口改造（对应提交 `9c2dc49`、`ae9e865`、`db343ed`）
- **时间**：2026-12-16 18:46–18:52
- **使用工具**：Antigravity（Gemini 编程助手）
- **所属级别**：L2（须声明）
- **协作目的**：解决本地开发密码易硬编码的问题，增加容器健康检查探针 `/health` 与基础安全响应头。
- **提示要点（Prompt 摘要）**：
  > “重构 `DBUtil.java`，支持通过环境变量和 JVM 系统属性覆盖 `db.properties`；新增 `/health` JSON 健康检查接口校验 MySQL 连通性；在 `AuthFilter` 中补充基础防嗅探和防点击劫持响应头。”
- **AI 产出摘要**：
  - 给出 `DBUtil.resolveConfig()` 优先级读取方案、`HealthServlet.java` 以及 `AuthFilter` 安全响应头片段。
- **人工采纳与修改情况**：
  1. 采纳 `环境变量 > JVM 系统属性 > db.properties` 的三级配置解析逻辑，并人工补充 `db.properties.example` 模板文件。
  2. 在 `AuthFilter` 放行规则中人工加入 `path.equals("/health")`，防止 Docker/监控脚本探活请求被登录拦截重定向到 `/login`（返回 302 而非 200/503）。
- **未采纳的 AI 建议及原因**：
  - **未采纳删除 `db.properties` 默认回退值**：AI 建议彻底移除本地 `db.properties` 回退只保留环境变量；考虑到本地同学/评委若直接用 IDE/Tomcat 9 启动而不配环境变量会直接报错，保留了本地非生产默认回退并配合 `db.properties.example` 提示。

---

### 记录 03：引入 Service 业务规则层与状态机防线（对应提交 `a26736f` ~ `f50a1e7`）
- **时间**：2026-12-16 18:48–18:52
- **使用工具**：Antigravity（Gemini 编程助手）
- **所属级别**：L2（须声明）
- **协作目的**：将原本写在 Servlet 中的直接 DAO 调用重构为“Servlet → Service → DAO”三层架构，补齐核心业务规则防线。
- **提示要点（Prompt 摘要）**：
  > “为设备借还、月度薪资核算、项目进度和成员管理抽离 Service 层：要求防止重复资产编码入库、非在库设备禁止借出、借出中设备禁止删除、同成员同月禁止重复算薪、已发放工资单禁止删除、项目已发布自动置为 100%。”
- **AI 产出摘要**：
  - 生成了 `EquipmentService`、`SalaryService`、`ProjectService`、`MemberService` 及 DAO 查重方法（`existsByAssetCode`、`existsByMemberAndMonth`）。
- **人工采纳与修改情况**：
  1. 采纳全部 4 个 Service 类并在 Servlet 中捕获 `IllegalArgumentException`，写入 Session `flashError` 在公共页头 `header.jsp` 统一提示。
  2. 人工在 `EquipmentService.borrow()` 中补充了借用人必须在职（`!"在职".equals(borrower.getStatus())`）的校验，堵住了离职/休假人员仍可借走贵重器材的业务漏洞。
  3. 人工在 `SalaryService.createSalary()` 中增加 `.max(BigDecimal.ZERO)` 下限保护，防止扣款大于应发时算出负实发工资。
- **未采纳的 AI 建议及原因**：
  - **未采纳引入 Spring IoC 框架重构**：AI 建议引入 Spring Framework 管理 Service/DAO Bean；由于当前系统为轻量级原生 Java EE 8 工程，直接引入 Spring 会大幅改变项目结构并增加 XML/注解调试复杂度，暂不采纳（已记入架构决策记录 ADR-02）。

---

### 记录 04：Docker 容器化编排与 JSP EL 保留字故障排查（对应提交 `a60bc30` ~ `96bddab`）
- **时间**：2026-12-16 18:53–19:02
- **使用工具**：Antigravity（Gemini 编程助手）
- **所属级别**：L1 / L2（含人工排错）
- **协作目的**：编写多阶段 `Dockerfile`、`docker-compose.yml` 与 `DEPLOY.md`，并在 Tomcat 9 实测时排查页面报错。
- **提示要点（Prompt 摘要）**：
  > “编写基于 `maven:3.9-eclipse-temurin-11` 与 `tomcat:9.0-jdk11-temurin` 的多阶段 Dockerfile，配合 `mysql:8.0` 做 Compose 健康编排，并提供 PowerShell 部署探活脚本。”
- **AI 产出摘要**：
  - 生成了 `Dockerfile`、`docker-compose.yml`、`.env.example`、`scripts/verify_deploy.ps1` 和 `DEPLOY.md`。
- **人工采纳与修改情况**：
  1. **关键缺陷修复（提交 `96bddab`）**：AI 在早期生成的 `equipment.jsp` 的 `<c:forEach>` 中使用 `var="eq"` 作为循环变量名。部署到 Tomcat 9 实测访问 `/equipment` 时，JSP 编译期抛出 HTTP 500（`eq` 为 EL 表达式等于运算符的保留字）。**人工查看 Tomcat 日志定位后**，将 `equipment.jsp` 中全部 `var="eq"` 与 `${eq.*}` 替换为 `var="item"` 与 `${item.*}`，重新构建部署验证通过。
  2. 将 `docker-compose.yml` 宿主机 MySQL 映射端口默认设为 `3307`（而非 `3306`），避免与宿主机本机 MySQL 服务冲突。
- **未采纳的 AI 建议及原因**：
  - **拒绝在容器内直接内置静态 WAR 包**：AI 曾建议直接 `COPY target/*.war` 到单阶段镜像；改为两阶段构建以保证任何宿主机无需预装 Maven/JDK 即可通过 `docker compose up -d --build` 一键复现。

---

### 记录 05：课程设计仓库规范迁移与工程文档体系补全（对应本次提交）
- **时间**：2026-12-28
- **使用工具**：OpenCode（Gemini 4 Hydrogen）
- **所属级别**：L2（须声明）
- **协作目的**：按《Java EE 及高级开发课程设计》仓库命名与归档要求，将原仓库 `media-team-manager` 完整保留历史迁移至 `javaee-cd-2026-24110741059-hongzerong`，并按代码实际实现补齐需求文档、架构设计说明书、数据库设计说明书、接口清单、测试用例报告及本 AI 日志。
- **提示要点（Prompt 摘要）**：
  > “对照课程设计考核要点与当前源代码（`com.mediateam.*`、`sql/schema.sql`、`DEPLOY.md`），梳理并生成结构完整、可核查、与代码一致的需求规格说明书、架构与数据库设计文档、接口清单及测试报告，并同步 `db/schema.sql` 与仓库结构说明。”
- **AI 产出摘要**：
  - 梳理并输出 `docs/需求/需求规格说明书.md`、`docs/设计/架构设计说明书.md`、`docs/设计/数据库设计说明书.md`、`docs/设计/接口清单.md`、`docs/测试/测试用例与报告.md`，补充 `db/schema.sql` 并更新 `README.md`、`DEPLOY.md`。
- **人工采纳与修改情况**：
  1. 逐项核对文档中的类名、Servlet 路由、数据库字段、约束与业务校验提示，确保文档描述与 Java 源码 100% 一致（例如如实标注 `DashboardServlet` 当前直接调用 DAO 属于待重构项、`sys_user` 密码目前为演示明文待下一轮迭代加盐哈希）。
  2. 保留 `sql/schema.sql` 与新增 `db/schema.sql` 完全同步，兼顾已有 Docker Compose 挂载路径与课程 `db/` 目录规范。
  3. 使用本地 Maven 3.9.9 + JDK 11 重新执行 `mvn compile` 验证迁移后工程可正常编译。
- **未采纳的 AI 建议及原因**：
  - **未在本次迁移提交中直接重构登录密码加密与 `DashboardService`**：为避免在“仓库规范迁移核查”节点引入未经数据库同步验证的破坏性改动（如修改 `sys_user.password` 为哈希后导致原演示库无法登录），将此类代码增强规划到下一轮迭代（v0.3）按平台评语统一推进。
