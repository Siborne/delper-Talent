# Delper Talent · 人力资源管理系统

面向政企 HR 的员工、部门、绩效与薪资一体化系统。前后端分离，后端单体，中间件全部 Docker 化。

![工作台](docs/screenshots/dashboard.png)

项目介绍页：`landing/index.html`，截图见 `docs/screenshots/landing.png`。

## 功能

| 模块 | 内容 |
|---|---|
| 员工管理 | 入职、查询、部门/岗位/状态筛选、编辑、离职、删除保护、CSV 导出、头像上传 |
| 部门管理 | 新增、改名、负责人、人数与基本工资汇总、非空部门禁止删除 |
| 绩效管理 | 按月录入、自动评级、同月覆盖、平均分与等级分布 |
| 薪资管理 | 四岗位差异化核算、社保与个税、按月重算、部门汇总 |
| 单月调整 | 在月度工资记录上加减金额并填写原因，调整直接计入实发 |
| 调薪申请 | 员工申请涨薪，部门经理审批后转 HR 确认，通过后更新基本工资 |
| 数据看板 | 部门人数、绩效等级、部门实发、近 6 个月实发趋势，ECharts 渲染 |
| Excel 导出 | 员工花名册和月度工资明细导出 `.xlsx`，CSV 导出保留 |
| 账号权限 | 管理员、HR、部门经理、员工四类角色；JWT 登录；失败锁定 |
| 个人中心 | 员工查看本人档案、绩效和工资条，修改联系方式 |

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Java 21、Spring Boot 3.4、MyBatis-Plus、Maven |
| 前端 | Vue 3、Vite、TypeScript、Element Plus、Pinia |
| 中间件 | MySQL 8.4、Redis 7.4、SeaweedFS 3.80 |
| 测试 | JUnit 5、AssertJ、Vitest |
| 部署 | Docker Compose |

## 目录

```text
backend/           Spring Boot 单体后端
frontend/          Vue 3 工作台
landing/           项目介绍页，纯静态
docker/            MySQL 初始化脚本、SeaweedFS S3 配置
docs/              PRD、计划、架构、截图
```

## 快速开始

### 1. 中间件

```powershell
docker compose up -d
docker compose ps
```

首次启动会创建 `hrms` 库并写入 4 名演示员工、3 个部门和当月绩效。

需要更完整的演示数据时，导入 Mock 数据集（6 个部门、30 名员工、6 个账号、近 3 个月绩效与工资）：

```powershell
cd backend
.\mvnw.cmd -q compile exec:java
```

导入器执行 `backend/db/mock-data.sql`，会先清空业务表，再调用薪资服务生成近 3 个月工资，最后打印各表行数。只对演示库执行，脚本会删除现有业务数据。SQL 文件路径可用环境变量 `MOCK_SQL` 覆盖。

| 服务 | 端口 |
|---|---|
| MySQL | 3316 |
| Redis | 6390 |
| SeaweedFS S3 | 8333 |
| SeaweedFS Master | 9334 |
| SeaweedFS Volume | 8888 |

`docker compose up -d` 只启动 3 个容器：`talent-mysql`、`talent-redis`、`talent-seaweedfs`。SeaweedFS 的 master、volume、filer、S3 在同一个容器里以 `server` 模式运行，避免本地开发时占用过多内存和端口。

### 2. 后端

需要 JDK 21。默认 `java` 不是 21 时先切换：

```powershell
$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd backend
.\mvnw.cmd spring-boot:run
```

健康检查：`http://localhost:8080/api/health`

### 3. 前端

需要 Node 22。

```powershell
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5199`。Vite 已配置 `/api` 代理到 8080。

### 4. Landing 页

直接用浏览器打开 `landing/index.html`，或在仓库根目录启动静态服务：

```powershell
npx serve landing
```

## 演示账号

| 角色 | 账号 | 密码 | 能看到 |
|---|---|---|---|
| 管理员 | `admin` | `Admin123!` | 全部功能，本人档案为行政部方舟 |
| HR 专员 | `hr` | `Talent123!` | 员工、部门、绩效、薪资，本人档案为行政部苏晴 |
| 部门经理 | `manager` | `Talent123!` | 本部门员工、本部门绩效；薪资汇总需 HR 按部门开放 |
| 普通员工 | `employee` | `Talent123!` | 本人档案、绩效、工资条 |

## 角色差异

| 能力 | 管理员 | HR 专员 | 部门经理 | 普通员工 |
|---|---|---|---|---|
| 工作台 | 全公司统计 | 全公司统计 | 本部门人数与工资合计 | 本人当月实发 |
| 员工管理 | 增删改查、离职、导出 | 增删改查、离职、导出 | 不可见 | 不可见 |
| 部门管理 | 增删改查 | 增删改查 | 不可见 | 不可见 |
| 绩效管理 | 全公司录入与统计 | 全公司录入与统计 | 本部门录入与统计 | 只读本人 |
| 薪资管理 | 全公司生成与查看 | 全公司生成与查看 | 不可见，仅本部门汇总 | 不可见 |
| 我的工资 | 不可见 | 不可见 | 本部门工资列表 | 本人工资条 |
| 单月薪资调整 | 可调整 | 可调整 | 不可调整 | 不可调整 |
| 调薪申请 | 可审批 HR 阶段 | 可审批 HR 阶段 | 审批本部门经理阶段 | 提交本人申请 |
| 账号管理 | 创建、改角色、重置密码、启停用 | 不可见 | 不可见 | 不可见 |
| 个人中心 | 查看本人档案 | 查看本人档案 | 查看本人档案 | 只改本人电话和邮箱 |

管理员和 HR 的功能范围接近，区别在账号管理：只有管理员能创建账号、调整角色、重置密码和启停用。部门经理的数据范围由 `department.manager_employee_id` 决定，接口层会按该部门过滤，改前端菜单绕不过去。

部门经理默认看不到薪资。HR 在部门管理里打开“允许部门经理查看本部门薪资”后，该经理的工作台才会显示本部门实发合计和工资进度。

## 薪资规则

| 岗位 | 津贴 | 绩效工资 |
|---|---|---|
| 开发工程师 | 1500 | 基本工资 × 系数 × 20% |
| 测试工程师 | 1000 | 基本工资 × 系数 × 15% |
| 产品经理 | 2000 | 基本工资 × 系数 × 25% |
| 行政专员 | 500 | 基本工资 × 系数 × 10% |

绩效 90 分以上为 S（1.2），80–89 为 A（1.1），70–79 为 B（1.0），60–69 为 C（0.8），60 以下为 D（0.6）。

社保按基本工资 10.5% 扣除。应纳税所得额 = 应发 − 5000 − 社保，按月度税率表计算个税。

## 测试

```powershell
cd backend
.\mvnw.cmd test

cd ../frontend
npm run test
npm run typecheck
npm run build
```

前后端都启动后，可以跑真实浏览器联调：

```powershell
cd frontend
npm run test:e2e
```

覆盖管理员登录、员工花名册、绩效统计、工资汇总，以及员工只能查看本人工资和不能进入员工管理。

后端集成测试使用 Testcontainers 启动独立 MySQL 和 Redis，覆盖登录、四角色数据范围、越权 403、绩效部门筛选、非法月份和 CSV BOM。

## 截图

| 登录 | 员工 |
|---|---|
| ![登录](docs/screenshots/login.png) | ![员工](docs/screenshots/employees.png) |

| 绩效 | 薪资 |
|---|---|
| ![绩效](docs/screenshots/performance.png) | ![薪资](docs/screenshots/salaries.png) |

员工视角：

| 工作台 | 我的工资 |
|---|---|
| ![员工工作台](docs/screenshots/dashboard-employee.png) | ![我的工资](docs/screenshots/my-salary.png) |

移动端：

| 登录 | 工作台 |
|---|---|
| ![移动登录](docs/screenshots/login-mobile.png) | ![移动工作台](docs/screenshots/dashboard-mobile.png) |

## 配置

复制 `.env.example` 为 `.env` 可覆盖端口和数据库账号。生产环境必须替换 `JWT_SECRET`、SeaweedFS 访问密钥和数据库密码。

## 文档

- 产品需求：`docs/PRD.md`
- 实施计划：`docs/PLAN.md`
- 架构说明：`docs/architecture.md`
- 后端说明：`backend/README.md`
- 前端说明：`frontend/README.md`

## 课程信息

现代信息产业学院 · 面向对象程序设计 · 人力资源管理系统（讯方技术 · 政企数字化事业部题目）。个人独立完成。
