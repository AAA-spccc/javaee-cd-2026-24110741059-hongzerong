# 7A 自媒体团队管理系统（javaee-cd-2026-24110741059-hongzerong）

> **《Java EE 及高级开发课程设计》项目仓库**  
> - **学生姓名**：洪泽荣  
> - **学号**：`24110741059`  
> - **个人选题**：7A 自媒体团队管理系统（原选题仓库 `media-team-manager` 迁移并规范化整改）  
> - **仓库地址**：`https://github.com/AAA-spccc/javaee-cd-2026-24110741059-hongzerong`

---

## 一、技术栈（严格锁定 Java EE 8 基线）

- **后端规范**：Java EE 8（`javax.servlet.*`、`javax.servlet.jsp.*`、`javax.servlet.http.*`），不使用 `jakarta.*`
- **Web 容器**：Apache Tomcat 9.0.x（不使用 Tomcat 10+）
- **运行与构建**：JDK 11（编译目标 `1.8`）+ Apache Maven 3.9
- **数据库与持久层**：MySQL 8.0 + JDBC（`PreparedStatement` 预编译防 SQL 注入）
- **前端视图**：JSP + JSTL 1.2 / EL + 原生 CSS
- **容器化交付**：Docker + Docker Compose（`mysql:8.0` + `tomcat:9.0-jdk11-temurin`）

---

## 二、核心功能与业务规则

1. **登录鉴权与统一过滤（`AuthFilter` / `LoginServlet` / `LogoutServlet`）**
   - 统一 UTF-8 请求/响应编码、安全响应头（`X-Content-Type-Options: nosniff`、`X-Frame-Options: SAMEORIGIN`）与 Session 登录拦截，放行 `/login`、`/health` 与 `/assets/` 静态资源。
   - 演示账号：`admin / 123456`（管理员）、`member / 123456`（普通成员）。
2. **团队总览看板（`DashboardServlet`）**
   - 聚合统计在职成员数、在库/借出设备数、累计实发薪资总额与进行中内容项目数。
3. **人员管理（`MemberServlet` / `MemberService` / `MemberDao`）**
   - 成员增删改查、关键字（姓名/岗位/小组）与在职状态筛选，校验姓名/岗位非空及底薪非负。
4. **设备台账与借还（`EquipmentServlet` / `EquipmentService` / `EquipmentDao`）**
   - 资产编号唯一性校验、设备状态机流转（`在库` / `借出` / `维修`）；**仅“在库”状态且借用人在职时允许借出**，拒绝重复借出；**“借出”中设备禁止删除或直接报修**。
5. **薪资核算与发放（`SalaryServlet` / `SalaryService` / `SalaryDao`）**
   - 自动核算 `实发 = 基本工资 + 绩效奖金 + 补贴 - 扣款`；**同一成员同一月份不允许重复生成工资单**；**已发放工资单禁止删除**。
6. **项目进度管理（`ProjectServlet` / `ProjectService` / `ProjectDao`）**
   - 支持按发布平台（抖音/B站/小红书/视频号）与制作阶段筛选，进度范围校验 `0~100`，阶段切换为“已发布”时自动锁定进度为 `100%`。
7. **部署探活接口（`HealthServlet`）**
   - 提供 `GET /health`，实时校验 MySQL 连通性并返回 JSON 状态。

---

## 三、仓库目录说明

```text
javaee-cd-2026-24110741059-hongzerong/
├── README.md                               # 项目总览、技术栈、运行步骤与 AI 声明
├── DEPLOY.md                               # 独立复现部署手册（Docker Compose / Tomcat 9）
├── AI_LOG.md                               # AI 辅助开发与审查修正全过程留痕日志
├── pom.xml                                 # Maven WAR 构建配置（Java EE 8 / JDK 1.8）
├── Dockerfile                              # 多阶段构建（Maven 3.9 + Tomcat 9 JDK 11）
├── docker-compose.yml                      # MySQL 8 + Tomcat 9 一键编排与健康检查
├── .env.example                            # 容器环境变量模板
├── .gitignore                              # 排除构建产物、IDE 配置与日志
├── db/                                     # 课程规范数据库脚本目录
│   ├── schema.sql                          # 建库、5 张核心表结构与演示初始化数据
│   └── README.md                           # 数据库初始化与字符集说明
├── sql/                                    # Docker Compose 挂载兼容脚本（与 db/schema.sql 同步）
│   └── schema.sql
├── docs/
│   ├── 需求/
│   │   └── 需求规格说明书.md               # 系统边界、角色权限、用例与验收标准（v0.1）
│   ├── 设计/
│   │   ├── 架构设计说明书.md               # 分层架构、模块划分、ADR 选型决策、非功能设计
│   │   ├── 数据库设计说明书.md             # E-R 模型、表结构字典、外键约束与索引分析
│   │   └── 接口清单.md                     # 全部 Servlet 路由、参数、返回与异常约定
│   └── 测试/
│       └── 测试用例与报告.md               # 核心功能与异常边界测试用例及验证记录
├── scripts/
│   └── verify_deploy.ps1                   # 部署后 /health 与 /login 自动化探活脚本
└── src/main/
    ├── java/com/mediateam/
    │   ├── filter/AuthFilter.java          # 统一编码、安全响应头与会话拦截
    │   ├── model/                          # 领域实体（SysUser, TeamMember, Equipment, SalaryRecord, ProjectItem）
    │   ├── dao/                            # JDBC 数据访问层（PreparedStatement）
    │   ├── service/                        # 业务规则、状态机与校验层
    │   ├── servlet/                        # Web 控制器层（8 个 Servlet）
    │   └── util/DBUtil.java                # 数据库连接池外置配置工具（环境变量 > JVM参数 > properties）
    ├── resources/
    │   ├── db.properties.example           # 本地数据库配置模板
    │   └── db.properties                   # 本地默认开发配置（仅用于本机测试库）
    └── webapp/
        ├── WEB-INF/web.xml
        ├── WEB-INF/views/                  # JSP + JSTL 视图页面
        └── assets/css/app.css
```

---

## 四、快速运行与数据库初始化

### 方式一：Docker Compose 一键启动（推荐）

```bash
git clone https://github.com/AAA-spccc/javaee-cd-2026-24110741059-hongzerong.git
cd javaee-cd-2026-24110741059-hongzerong
cp .env.example .env
docker compose up -d --build
```

启动后访问：`http://localhost:8080/media-team-manager/login`（健康检查：`http://localhost:8080/media-team-manager/health`）。

### 方式二：本地 MySQL 8 + 独立 Tomcat 9 部署

1. **初始化数据库**（支持 `db/schema.sql` 或 `sql/schema.sql`，两者完全一致）：
   ```powershell
   mysql -u root -p --default-character-set=utf8mb4 < db/schema.sql
   ```
2. **编译打包 WAR**：
   ```powershell
   mvn clean package -DskipTests
   ```
3. **部署到 Tomcat 9**：将 `target/media-team-manager.war` 复制到 `<TOMCAT9_HOME>/webapps/`，通过环境变量注入 `DB_URL`、`DB_USER`、`DB_PASSWORD` 后启动 Tomcat 9，完整步骤见 [DEPLOY.md](DEPLOY.md)。
4. **一键探活验证**：
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\verify_deploy.ps1
   ```

---

## 五、AI 工具使用声明（遵循课程 L1/L2 三级管理规范）

- 本项目在开发与工程化完善过程中使用了 AI 编程助手（Antigravity / Gemini、OpenCode）辅助以下工作：
  - **L1 自由使用**：Servlet/JSP 样板补全、Maven 依赖查询、Tomcat 9 报错定位与文档排版润色。
  - **L2 须声明**：数据库初始表结构草案、Service 层业务规则框架、`Dockerfile`/`docker-compose.yml` 编排模板、需求与架构设计文档结构梳理及测试用例编写。
- 所有 AI 产出均经过**人工三层审查**（Java EE 8 基线一致性、业务权限与安全边界、本地 Maven/Tomcat 实测验证），拒绝了 AI 推荐 `jakarta.*` / Tomcat 10+ 的错误建议，并人工定位修复了 `equipment.jsp` 中 EL 保留字 `eq` 引发的 HTTP 500 故障。详细提示要点、采纳与拒绝记录见 [AI_LOG.md](AI_LOG.md)。
