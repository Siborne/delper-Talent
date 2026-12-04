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

## 投递状态机

```text
SUBMITTED -> SCREENING -> INTERVIEW -> OFFER -> HIRED
     |           |           |         |
     +-----------+-----------+---------+-> REJECTED
```

`HIRED` 和 `REJECTED` 是终态。非法流转由 `ApplicationWorkflow` 拒绝，Controller 不直接改状态。

## 中间件

MySQL 存业务数据，Redis 缓存职位列表和登录黑名单，SeaweedFS 通过 S3 兼容接口存简历附件与企业 Logo。三者都由 `docker-compose.yml` 管理，数据写入命名卷。
