# GeoAgent 前端

这是 GeoAgent 应用的前端部分，使用 Vue 3 和 Element Plus 构建。

## 安装依赖

```bash
cd frontend
npm install
```

## 开发模式运行

```bash
npm run serve
```

应用将在 http://localhost:8081 上运行，并自动代理 API 请求到后端服务器 (http://localhost:8080)。

## 生产环境构建

```bash
npm run build
```

构建文件将输出到 `dist` 目录。

## 功能

- 用户登录/退出
- JWT 认证
- 地理信息查询
- 响应式设计

## 测试账号

- 普通用户：user / password
- 管理员：admin / password
