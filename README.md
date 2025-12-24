# GeoSpringAgent - 地理数据智能Agent系统

## 项目简介

GeoSpringAgent是一个基于Spring Boot和Spring AI开发的地理数据智能Agent系统，主要功能包括：

- 地理点位语义检索（基于RAG技术）
- 线路规划（Agent自主调用工具）
- 企业级权限管控（普通用户/管理员）
- 内网部署，数据量最小化，聚焦功能逻辑

## 技术栈

- **后端框架**: Spring Boot 3.x + Spring AI 1.0+
- **数据库**: PostgreSQL 15+ + PostGIS 3.4
- **向量库**: Chroma（Docker部署）
- **缓存**: Redis 7.0+
- **权限框架**: Spring Security + JWT
- **大模型**: Qwen API
- **容器化**: Docker

## 系统架构

```
com.geo.agent
├── config/          # 配置类（Spring AI、Redis、数据库、权限）
├── tool/            # 工具类（PgRoutingTool）
├── rag/             # RAG模块（数据加载、向量检索）
├── agent/           # Agent核心（Agent配置、决策逻辑）
├── security/        # 权限模块（角色、拦截器）
├── controller/      # 接口层（REST API，Swagger文档）
├── repository/      # 数据访问层
├── entity/          # 实体层（GeoPoint、RouteDTO等）
└── GeoAgentApplication.java  # 启动类
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Docker（用于部署中间件）

### 中间件部署

#### PostgreSQL+PostGIS（已部署在服务器）

```bash
# 拉取完整镜像（内置PostGIS）
docker pull postgis/postgis:15-3.4

# 启动容器
docker run -d --name pg-postgis -p 5432:5432 -e POSTGRES_PASSWORD=your_password -e POSTGRES_USER=postgres -e POSTGRES_DB=geo_db -v /data/pgdata:/var/lib/postgresql/data --memory=512m --memory-reservation=256m --cpus=0.5 --restart always postgis/postgis:15-3.4

# 创建表和模拟数据
docker exec -it pg-postgis psql -U postgres -d geo_db -c "CREATE TABLE IF NOT EXISTS geo_points (id SERIAL PRIMARY KEY, name VARCHAR(100) NOT NULL, type VARCHAR(50), geom geometry(Point, 4326), is_public BOOLEAN DEFAULT true, create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP); CREATE INDEX IF NOT EXISTS idx_geo_point_geom ON geo_points USING GIST(geom); INSERT INTO geo_points (name, type, geom, is_public) VALUES ('熊猫基地越野营地', '越野营地', ST_GeomFromText('POINT(104.06 30.67)', 4326), true), ('龙泉山越野营地', '越野营地', ST_GeomFromText('POINT(104.15 30.58)', 4326), true), ('核心越野训练区', '越野营地', ST_GeomFromText('POINT(104.09 30.61)', 4326), false);"
```

#### Chroma向量数据库（已部署在服务器）

```bash
docker pull chromadb/chroma:latest
docker run -d --name chroma -p 8000:8000 -v /data/chroma:/chroma/chroma_db --memory=512m --memory-reservation=256m --cpus=0.5 -e CHROMA_SERVER_AUTHN_DISABLED=true -e CHROMA_DISABLE_TELEMETRY=true -e CHROMA_INDEXING_THREADS=1 --restart always chromadb/chroma:latest
```

### 项目启动

1. 克隆项目到本地
2. 修改`application.yml`中的配置（数据库、Redis、Chroma等连接信息）
3. 运行以下命令启动项目：

```bash
mvn spring-boot:run
```

或者打包后运行：

```bash
mvn clean package
java -jar target/GeoSpringAgent-1.0-SNAPSHOT.jar
```

## API文档

项目启动后，可以通过以下地址访问Swagger API文档：

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

## 主要功能

### 1. 地理点位语义检索

- 请求地址: `POST /api/agent/query`
- 请求示例: "成都附近的越野营地"
- 支持自然语言查询，返回相关地理点位信息

### 2. 线路规划

- 请求地址: `POST /api/agent/query`
- 请求示例: "规划熊猫基地到龙泉山的越野路线"
- Agent自动判断调用线路规划工具，返回多种策略的线路方案

### 3. 权限控制

- 普通用户（user/password）：仅能检索公开点位
- 管理员（admin/password）：可检索所有点位

## 演示脚本

1. **环境说明**：内网部署的Spring Boot应用，PostgreSQL存储模拟地理点位，Chroma做向量检索

2. **RAG检索演示**：
   - 输入："成都越野营地"
   - 展示公开点位检索结果

3. **Agent工具调用演示**：
   - 输入："规划熊猫基地到龙泉山的越野路线"
   - 展示模拟线路数据

4. **权限演示**：
   - 切换普通用户/管理员账号
   - 展示点位检索权限差异

## 注意事项

1. 数据量最小化：仅需10-20条模拟点位，无需海量数据，聚焦功能逻辑
2. 资源适配：严格限制容器内存（各512M），避免4G服务器资源不足
3. 演示优先：pgRouting采用模拟实现，优先保证Agent工具调用流程完整
4. 代码规范：核心逻辑添加注释，重点模块（Agent、RAG、权限）单独封装，便于扩展
