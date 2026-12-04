# 人力资源管理系统 · 实施计划

## 1. 范围策略

课程允许控制台或 Web 拓展。本项目选择前后端分离 Web 系统，后端单体，中间件全部 Docker 化。功能范围仍以课程题目为准，不引入招聘、考勤等额外业务。

| 优先级 | 内容 | 交付节点 |
|---|---|---|
| P0 | 登录、员工、部门、绩效、工资、权限 | 第 16 周 |
| P1 | 账号管理、头像上传、花名册导出、首页统计 | 第 17 周 |
| P2 | 单元测试、文档、演示视频 | 第 17 周 |

## 2. 技术方案

| 项 | 选择 | 理由 |
|---|---|---|
| 后端 | Java 21 + Spring Boot 3.4 + Maven | 单体、模块清晰，适合课程项目 |
| 持久层 | MyBatis-Plus + MySQL 8.4 | 减少样板 SQL，仍可写自定义查询 |
| 缓存 | Redis 7.4 | 登录失败计数、token 黑名单 |
| 文件 | SeaweedFS 3.80 | S3 兼容，头像上传不依赖本地磁盘 |
| 前端 | Vue 3 + Vite + TypeScript + Element Plus | 工作台交互完整，构建快 |
| 状态 | Pinia + Vue Router | 登录态与角色菜单 |
| 测试 | JUnit 5 + Mockito、Vitest | 后端规则测试、前端工具测试 |
| 部署 | Docker Compose | MySQL、Redis、SeaweedFS 一条命令启动 |

后端不拆分微服务，不做水平扩展。所有业务模块在同一个 Spring Boot 进程中，按包隔离。

## 3. 工程结构

```text
src/main/java/com/gcc/hrms/
├── TalentApplication.java
├── common/          统一响应、分页、异常
├── config/          Security、CORS、MyBatis、存储
├── controller/      REST 接口
├── dto/             请求与响应对象
├── entity/          数据库实体
├── mapper/          MyBatis-Plus Mapper
├── security/        JWT、登录用户、权限工具
├── service/         业务服务
├── salary/          薪资计算接口与实现
├── storage/         SeaweedFS 文件存储
└── util/            校验、CSV、金额工具

frontend/src/
├── api/             接口封装
├── components/      通用组件
├── layouts/         工作台布局
├── router/          路由与权限
├── stores/          登录态
├── styles/          主题与响应式
└── views/           登录、首页、员工、部门、绩效、薪资、账号、个人中心

docker/              MySQL 初始化脚本、SeaweedFS 配置
docs/                PRD、计划、架构、测试记录
```

## 4. 三轮迭代

### 第 14 周：分析与设计

| 任务 | 产出 | 验证 |
|---|---|---|
| 确认需求边界 | PRD 评审通过 | 功能清单无歧义 |
| 画类图与表结构 | 实体、薪资接口、5 张核心表 | 能解释每个类职责 |
| 搭工程 | 前后端骨架、Docker Compose | 中间件健康，前后端能启动 |
| 最小闭环 | 登录 → 员工列表 → 新增 → 重启可见 | 手工走通 |

### 第 15–16 周：编码实现

| 顺序 | 模块 | 关键知识点 | 完成标准 |
|---|---|---|---|
| 1 | 认证与权限 | 继承、接口、异常 | 四角色菜单与越权校验 |
| 2 | 部门与员工 | 封装、集合、校验 | 增删改查、筛选、分页 |
| 3 | 绩效 | 枚举、集合分组 | 录入、评级、统计 |
| 4 | 薪资 | 多态、接口、BigDecimal | 四岗位结果可复核 |
| 5 | 文件与导出 | I/O、异常、S3 | 头像上传、CSV 下载 |
| 6 | 前端工作台 | 组合式 API、路由守卫 | 三个角色各走完整路径 |
| 7 | 测试与异常兜底 | JUnit、Mockito、Vitest | 关键规则全覆盖 |

### 第 17 周：完善与交付

| 任务 | 产出 |
|---|---|
| 代码整理 | 命名、注释、无用代码清理 |
| 全量测试 | `mvn test`、`npm run test`、`npm run build` |
| 技术文档 | 需求、设计、类图、接口、测试、AI 记录 |
| 演示视频 | 5 分钟 MP4 |
| 打包 | 按命名规则压缩，排除 `target/`、`node_modules/`、`.idea/` |

## 5. 每周检查点

| 时间 | 检查点 | 不通过的处置 |
|---|---|---|
| 第 14 周末 | 能登录、能新增员工、能保存并重启读取 | 砍掉非核心页面，先保闭环 |
| 第 15 周末 | 员工、部门、绩效可用 | 薪资规则延后，先保证数据正确 |
| 第 16 周末 | 薪资核算、前端主流程、测试通过 | 暂停头像与导出 |
| 第 17 周周三 | 文档和视频初稿 | 只修阻塞演示的问题 |
| 第 17 周周五 | 打包提交 | 不再加功能 |

## 6. 个人开发安排

你独立开发，分工认定表写“独立完成，占比 100%”。建议按下面节奏推进，避免最后一周同时改后端、前端和文档。

| 时间 | 重点 | 当天可验收结果 |
|---|---|---|
| 第 14 周 | 工程、数据库、登录、员工列表 | 能登录并看到种子员工 |
| 第 15 周上半 | 员工与部门 CRUD | 新增、编辑、离职、删除可用 |
| 第 15 周下半 | 绩效录入与统计 | 月度绩效可查询、可评级 |
| 第 16 周上半 | 工资生成与汇总 | 四岗位工资可复核 |
| 第 16 周下半 | 前端工作台与权限菜单 | 四角色页面可用 |
| 第 17 周上半 | 测试、异常、文档 | 全量检查通过 |
| 第 17 周下半 | 演示视频、打包 | 按课程规范提交 |

## 7. 验证计划

| 类型 | 用例 |
|---|---|
| 单元测试 | 四岗位薪资、个税边界、绩效评级边界、CSV 转义 |
| 接口测试 | 登录、越权、员工 CRUD、绩效 upsert、工资生成 |
| 前端测试 | 金额格式化、月份格式化、角色菜单过滤 |
| 手工演示 | 管理员、HR、经理、员工各走一条完整路径 |
| 异常测试 | 空数据、重复工号、负数工资、删除非空部门、非法月份、错误密码锁定 |

## 8. 数据库设计

| 表 | 主要字段 |
|---|---|
| `sys_user` | id、username、password_hash、display_name、role、employee_id、status |
| `department` | id、name、manager_employee_id、description |
| `employee` | id、emp_no、name、gender、birth_date、phone、email、department_id、position_type、hire_date、status、base_salary、avatar_url |
| `performance` | id、employee_id、month、score、grade、reviewer_user_id、comment |
| `salary_record` | id、employee_id、month、base_salary、position_allowance、performance_pay、gross_salary、social_insurance、taxable_income、tax、net_salary、performance_missing |

事务边界：生成月度工资时，先删除该月旧记录，再批量插入新记录，两步在同一事务内。查询全部使用参数化 SQL。

## 9. AI 协作记录

每次有效协作记录五项：时间、环节、提问、AI 输出要点、判断与理由。判断分为采纳、修改后采纳、放弃。

建议只在这些环节使用 AI：解释报错、生成测试样例、检查边界条件、润色文档。类图、薪资规则、权限矩阵由你自己定，AI 输出必须运行验证后才能进入代码。

## 10. 完成定义

以下全部满足才算完成：

1. 四角色登录、权限校验、员工/部门/绩效/薪资主流程可演示。
2. 重启后数据完整，数据库初始化脚本可重复执行。
3. 薪资结果有单元测试，边界值手工复核一致。
4. 非法输入有提示，接口不返回 500。
5. README 在干净环境按步骤能跑起来。
6. 技术文档、演示视频、互评表齐全。
7. 前端 `npm run build`、后端 `mvn test` 通过。
