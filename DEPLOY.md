# 7A 自媒体团队管理系统部署文档（DEPLOY.md）

本项目固定使用 **JavaEE 8（`javax.*`）+ Tomcat 9 + JDK 11（兼容 JDK 8）+ Maven 3.8+ + MySQL 8.0**，不使用 Tomcat 10+，也不引入 `jakarta.*` 包。

---

## 1. 环境前提

### 方式一：Docker Compose 一键部署（推荐）
- Docker Desktop / Docker Engine 24+（含 Compose v2）
- 空闲端口：`8080`（Web 应用）、`3307`（宿主机映射的 MySQL 端口，避免和本机 3306 冲突）

### 方式二：脱离 IDE 的本地 Tomcat 9 手动部署
- JDK 8 或 JDK 11
- Maven 3.8+
- Apache Tomcat 9.0.x（**不能用 Tomcat 10+**）
- MySQL 8.0（本地 3306 端口）

---

## 2. 方式一：Docker Compose 部署步骤

```bash
# 1. 克隆仓库
git clone https://github.com/AAA-spccc/javaee-cd-2026-24110741059-hongzerong.git
cd javaee-cd-2026-24110741059-hongzerong

# 2. 复制环境变量模板并按需修改密码
cp .env.example .env

# 3. 一键构建并启动 MySQL 8 + Tomcat 9（首次会自动导入 sql/schema.sql）
docker compose up -d --build

# 4. 查看容器状态与日志
docker compose ps
docker compose logs -f app
```

---

## 3. 方式二：独立 Tomcat 9 手动部署步骤（非 IDE）

```powershell
# 1. 初始化数据库（MySQL 8）
mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql

# 2. 编译打包 WAR（在项目根目录执行）
mvn clean package -DskipTests

# 3. 通过环境变量注入数据库配置（避免修改源码里的密码）
$env:DB_URL="jdbc:mysql://localhost:3306/media_team_db?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"
$env:DB_USER="root"
$env:DB_PASSWORD="你的MySQL密码"

# 4. 将生成的 target/media-team-manager.war 复制到 Tomcat 9 的 webapps 目录
Copy-Item target\media-team-manager.war <TOMCAT9_HOME>\webapps\media-team-manager.war

# 5. 启动独立 Tomcat 9
<TOMCAT9_HOME>\bin\startup.bat
```

---

## 4. 部署后验证

1. 健康检查接口（返回 `status: "UP"` 和 `database: "UP"` 即正常）：
   ```powershell
   curl http://localhost:8080/media-team-manager/health
   # 或运行一键脚本
   powershell -ExecutionPolicy Bypass -File scripts\verify_deploy.ps1
   ```
2. 浏览器访问（支持局域网 IP 访问，如 `http://<本机局域网IP>:8080/media-team-manager/login`）：
   - 管理员测试账号：`admin` / `123456`
   - 普通成员测试账号：`member` / `123456`

---

## 5. 常见故障排查分支

| 故障现象 | 常见原因 | 排查与修复方法 |
| :--- | :--- | :--- |
| 访问 `/login` 报 `404` | WAR 包名改了导致上下文路径变化，或 WAR 未解压 | 确认 `webapps` 下存在 `media-team-manager.war` 和解压后的 `media-team-manager/` 目录，并检查 `logs/catalina.out` |
| 启动报 `NoClassDefFoundError: javax/servlet/...` | 误用了 Tomcat 10+（已切换为 `jakarta.*`） | 换回 **Tomcat 9.0.x**，不要用 Tomcat 10/11 |
| `8080` 端口被占用导致启动闪退 | 本机已有其他服务占用 8080 | 执行 `netstat -ano \| findstr :8080` 查杀占用进程，或在 `.env` 中改 `APP_PORT=8081` |
| `/health` 返回 `503` 且 `database: "DOWN"` | MySQL 未启动、未执行 `schema.sql` 或密码不对 | 检查 `MySQL80` 服务状态，确认 `DB_URL`/`DB_USER`/`DB_PASSWORD` 与本机一致 |
| 页面中文乱码或数据库存问号 | 导入 SQL 未指定 `utf8mb4` 或 JDBC URL 漏了编码参数 | 导入时加 `--default-character-set=utf8mb4`，确认 URL 包含 `characterEncoding=UTF-8` |
