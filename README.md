# 7A 自媒体团队管理系统（media-team-manager）

个人选题：**7A 自媒体团队管理**（《Java EE 技术实验》课程项目，学号 `24110741059`，姓名：洪泽荣）。

## 技术栈（严格锁定 JavaEE 8 基线）

- **后端**：JavaEE 8（`javax.servlet.*`、`javax.servlet.jsp.*`、`javax.servlet.http.*`），不使用 `jakarta.*`
- **容器**：Apache Tomcat 9.0.x（不使用 Tomcat 10+）
- **运行与构建**：JDK 11（编译目标 1.8）+ Maven 3.9
- **数据库**：MySQL 8.0 + JDBC（`PreparedStatement`）
- **前端视图**：JSP + JSTL 1.2 / EL + 原生 CSS

## 核心功能与业务规则

1. **登录与统一过滤（`AuthFilter` / `LoginServlet` / `LogoutServlet`）**
   - 统一 UTF-8 编码、安全响应头与 Session 登录拦截，放行 `/login`、`/health` 与静态资源。
   - 演示账号：`admin / 123456`、`member / 123456`。
2. **团队总览看板（`DashboardServlet`）**
   - 统计在职成员、设备在库/借出数、累计实发薪资与进行中项目。
3. **人员管理（`MemberServlet` / `MemberService` / `MemberDao`）**
   - 成员增删改查、关键字与在职状态筛选，底薪非负校验。
4. **设备台账与借还（`EquipmentServlet` / `EquipmentService` / `EquipmentDao`）**
   - 资产编号唯一性校验；**仅“在库”状态设备允许借出**，借出或维修中的设备拒绝重复借出；**借出中设备禁止删除**。
5. **薪资核算与发放（`SalaryServlet` / `SalaryService` / `SalaryDao`）**
   - 自动计算 `实发 = 基本工资 + 绩效奖金 + 补贴 - 扣款`；**同一成员同一月份不允许重复生成工资单**；已发放工资单禁止删除。
6. **项目进度管理（`ProjectServlet` / `ProjectService` / `ProjectDao`）**
   - 支持按平台、阶段筛选，进度范围校验 `0~100`，切换为“已发布”时自动锁定进度为 `100%`。
7. **部署探活接口（`HealthServlet`）**
   - 提供 `GET /health`，实时校验 MySQL 连通性并返回 JSON 状态。

## 本地开发与独立部署

- 完整从零部署步骤（含 Docker Compose 与独立 Tomcat 9 两种方式、故障排查分支）见：[DEPLOY.md](DEPLOY.md)。
- 数据库初始化脚本：[sql/schema.sql](sql/schema.sql)
- 配置模板：[src/main/resources/db.properties.example](src/main/resources/db.properties.example)、[.env.example](.env.example)

## 配对部署验证

- **当前状态**：尚无搭档。
- 待后续分配配对搭档后，可按 [DEPLOY.md](DEPLOY.md) 执行独立克隆与验证，并在此补充搭档姓名、部署环境及 Issue/截图记录。
