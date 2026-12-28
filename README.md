# 跌倒事件监测预警与协同处置平台

基于毫米波雷达的独居老人跌倒事件监测、分级预警与协同处置系统。后端以 Spring Boot 3.5.4 为核心，结合 MyBatis、MySQL 8.0、Redis 3.0.504 与 Quartz 构建，前端采用 Thymeleaf 模板、Bootstrap 与 ECharts 实现蓝色系卡片式看板与协同处置工作台。

## 在线演示

- 演示地址：<https://bbd462ae63b89231-14-150-9-89.serveousercontent.com/login?serveo-skip-browser-warning=true>
- 演示账号：`admin` / `nurse01` / `family01`，密码均为 `123456`（登录需输入图形验证码）
- 说明：演示站通过 SSH 反向隧道映射到演示主机上的 Spring Boot 服务，随演示主机与隧道状态变化；如链接不可用，请按下方「快速开始」在本地启动。

## 功能模块

基础模块（7 项）：

| 模块 | 说明 |
| --- | --- |
| 设备管理 | 雷达设备档案、在线状态、安装位置与老年人绑定关系维护 |
| 老人档案 | 老年人基本信息、房间床位、监护人与病史备注管理 |
| 实时监测 | 在线设备数、今日事件、待确认预警等指标看板，近 7 日趋势图与设备状态卡片，支持模拟设备上报 |
| 跌倒事件 | 按事件编号、老人、严重等级、处置状态与时间范围筛选查询 |
| 事件详情 | 事件基本信息、预警记录与处置时间线，支持认领、登记处置、归档、确认与驳回 |
| 预警通知 | 待确认预警倒计时、确认 / 驳回 / 升级操作与预警列表检索 |
| 统计报表 | 按日趋势、时段分布、安装位置分布、严重等级占比与按日统计明细，支持 CSV 导出 |

系统管理（用户管理、操作日志）与拓展模块（3 项）：

- **数据集驱动仿真回放**：只读解析 mm-ADL 数据集 `split.json` 元数据，按倍速调度回放事件入库；`fall` 协议生成 HIGH 跌倒事件，`lie` / `sit` / `walk` 协议生成 LOW 非跌倒对照事件，并借助 Redis 分布式去重避免同一录音重复入库。
- **人机协同分级预警**：`AlertStateMachine` 约束 PENDING / CONFIRMED / REJECTED / ESCALATED 状态流转，定时任务按超时阈值自动升级并通知家属。
- **处置审计闭环**：通过 Spring AOP 环绕通知记录操作日志，结合事件处置时间线实现全过程留痕。

## 技术栈

| 层次 | 组件 |
| --- | --- |
| 后端框架 | Spring Boot 3.5.4、Spring MVC、Spring AOP、Spring Boot Actuator |
| 持久层 | MyBatis 3.0.4、Druid 1.2.27、MySQL 8.0 |
| 缓存与调度 | Redis 3.0.504、Quartz（内存存储，独立 JobDetail / Trigger） |
| 安全与会话 | Session + HandlerInterceptor、MD5 口令摘要、图形验证码（Redis 缓存）、角色访问控制 |
| 邮件通知 | spring-boot-starter-mail（可配置开启） |
| 工具库 | Apache Commons Lang3 3.20.0、Commons Codec 1.19.0、fastjson 1.2.83 |
| 前端 | Thymeleaf、Bootstrap、ECharts、自研 `main.css` / `common.js` |
| 运行环境 | JDK 17、Maven 3.9+、MySQL 8.0、Redis 3.x+ |

## 数据库设计

数据库 `fall_guard`，共 9 张业务表、1 个统计视图与 1 个触发器：

| 对象 | 说明 |
| --- | --- |
| `sys_user` | 系统用户（管理员 ADMIN、护理员 NURSE、家属 FAMILY） |
| `elder` | 老人档案 |
| `device` | 毫米波雷达设备 |
| `dataset_manifest` | 数据集记录清单（来自 `split.json`） |
| `replay_session` | 仿真回放会话 |
| `fall_event` | 跌倒事件 |
| `alert_record` | 预警记录 |
| `event_timeline` | 事件处置时间线 |
| `operation_log` | 操作日志（AOP 记录） |
| `v_fall_stat_daily` | 按日统计视图 |
| `trg_fall_event_after_insert` | 事件入库后自动生成待确认预警的触发器 |

种子数据（`sql/seed_data.sql`）包含 3 个演示账号、11 位老人、11 台设备、15 起跌倒事件及对应预警记录，并按导入当日动态生成近 7 日事件分布。

## 工程结构

```
.
├── pom.xml
├── sql
│   ├── table.sql                  # 建库、建表、视图与触发器
│   └── seed_data.sql              # 演示种子数据（相对导入时间生成）
├── src/main
│   ├── java/com/hzu/fallguard
│   │   ├── aspect                 # AOP 操作日志
│   │   ├── config                 # WebMvc、Quartz、拦截器注册
│   │   ├── controller             # 页面与 REST 控制器
│   │   ├── dto / entity / mapper  # 数据模型与 MyBatis 接口
│   │   ├── interceptor            # 登录鉴权与角色拦截
│   │   ├── job                    # 设备离线巡检、预警超时升级、每日统计
│   │   ├── service                # 业务服务
│   │   └── util                   # 摘要、验证码、CSV 等工具
│   └── resources
│       ├── application.yml        # 应用配置（环境变量可覆盖）
│       ├── mapper                 # MyBatis XML 映射
│       ├── templates              # 13 个 Thymeleaf 模板（含公共布局片段）
│       └── static                 # main.css、common.js、favicon 与本地依赖
└── docs/screenshots               # 运行界面截图
```

## 快速开始

### 1. 环境要求

- JDK 17
- Maven 3.9 及以上
- MySQL 8.0
- Redis 3.x 及以上

### 2. 初始化数据库

```bash
mysql -uroot -p < sql/table.sql
mysql -uroot -p < sql/seed_data.sql
```

`table.sql` 会创建 `fall_guard` 数据库及全部表、视图和触发器。

### 3. 配置环境变量（可选）

`application.yml` 默认连接本机 MySQL（`root` / 空密码）与 `127.0.0.1:6379` 的 Redis，可通过环境变量覆盖：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SERVER_PORT` | `8081` | 服务端口 |
| `MYSQL_HOST` / `MYSQL_PORT` | `127.0.0.1` / `3306` | MySQL 地址与端口 |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `root` / 空 | MySQL 账号与口令 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `127.0.0.1` / `6379` / 空 | Redis 连接配置 |
| `ALERT_AUTO_ESCALATE` | `true` | 是否启用预警超时自动升级 |
| `DATASET_DIR` | 本地 mm-ADL 数据集目录 | 仿真回放读取的 `split.json` 所在目录 |
| `MAIL_ENABLED` / `MAIL_USER` / `MAIL_PASSWORD` | `false` / 空 | 邮件通知配置 |

### 4. 构建与启动

```bash
# 开发运行
mvn spring-boot:run

# 或打包运行
mvn clean package -DskipTests
java -jar target/fall-guard-platform-1.0.0.jar
```

启动后访问 <http://localhost:8081/login>，健康检查端点 <http://localhost:8081/actuator/health> 返回 `UP`。

### 5. 演示账号

| 账号 | 角色 | 密码 | 可见范围 |
| --- | --- | --- | --- |
| `admin` | 管理员 | `123456` | 全部页面，含用户管理与操作日志 |
| `nurse01` | 护理员 | `123456` | 业务页面，可执行预警确认、驳回、升级与事件处置 |
| `family01` | 家属 | `123456` | 业务页面，可查看与处置预警、事件 |

登录需输入页面显示的 4 位图形验证码，验证码由 Redis 缓存且一次性有效。

## 定时任务

| 任务 | 周期 | 说明 |
| --- | --- | --- |
| `DeviceOfflineJob` | 每 60 秒 | 心跳超过 `fallguard.device.offline-seconds`（默认 180 秒）未更新的设备置为离线 |
| `AlertTimeoutJob` | 每 30 秒 | 超过 `fallguard.alert.timeout-seconds`（默认 1800 秒）未确认的预警自动升级并通知家属 |
| `DailyReportJob` | 每日 08:00 | 生成并按配置发送每日统计邮件 |

## 仿真回放说明

`fallguard.replay.dataset-dir`（环境变量 `DATASET_DIR`）需指向包含 `split.json` 的 mm-ADL 数据集目录。回放页面只读取该清单的元数据并创建回放会话；未配置数据集目录时，回放页面仍可打开，但无法解析新会话。数据集文件不随仓库分发。

## 界面预览

| 登录 | 总览首页 |
| --- | --- |
| ![登录](docs/screenshots/login.webp) | ![总览首页](docs/screenshots/dashboard.webp) |
| **实时监测** | **预警处置工作台** |
| ![实时监测](docs/screenshots/monitor.webp) | ![预警工作台](docs/screenshots/alert-workbench.webp) |
| **仿真回放** | **统计报表** |
| ![仿真回放](docs/screenshots/replay.webp) | ![统计报表](docs/screenshots/statistics.webp) |

## 说明

- 本项目为课程设计作品，种子数据为演示数据；定时任务会随运行时间自动更新设备在线状态、预警状态与统计数字。
- 在线演示地址依赖演示主机的隧道进程，长期稳定运行请按「快速开始」在具备 JDK 17、MySQL 8.0、Redis 的环境中部署。
