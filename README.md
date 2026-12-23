# 康养云管理系统

基于 RuoYi-Vue 3.9.2（MIT）二次开发的智慧养老护理管理平台，采用前后端分离架构。

## 功能概览

- **护理业务**：护理项目、护理计划、护理等级，支撑分级照护与服务配置
- **系统管理**：用户、角色、部门、岗位、菜单、字典、参数、通知公告
- **系统监控**：在线用户、操作日志、登录日志、缓存、服务监控
- **定时任务**：Quartz 可视化任务调度
- **代码生成**：根据数据库表结构一键生成前后端代码

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Java 17、Spring Boot 4.1.2、Spring Security + JWT、MyBatis、PageHelper、Druid、MySQL 8、Redis、Quartz、springdoc + Knife4j |
| 前端 | Vue 3、Vite 6、Element Plus、Pinia、Vue Router 4、Axios、ECharts |

## 目录结构

```
kangyang-cloud
├── kangyang-cloud-server/              # 后端（Maven 多模块）
│   ├── kangyang-admin/                 # 启动入口 KangYangApplication 与配置文件
│   ├── kangyang-common/                # 通用工具与基础类
│   ├── kangyang-framework/             # 安全、数据源、拦截器等框架配置
│   ├── kangyang-system/                # 系统管理
│   ├── kangyang-nursing-platform/      # 护理业务（护理项目 / 护理计划 / 护理等级）
│   ├── kangyang-quartz/                # 定时任务
│   ├── kangyang-generator/             # 代码生成
│   └── sql/                            # 数据库脚本
└── kangyang-cloud-web/                 # 前端（Vue 3）
    ├── html/                           # 静态页面（IE 兼容提示页）
    ├── public/                         # 静态资源
    ├── src/                            # 前端源码
    └── vite/                           # Vite 插件配置
```

## 环境要求

- JDK 17、Maven 3.8+
- MySQL 8.0（utf8mb4）
- Redis 5+
- Node.js 20+（建议 22 LTS 或 24 LTS）、npm

## 快速开始

### 1. 初始化数据库

用一个脚本即可完成建库、建表和初始数据（脚本会自动创建并使用 `kangyang_cloud` 库）：

```bash
mysql -u root -p < kangyang-cloud-server/sql/kangyang_init.sql
```

也可以在 Navicat / DataGrip 里打开 `kangyang-cloud-server/sql/kangyang_init.sql` 直接执行。

脚本共 24 张表：系统基础表与初始数据（20 张：部门、用户、角色、菜单、字典、参数、通知公告、定时任务、代码生成等）+ 护理业务表（4 张：`nursing_project`、`nursing_plan`、`nursing_level`、`nursing_project_plan`）与「服务管理」菜单/按钮权限。

> 注意：脚本内含 `DROP TABLE IF EXISTS`，**已有数据的库不要重复执行**，会清空同名表。Quartz 定时任务使用内存存储，不需要 `QRTZ_` 表，初始化脚本中未包含。

`kangyang-cloud-server/sql/quartz.sql` 是 Quartz 官方调度器表脚本（11 张 `QRTZ_*` 表），当前配置下**不需要执行**，仅在以后改用 JDBC JobStore 或集群部署时才需要。

### 2. 配置数据库与 Redis

数据库、Redis 的真实连接信息不提交到仓库，通过本地配置文件提供：

```bash
cd kangyang-cloud-server/kangyang-admin/src/main/resources
# 复制模板
copy application-local.example.yml application-local.yml   # Linux/macOS: cp
# 编辑 application-local.yml，填写你的 MySQL / Redis 地址、账号、密码
```

- `application-local.yml` 已被 Git 和发布 JAR 排除。使用 JAR 启动时，可将本地配置放在启动工作目录的 `config/application-local.yml`。
- `application.yml` 中 `spring.profiles.active: druid,local`，本地文件会覆盖默认值。
- 也可以不建本地文件，直接用环境变量覆盖模板中的占位符：
  `DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`DB_PASSWORD`、
  `REDIS_HOST`、`REDIS_PASSWORD`、`DRUID_USERNAME`、`DRUID_PASSWORD`、`KNIFE4J_USERNAME`、`KNIFE4J_PASSWORD`。
- 启动前设置 `TOKEN_SECRET`，建议用密码管理器生成并保存至少 32 个字符的随机值。本地开发也可在 `application-local.yml` 中设置 `token.secret`。缺少密钥或值为空时，后端会拒绝启动。

### 3. 启动后端

```bash
cd kangyang-cloud-server
mvn clean package -DskipTests
java -jar kangyang-admin/target/kangyang-admin.jar
```

也可以直接在 IDEA 中运行 `com.kangyang.KangYangApplication`。

- 服务端口：`8080`
- 接口文档：http://localhost:8080/swagger-ui.html
- 初始管理员账号：`admin`，初始密码：`admin123`（初始化脚本内置，仅建议本地开发使用；部署前请务必修改）

### 4. 启动前端

```bash
cd kangyang-cloud-web
npm install
npm run dev
```

- 前端开发端口：`80`（见 `vite.config.js`，可按需修改）
- 开发环境 `/dev-api` 由 Vite 代理到 `http://localhost:8080`
- 生产构建：`npm run build:prod`

## 说明

- 后端配置：`kangyang-cloud-server/kangyang-admin/src/main/resources/application.yml`、`application-druid.yml`
- 代码生成器默认作者：`kangyang-cloud-server/kangyang-generator/src/main/resources/generator.yml`（`author: ieogu`）
- 本项目基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 3.9.2 二次开发，遵循 MIT 协议，原始版权声明与许可文本见根目录 [LICENSE](LICENSE)。
