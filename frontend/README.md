# 前端 · Delper Talent

Vue 3 + Vite + TypeScript + Element Plus 的工作台，按角色显示菜单。

## 运行

```powershell
npm install
npm run dev
```

访问 `http://localhost:5199`。开发代理把 `/api` 转发到 `http://127.0.0.1:8080`。

## 命令

| 命令 | 作用 |
|---|---|
| `npm run dev` | 启动开发服务器 |
| `npm run build` | 类型检查并构建到 `dist/` |
| `npm run typecheck` | 只做类型检查 |
| `npm run test` | 运行 Vitest |
| `npm run test:e2e` | 运行 Playwright 联调测试，需要后端和前端都已启动 |

## 结构

```text
src/
├── api/           axios 实例、接口封装、类型
├── layouts/       工作台布局与角色菜单
├── router/        路由与登录/角色守卫
├── stores/        Pinia 登录态
├── styles/        全局样式与设计变量
├── utils/         金额、月份、角色、状态格式化
└── views/         登录、工作台、员工、部门、绩效、薪资、账号、个人中心
```

## 页面

| 路由 | 页面 | 角色 |
|---|---|---|
| `/login` | 登录 | 公开 |
| `/dashboard` | 工作台 | 全部 |
| `/employees` | 员工花名册 | ADMIN、HR |
| `/departments` | 部门管理 | ADMIN、HR |
| `/performance` | 绩效管理 | ADMIN、HR、MANAGER |
| `/salaries` | 薪资管理 | ADMIN、HR |
| `/users` | 账号管理 | ADMIN |
| `/profile` | 个人中心 | 全部 |
| `/my-salary` | 我的工资 | EMPLOYEE、MANAGER |

员工角色只能看到工作台、个人中心和我的工资；部门经理可以看本部门绩效，但看不到全公司薪资管理。

## 说明

- 菜单过滤只是界面层，真正的权限在后端服务层校验。
- 登录 token 存在 `localStorage`，401 时自动清理并跳回登录页。
- 员工头像上传调用后端 `/api/files/upload`，文件写入 SeaweedFS。
- 截图脚本 `scripts-capture.cjs` 复用本机 Chrome，需要 `playwright-core`，只用于文档截图，不参与构建。
- 联调测试位于 `e2e/smoke.spec.ts`，使用演示账号，覆盖管理员和员工两种视角。
- 菜单过滤逻辑在 `src/utils/menu.ts`，有独立单测，避免只靠模板条件判断。

## 截图

```powershell
$env:TALENT_PASSWORD='Admin123!'
node scripts-capture.cjs
```
