# 架构说明

## 分层

```text
controller -> service -> mapper -> MySQL
                 |
                 +-> storage (SeaweedFS)
                 +-> cache (Redis)
```

Controller 只处理参数校验和响应转换。业务规则放在 service，薪资计算通过 `SalaryCalculator` 接口隔离，文件访问通过 `FileStorage` 接口隔离。

## 角色

| 角色 | 能力 |
|---|---|
| `EMPLOYEE` | 查看本人档案、绩效和工资条，修改联系方式 |
| `MANAGER` | 查看本部门员工、录入本部门绩效、查看本部门薪资汇总 |
| `HR` | 维护员工、部门、绩效和薪资，不能管理账号 |
| `ADMIN` | 全部功能，包括账号管理 |

## 数据范围

| 角色 | 员工 | 绩效 | 工资 |
|---|---|---|---|
| ADMIN | 全部 | 全部 | 全部 |
| HR | 全部 | 全部 | 全部 |
| MANAGER | 本人负责部门 | 本人负责部门 | 本人负责部门 |
| EMPLOYEE | 本人 | 本人 | 本人 |

范围过滤在 service 层执行，查询参数不能突破角色边界。

## 中间件

MySQL 存业务数据，Redis 保存登录失败计数和 token 黑名单，SeaweedFS 通过 S3 兼容接口存员工头像。三者都由 `docker-compose.yml` 管理，数据写入命名卷。
