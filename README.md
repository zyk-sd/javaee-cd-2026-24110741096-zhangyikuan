# GamePal · 游戏陪玩订单与评价系统

> 课程：**Java EE 及高级开发课程设计**
> 选题：**游戏陪玩订单与评价**（题库编号 H.3B）
> 作者：张燚宽 · 学号 **24110741096** · 班级 24软工二班

基于 **Java EE 8（`javax.servlet` 4.0.1）+ JSP + JSTL + JDBC + Tomcat 9 + MySQL 8** 实现的服务交易平台。
业务闭环为「陪玩师上架 → 玩家下单 → 陪玩师接单/完成 → 玩家评价 → 管理员统计」，
覆盖 **5 张表、3 个角色、1 条主流程**。

> ⚠️ **技术基线写死：必须使用 Tomcat 9，不支持 Tomcat 10+**。
> Tomcat 10 属于 Jakarta EE，包名为 `jakarta.*`；本项目所有 Servlet / Filter / JSP 一律使用 `javax.servlet.*`。
> 若误用 Tomcat 10，启动会抛 `ClassNotFoundException: jakarta.servlet.http.HttpServlet`。

---

## 一、技术栈

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 11（Maven 编译级别 11） | 实测 JDK 11 / 17 均可编译运行 |
| Servlet / JSP | Java EE 8，`javax.servlet-api` 4.0.1、`javax.servlet.jsp-api` 2.3.3 | 由 Tomcat 9 提供，`provided` 作用域 |
| JSTL | 1.2 | 页面循环与条件渲染 |
| Tomcat | **9.0.x** | 不支持 10+ |
| MySQL | 8.0.x | 字符集 `utf8mb4`，InnoDB |
| 构建 | Maven（`war` 打包，`finalName=gamepal`） | `mvn -DskipTests package` |
| 部署 | Dockerfile + docker-compose（可选） | `tomcat:9.0-jdk11-temurin` |
| 前端 | 原生 HTML / CSS / JS | 无前端框架，`src/main/webapp/static` |

---

## 二、目录结构

```
javaee-cd-2026-24110741096-zhangyikuan
├── pom.xml                          Maven 构建（war，JDK 11）
├── Dockerfile                       基于 tomcat:9.0-jdk11-temurin
├── docker-compose.yml               MySQL 8 + app 两容器编排
├── .env.example                     环境变量示例（MYSQL_ROOT_PASSWORD）
├── .gitignore                       排除编译产物、IDE 配置、本地密码与日志
├── README.md                        本文件
├── AI_LOG.md                        AI 协作留痕（时间/工具/目的/提示要点/产出/采纳情况）
├── db/
│   ├── 01_schema.sql                建库建表（5 张表 + 索引 + 外键）
│   └── 02_data.sql                  演示账号、陪玩师、服务、订单、评价
├── docs/
│   ├── 需求/需求规格说明书.md        角色、用例、功能/非功能清单、验收标准
│   ├── 设计/架构设计说明书.md        分层图、模块图、部署图、ADR
│   ├── 设计/数据库设计说明书.md      表结构、字段、索引、约束、ER 关系
│   ├── 设计/接口清单.md              Servlet 路由与参数、状态码、错误约定
│   ├── 测试/测试用例集.md            主流程 + 异常路径用例
│   ├── 测试/测试报告.md              执行结果、缺陷统计
│   ├── 测试/缺陷登记与回归记录.md     缺陷清单与回归结论
│   └── 实验报告/                    课程 8 次实验报告（docx）
└── src/main/
    ├── java/cn/edu/zyk/gamepal/
    │   ├── common/                  DBUtil、OrderNoGenerator、PageResult、DaoException
    │   ├── entity/                  User、Companion、GameService、Order、Review
    │   ├── dao/                     UserDao、CompanionDao、ServiceDao、OrderDao、ReviewDao
    │   ├── service/                 UserService、CompanionService、OrderService、ReviewService
    │   └── web/                     Servlet 与 filter（Encoding/Auth/Role）
    ├── resources/db.properties     数据库连接（密码用环境变量注入）
    └── webapp/
        ├── WEB-INF/web.xml         过滤器与错误页声明
        ├── WEB-INF/views/          JSP 视图（companion / order / review / admin / error）
        ├── login.jsp  index.jsp
        └── static/css/style.css
```

---

## 三、数据库初始化（一键建库）

数据库名 `gamepal`，共 5 张表：`sys_user`、`companion`、`game_service`、`orders`、`review`。

```bash
# 1) 建库建表
mysql -uroot -p < db/01_schema.sql
# 2) 写入演示数据（演示账号 / 陪玩师 / 服务 / 订单 / 评价）
mysql -uroot -p < db/02_data.sql
```

- `01_schema.sql` 自带 `CREATE DATABASE IF NOT EXISTS gamepal`，可直接执行。
- `02_data.sql` 会先清空 5 张表再插入，可反复执行以重置演示数据。
- 密码存储规则：`password_hash = SHA2(CONCAT(salt, 明文), 256)`，脚本内用 `SHA2()` 现算，不落明文。

### 演示账号（明文密码仅供教学演示）

| 账号 | 明文密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 管理员（role=9） | 订单总览、评价总览、平台统计 |
| `player_zyk` | `12345678` | 玩家（role=1） | 浏览陪玩师、下单、评价 |
| `beicheng` | `abc12345` | 陪玩师（role=2） | 接单、开始服务、完成订单、回复评价 |

---

## 四、运行步骤

### 4.0 先配置数据库密码（必做）

`src/main/resources/db.properties` 中 **不保存真实密码**，启动前用环境变量注入：

```powershell
# PowerShell（Windows）
$env:DB_PASSWORD="你的MySQL密码"
```

```bat
:: CMD（Windows）
set DB_PASSWORD=你的MySQL密码
```

```bash
# Linux / macOS
export DB_PASSWORD=你的MySQL密码
```

> 也支持 `DB_URL`、`DB_USER` 覆盖默认连接串与账号（Docker 部署即用此方式）。

### 4.1 方式一：Tomcat 9 部署 war（推荐，符合课程技术基线）

```bash
mvn -DskipTests package
# 产物：target/gamepal.war
# 复制到 %CATALINA_HOME%\webapps\gamepal.war，启动 Tomcat 9
# 访问 http://localhost:8080/gamepal/
```

### 4.2 方式二：IDEA + Tomcat 9 运行配置

1. `File → Project Structure → SDK` 选择 JDK 11（或 17），Language Level 选 11；
2. `Run → Edit Configurations → + → Tomcat Server → Local`，Application server 选 Tomcat 9 目录；
3. `Deployment` 页添加 `gamepal:war exploded`，Application context 填 `/gamepal`；
4. 启动后访问 <http://localhost:8080/gamepal/>。

### 4.3 方式三：Docker Compose（MySQL + 应用一键起）

```bash
copy .env.example .env      # 修改其中的 MYSQL_ROOT_PASSWORD
docker compose up -d --build
# 访问 http://localhost:8080/  （容器内 war 部署为 ROOT）
```

`docker-compose.yml` 会把 `db/` 挂载到 MySQL 初始化目录，首次启动自动建库建表并灌入演示数据。

### 4.4 健康检查

| 地址 | 说明 |
| --- | --- |
| `/gamepal/health` | 返回 `{"status":"UP","db":"UP","version":"1.0.0"}`，数据库不可用时返回 503 |
| `/gamepal/hello?name=张燚宽` | 环境自检页，输出服务器时间与实例哈希 |

---

## 五、功能与页面

| 功能 | 入口 | 角色 | 规则要点 |
| --- | --- | --- | --- |
| 登录 | `/login` | 全部 | SHA-256(salt+密码)；连续失败 5 次锁定 10 分钟；冻结账号禁止登录 |
| 陪玩师列表 | `/companion` | 登录用户 | 按游戏筛选、按评分排序、分页 |
| 陪玩师详情 | `/companion/detail?id=` | 登录用户 | 展示段位、单价、累计接单量、评价列表与评分分布 |
| 下单 | `/order/create` → `/order/submit` | 玩家 | 至少提前 10 分钟；服务端校验上架状态；行锁 + 时段冲突检测；金额 = 服务价 + 2.00 平台费 |
| 我的订单 | `/order/my` | 玩家 | 按状态筛选、分页 |
| 订单动作 | `/order/action?op=` | 玩家/陪玩师 | `accept`/`start`/`finish`/`cancel`，条件更新防并发错乱 |
| 提交评价 | `/review/submit` | 玩家 | 仅已完成订单、一单一评、1—5 星、内容 10—200 字 |
| 查看评价 | `/review/view` | 登录用户 | 按陪玩师查看评价与星级分布 |
| 管理后台 | `/admin/orders`、`/admin/reviews`、`/admin/stats` | 管理员（role=9） | 全量订单/评价、平台统计（订单数、完成率、成交额、平均评分） |

---

## 六、已知限制

1. 未接入真实支付渠道，订单金额仅做业务记账；`platform_fee` 固定 2.00 元。
2. 陪玩师审核（`audit_status`）无后台审核界面，仅通过 SQL 维护。
3. 会话存于单机 `HttpSession`，多实例部署需引入集中式会话存储。
4. 未实现文件上传（头像/资质图），陪玩师资料仅文本字段。
5. 密码使用 SHA-256 加盐，未使用 BCrypt/Argon2 等慢哈希，生产环境需替换。

---

## 七、AI 工具使用声明

- 使用的工具：**GitHub Copilot / 通义灵码（IDE 内 AI 补全）+ 对话式大模型辅助**。
- 使用范围：语法补全、异常栈解释、JSP 片段骨架、SQL 语句草拟、测试用例清单头脑风暴、文档排版。
- 架构方案、数据库表结构、业务规则（时段冲突、状态流转、评分约束）由本人确定，AI 产出均经人工修改与运行验证。
- 详细留痕见 [AI_LOG.md](AI_LOG.md)：时间、工具、目的、提示要点、产出摘要、采纳与修改情况逐条记录。

---

## 八、分支与提交规范

- 分支：`main` 为可运行主干，`dev` 为集成分支，`feature/功能名` 为功能分支，经 Pull Request 合入 `dev`，节点验收后由 `dev` 合入 `main`。
- 提交信息格式：`类型(范围): 说明`，类型取 `feat / fix / refactor / docs / test / chore`。
- 里程碑标签：`v0.1` 需求冻结、`v0.2` 架构评审通过、`v0.5` 中期版本、`v1.0` 答辩版本。
