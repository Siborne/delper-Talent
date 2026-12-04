# 架构说明

## 分层

```text
controller -> service -> mapper -> MySQL
                 |
                 +-> storage (SeaweedFS)
                 +-> cache (Redis)
```

Controller 只处理参数校验和响应转换。业务规则放在 service，状态流转集中在 `ApplicationWorkflow`，文件访问通过 `FileStorage` 接口隔离。

## 角色

| 角色 | 能力 |
|---|---|
| `JOB_SEEKER` | 维护简历、浏览职位、投递、查看面试与通知 |
| `RECRUITER` | 维护企业资料、发布职位、筛选候选人、安排面试 |
| `ADMIN` | 审核企业、审核职位、管理用户、查看统计 |

## 数据范围

| 角色 | 员工 | 绩效 | 工资 |
|---|---|---|---|
| ADMIN | 全部 | 全部 | 全部 |
| HR | 全部 | 全部 | 全部 |
| MANAGER | 本人负责部门 | 本人负责部门 | 本人负责部门 |
| EMPLOYEE | 本人 | 本人 | 本人 |

范围过滤在 service 层执行，查询参数不能突破角色边界。

## 中间件

MySQL 存业务数据，Redis 缓存职位列表和登录黑名单，SeaweedFS 通过 S3 兼容接口存简历附件与企业 Logo。三者都由 `docker-compose.yml` 管理，数据写入命名卷。
