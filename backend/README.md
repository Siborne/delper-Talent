# 后端 · Delper Talent

Spring Boot 3.4 单体服务，提供员工、部门、绩效、薪资、账号和文件接口。

## 运行

```powershell
$env:JAVA_HOME = 'C:\MyWindows\Study\jvms_v2.1.6_386\store\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

默认端口 8080。数据库、Redis、SeaweedFS 由仓库根目录的 `docker-compose.yml` 提供。

## 配置

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `MYSQL_PORT` | 3316 | MySQL 端口 |
| `MYSQL_DATABASE` | hrms | 数据库名 |
| `MYSQL_USER` | hrms | 数据库账号 |
| `MYSQL_PASSWORD` | hrms | 数据库密码 |
| `REDIS_HOST` | 127.0.0.1 | Redis 地址 |
| `REDIS_PORT` | 6390 | Redis 端口 |
| `JWT_SECRET` | 本地开发密钥 | 生产必须替换 |
| `STORAGE_ENDPOINT` | http://127.0.0.1:8333 | SeaweedFS S3 地址 |
| `CORS_ORIGINS` | http://localhost:5199 | 允许的前端来源 |

## 结构

```text
src/main/java/com/gcc/hrms/
├── common/       统一响应、分页、异常
├── config/       Security、CORS、MyBatis
├── controller/   REST 接口
├── dto/          请求与响应对象
├── entity/       数据库实体与岗位枚举
├── mapper/       MyBatis-Plus Mapper
├── salary/       薪资计算接口、实现、个税、绩效等级
├── security/     JWT、登录用户、权限校验
├── service/      业务服务
├── storage/      SeaweedFS 文件存储
└── util/         CSV 导出
```

## 关键设计

- `SalaryCalculator` 接口按岗位实现，`PositionType` 枚举绑定实现类，工资服务不写长串 `if/else`。
- `PerformanceGrade` 负责分数到等级和系数的映射，边界值有单元测试。
- `TaxCalculator` 单独处理应纳税所得额和个税，避免和工资服务耦合。
- 生成月度工资时先删当月旧记录再批量插入，两步在同一事务内，重复执行结果一致。
- 权限在服务层用 `CurrentUser.requireRole` 校验，前端菜单不作为安全边界。
- JWT 带 `employeeId`，员工端只能查询本人数据；退出登录把 token 写入 Redis 黑名单。
- 部门经理的员工、绩效和工资查询都限制在本人负责的部门；员工只能读取本人档案和工资。
- 全局异常处理器把参数错误、404、405 和未预期异常统一成 `ApiResponse`，不把堆栈暴露给前端。

## 接口

统一响应：

```json
{ "success": true, "data": {}, "message": null }
```

主要接口：

| 方法 | 路径 | 权限 |
|---|---|---|
| POST | `/api/auth/login` | 公开 |
| POST | `/api/auth/logout` | 登录 |
| GET | `/api/auth/me` | 登录 |
| GET | `/api/dashboard/summary` | 登录 |
| GET/POST/PUT/DELETE | `/api/employees` | 查询登录；写操作 ADMIN/HR |
| POST | `/api/employees/{id}/resign` | ADMIN/HR |
| GET | `/api/employees/export` | ADMIN/HR |
| GET/POST/PUT/DELETE | `/api/departments` | 查询登录；写操作 ADMIN/HR |
| GET/POST | `/api/performances` | ADMIN/HR/MANAGER；员工只读本人 |
| GET | `/api/performances/stats` | ADMIN/HR/MANAGER |
| GET/POST | `/api/salaries` | ADMIN/HR；员工只读本人 |
| GET | `/api/salaries/summary` | ADMIN/HR/MANAGER |
| GET | `/api/salaries/me` | 绑定员工的账号 |
| GET/POST/PUT | `/api/users` | ADMIN |
| POST | `/api/files/upload` | 登录 |
| GET/PUT | `/api/profile` | 绑定员工的账号 |

## Mock 数据

`db/mock-data.sql` 提供完整演示数据集：6 个部门、30 名员工（含 1 名离职）、6 个账号和近 3 个月绩效。执行导入器会先清空业务表，再按岗位规则生成近 3 个月工资：

```powershell
.\mvnw.cmd -q compile exec:java
```

导入器以随机端口启动 Spring 上下文，不会占用 8080，可以和本地后端同时运行。默认读取 `db/mock-data.sql`，可用 `MOCK_SQL` 指定其他路径。

## 测试

```powershell
.\mvnw.cmd test
.\mvnw.cmd test -Dtest=SalaryServiceTest
.\mvnw.cmd test -Dtest=SalaryServiceTest#developerWithScore92GetsAllowanceAndPerformancePay
```

覆盖内容：四岗位津贴与绩效比例、绩效等级边界、个税分档、缺失绩效回退、CSV 转义，以及基于 Testcontainers 的接口集成测试（登录、权限、数据范围、筛选、导出）。
