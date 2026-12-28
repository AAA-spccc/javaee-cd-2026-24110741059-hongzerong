# 数据库脚本说明（db/）

- `schema.sql`：7A 自媒体团队管理系统（`media_team_db`）的完整建库脚本、5 张核心业务表结构（`sys_user`、`team_member`、`team_equipment`、`team_salary`、`team_project`）、外键约束及初始演示数据。
- 为兼容仓库根目录 `docker-compose.yml` 既有的 `./sql/schema.sql` 容器初始化挂载路径，`db/schema.sql` 与 `sql/schema.sql` 内容保持完全一致。

## 一键建库命令

```powershell
mysql -u root -p --default-character-set=utf8mb4 < db/schema.sql
```
