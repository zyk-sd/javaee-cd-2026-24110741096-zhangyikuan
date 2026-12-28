# DEPLOY · GamePal 部署说明

> 适用版本：v1.0
> 技术基线：**Tomcat 9（javax.servlet）+ MySQL 8** —— 不支持 Tomcat 10+。

---

## 0. 前置检查

| 项 | 要求 | 自检命令 |
| --- | --- | --- |
| JDK | 11 或以上 | `java -version` |
| Maven | 3.6+ | `mvn -v` |
| Tomcat | **9.0.x** | `%CATALINA_HOME%\bin\version.bat` |
| MySQL | 8.0+ | `mysql --version` |
| 端口 | 8080（Tomcat）、3306（MySQL）未被占用 | `netstat -ano \| findstr :8080` |

---

## 1. 数据库初始化

```bash
mysql -uroot -p < db/01_schema.sql     # 建库 gamepal + 5 张表
mysql -uroot -p < db/02_data.sql       # 演示账号 / 陪玩师 / 服务 / 订单 / 评价
```

验证：

```sql
USE gamepal;
SHOW TABLES;                            -- 应输出 5 张表
SELECT username, nickname, role FROM sys_user;   -- 应输出 3 个演示账号
```

---

## 2. 配置数据库连接（不写密码到仓库）

`src/main/resources/db.properties` 中 `db.password` 留空，运行时用环境变量注入：

```powershell
# PowerShell
$env:DB_PASSWORD="你的MySQL密码"
```

```bat
:: CMD
set DB_PASSWORD=你的MySQL密码
```

```bash
# Linux / macOS
export DB_PASSWORD=你的MySQL密码
```

可覆盖项：`DB_URL`、`DB_USER`、`DB_PASSWORD`（`DBUtil` 优先读环境变量）。

---

## 3. 构建

```bash
mvn -DskipTests package
# 产物：target/gamepal.war
```

---

## 4. 部署方式

### 4.1 本机 Tomcat 9

```bash
copy target\gamepal.war %CATALINA_HOME%\webapps\gamepal.war
%CATALINA_HOME%\bin\startup.bat
# 访问 http://localhost:8080/gamepal/
```

### 4.2 Docker Compose（推荐用于答辩演示）

```bash
copy .env.example .env       # 修改 MYSQL_ROOT_PASSWORD
docker compose up -d --build
docker compose ps            # 等待 mysql 变为 healthy
# 访问 http://localhost:8080/   （容器内 war 部署为 ROOT）
```

`docker compose` 做的事：
1. 起 `mysql:8.0.36`，把 `./db` 挂到 `/docker-entrypoint-initdb.d`，首次启动自动建库灌数据；
2. 起 `tomcat:9.0-jdk11-temurin`，把 `target/gamepal.war` 部署为 `ROOT.war`；
3. 通过 `DB_URL` / `DB_USER` / `DB_PASSWORD` 环境变量把应用连到 `mysql` 容器（镜像内不含任何密码）。

### 4.3 一键脚本

```bash
bash deploy.sh          # Linux / macOS / Git Bash
```

`deploy.sh` 会：检查 `.env` → 构建 war → `docker compose up -d --build` → 轮询 `/health` 直到 `UP`。

---

## 5. 部署后验证

| 检查 | 期望 |
| --- | --- |
| `GET /health` | `{"status":"UP","db":"UP","version":"1.0.0"}` |
| `GET /hello?name=张燚宽` | 页面显示服务器时间与实例哈希，中文不乱码 |
| 登录 `admin / admin123` | 进入陪玩师列表，导航显示「平台管理员」 |
| `GET /companion` | 列表有数据（来自 `02_data.sql`） |
| 下单一次 | 详情页显示新订单号，金额 = 服务价 + 2.00 |

---

## 6. 常见故障

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| `ClassNotFoundException: jakarta.servlet.http.HttpServlet` | 用了 Tomcat 10+ | 换回 Tomcat 9.0.x |
| 启动报 `Table 'gamepal.sys_user' doesn't exist` | 未执行建表脚本 | 执行 `db/01_schema.sql` |
| 登录报 `Access denied for user 'root'` | 未设置 `DB_PASSWORD` 或密码错 | 设置环境变量后重启 |
| 页面 404（访问 `/`） | 未按上下文路径访问 | Tomcat 下访问 `/gamepal/`，容器内访问 `/` |
| 端口被占用 | 8080/3306 冲突 | 改 `server.xml` 端口或调整 compose 映射 |
| 中文乱码 | 数据库字符集不是 utf8mb4 | 用 `db/01_schema.sql` 重建；确认连接串含 `characterEncoding=UTF-8` |

---

## 7. 回滚

| 场景 | 操作 |
| --- | --- |
| 应用回滚 | 用上一个 `gamepal.war` 覆盖 `webapps/gamepal.war`，Tomcat 会自动重新部署 |
| 数据回滚 | 重跑 `db/02_data.sql` 恢复演示数据（会清空现有业务数据） |
| 容器回滚 | `docker compose down` 后切回上一版本代码重新 `up -d --build` |
