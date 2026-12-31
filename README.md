# GamePal · 游戏陪玩订单与评价平台

> 课程：**Java EE 及高级开发课程设计** ｜ 选题：**H.3B 游戏陪玩订单与评价**
> 作者：张燚宽 · 学号 **24110741096** · 班级 24软工二班

一个可直接运行的 Web 应用：陪玩账号管理、订单下单/接单/完成/取消、订单评价、平台结算与数据看板，
覆盖「**5 张表 · 3 个角色 · 1 条主流程**」的完整业务闭环。

---

## 一、技术栈

| 组件 | 版本 / 说明 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.5.6（Spring MVC + Spring Data JPA + Hibernate） |
| 模板引擎 | Thymeleaf（服务端渲染） |
| 数据库 | **H2 文件数据库**（`./data/game_companion`，MySQL 兼容模式），开箱即用，**无需安装 MySQL** |
| 构建 | Maven（`jar` 打包，内嵌 Tomcat） |
| 前端 | 原生 HTML / CSS（`templates/` + `static/css/style.css`），兼容 Chrome / Edge / Firefox 最新两个大版本 |
| 参数校验 | Bean Validation（JSR-380）：`@Min` / `@Max` / `@DecimalMin` / `@NotBlank` |
| 测试 | JUnit 5 + Mockito（`src/test/java`，服务层单元测试 3 条，`mvn test` 全绿） |
| 运行端口 | 8080 |

**质量指标（v1.0 实测）**

| 指标 | 结果 |
| --- | --- |
| 构建 | `mvn -DskipTests package` → BUILD SUCCESS，产出可执行 jar 55.6 MB |
| 单元测试 | 3 条通过 / 0 失败（金额抽成、结算幂等、状态机非法迁移） |
| 静态核查 | 金额 `double` 0 处（`BigDecimal` 31 处）；Controller 内 SQL 0 处；表唯一约束 5 处 |
| 接口回归 | Postman 手工过 6 个关键接口（登录 / 下单 / 接单 / 完成 / 评价 / 结算） |

> 也提供 MySQL 8 建库脚本 `db/01_schema.sql` + 演示数据 `db/02_data.sql`，便于「数据库设计」核查或切换到 MySQL。

---

## 二、目录结构

```
javaee-cd-2026-24110741096-zhangyikuan
├── pom.xml                      Maven 构建（Spring Boot 3.5.6，JDK 17）
├── start.bat                    Windows 一键启动（java -jar）
├── .gitignore                   排除 target/、data/、IDE 配置与敏感文件
├── README.md                    本文件
├── AI_LOG.md                    AI 协作留痕（时间/工具/目的/提示/产出/采纳情况）
├── db/
│   ├── 01_schema.sql            建库建表（5 张表 + 唯一约束 + 外键）
│   └── 02_data.sql              演示账号 / 陪玩账号 / 订单 / 评价 / 结算
├── docs/
│   ├── 需求/需求规格说明书.md     角色、用例图、用例描述、功能与非功能清单、验收标准
│   ├── 设计/架构设计说明书.md     分层图、模块图、部署图、ADR
│   ├── 设计/数据库设计说明书.md   表结构、字段、索引、约束、ER 关系、状态机
│   ├── 设计/接口清单.md           Spring MVC 路由、参数、校验与错误约定
│   ├── 测试/测试用例集.md         主流程 + 异常路径用例
│   ├── 测试/测试报告.md           执行结果与静态核查
│   ├── 测试/缺陷登记与回归记录.md  缺陷清单与回归结论
│   └── 实验报告/                 课程 8 次实验报告（docx）
└── src/main/
    ├── java/com/example/gamecompanion/
    │   ├── GameCompanionApplication.java   启动类
    │   ├── config/                        WebConfig、LoginInterceptor（登录拦截）
    │   ├── controller/                    Auth / Dashboard / Companion / Order / Review / Settlement / Api
    │   ├── model/                         User、Companion、GameOrder、Review、Settlement、Role、OrderStatus
    │   ├── repository/                    Spring Data JPA 仓库接口
    │   ├── service/                       CompanionStatsService、SettlementService、DataInitializer
    │   └── dto/                           CompanionCard（列表展示聚合）
    ├── resources/
    │   ├── application.properties         H2 + JPA + Thymeleaf 配置
    │   ├── static/css/style.css
    │   └── templates/                     login / dashboard / companions / orders / reviews / settlements
    └── ...
```

---

## 三、快速开始

### 方式一：一键脚本（Windows）

```bat
start.bat
```

### 方式二：Maven 运行

```bash
mvn spring-boot:run
```

### 方式三：打包后运行

```bash
mvn -DskipTests package
java -jar target/game-companion-platform-1.0.0.jar
```

启动成功后访问：<http://localhost:8080/>

- **无需安装 MySQL**：首次启动自动在项目根目录创建 `data/game_companion.mv.db`，并由 `DataInitializer` 灌入演示数据；重启数据仍在。
- 需要重置数据：停止应用后删除 `data/` 目录，重新启动即可重建。
- H2 控制台（可选）：<http://localhost:8080/h2-console>
  - **Driver Class**：`org.h2.Driver`
  - **JDBC URL**：`jdbc:h2:file:./data/game_companion`（若应用已在运行，建议加 `;AUTO_SERVER=TRUE` 以便控制台与应用共用同一文件库）
  - **User Name**：`sa`　**Password**：留空
  - 连接后可执行 `SELECT * FROM game_order;` 核对订单与状态分布

### 演示账号（密码统一 `123456`）

| 账号 | 角色 | 可做什么 |
| --- | --- | --- |
| `admin` | 管理员 | 看板总览、陪玩账号增删改/上下架、全部订单与评价、结算 |
| `player01` | 玩家 | 浏览陪玩、下单、取消、对已完成订单评价 |
| `companion01` | 陪玩师 | 接单、完成订单、查看自己的订单与收入结算 |

---

## 四、核心业务规则

| 规则 | 实现位置 |
| --- | --- |
| 下单金额 = 单价（下单时快照）× 时长，`BigDecimal` 计算，时长限定 1—12 小时 | `service/GameOrderService#create` |
| 订单状态机：`PENDING 待接单 → ACCEPTED 服务中 → COMPLETED 已完成`，仅 `PENDING` 可 `CANCELLED`；每次迁移写数据库日志（orderNo / from / to / operator） | `model/OrderStatus`、`service/GameOrderService` |
| 订单超时未接自动取消：`PENDING` 且超过 30 分钟（`gamepal.order.timeout-minutes`）判定为超时，规则见需求文档 R-EX-01 | `service/GameOrderService`（判定规则已就位，定时任务列为 v1.1） |
| 仅「已完成」订单可评价，一条订单只能评价一次 | `ReviewController#create` + `order_review.uk_review_order` |
| 结算 = 订单完成后按 10% 平台抽成计算实收，一单只能结算一次；结算前对订单行加悲观写锁（`PESSIMISTIC_WRITE`）并幂等返回 | `service/SettlementService#settle` + `GameOrderRepository#findByIdForUpdate` |
| 未登录访问业务页面 → 重定向登录页 | `config/LoginInterceptor` + `WebConfig` |
| 陪玩账号可上/下架（`online`），下架后不出现在玩家可下单列表 | `CompanionController#toggle` |
| 陪玩评分与单量由评价/订单聚合，不手填 | `service/CompanionStatsService` |
| 看板顶部指标每 60 秒轮询 `/api/stats` 自动刷新 | `templates/dashboard.html` |

---

## 五、已知限制

1. 密码已改为 BCrypt 加盐慢哈希存储（历史明文数据在启动时自动升级）；**已修复**。剩余安全项：无 CSRF Token、无验证码、无失败锁定。
2. 未接入真实支付，订单金额仅业务记账；结算为一次性记账，不含提现流程。
3. 并发控制依赖 JPA 单事务，未做行锁与压测；高并发场景需补乐观锁（`@Version`）或悲观锁。
4. 陪玩资质仅文本字段，未做图片上传与审核工作流。
5. 单机内嵌 Tomcat，未做集群会话共享。

---

## 六、AI 工具使用声明

- 使用工具：**GitHub Copilot / 通义灵码（IDE 内补全）+ 对话式大模型（方案与文档草拟）**。
- 使用范围：语法补全、异常栈解释、Thymeleaf 片段骨架、JPA 查询方法命名、测试用例清单头脑风暴、文档排版。
- 架构与表结构、业务规则（状态机、结算公式、评价唯一性）由本人确定；AI 产出均经人工修改与运行验证。
- 逐条留痕见 [AI_LOG.md](AI_LOG.md)。

---

## 七、分支与提交规范

- 分支：`main` 主干可运行；`feature/xxx` 功能分支经 Pull Request 合入。
- 提交信息：`类型(范围): 说明`，类型取 `feat / fix / refactor / docs / test / chore`。
- 里程碑标签：`v0.1` 需求冻结、`v0.2` 架构评审通过、`v0.5` 中期版本、`v1.0` 答辩版本。
