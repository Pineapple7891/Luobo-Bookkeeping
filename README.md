# 萝卜记账 🥕

<p align="center">
  <img src="frontend/public/icons/icon-192.png" width="96" alt="萝卜记账" />
</p>

<p align="center">
  <a href="https://www.java.com/"><img alt="Java" src="https://img.shields.io/badge/Java-8-orange" /></a>
  <a href="https://spring.io/projects/spring-boot"><img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen" /></a>
  <a href="https://vuejs.org/"><img alt="Vue" src="https://img.shields.io/badge/Vue-3-42b883" /></a>
  <a href="https://vant-ui.github.io/vant/"><img alt="Vant" src="https://img.shields.io/badge/Vant-4-1989fa" /></a>
  <a href="https://www.sqlite.org/"><img alt="SQLite" src="https://img.shields.io/badge/SQLite-3-003b57" /></a>
  <img alt="PWA" src="https://img.shields.io/badge/PWA-ready-5a0fc8" />
  <img alt="Docker" src="https://img.shields.io/badge/Docker-supported-2496ed" />
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/License-MIT-yellow" /></a>
</p>

> 自托管的移动端 AI 记账应用：在手机浏览器里说一句话（如「昨天午餐美团 35.5 元」），大模型解析成结构化账目，确认后入库并统计。

萝卜记账面向个人和小家庭自托管场景：数据保存在自己的服务器上，不依赖第三方记账服务；前端是 PWA，添加到主屏幕后接近原生 App。

## 项目亮点

- **自然语言记账**：对接任意 OpenAI 兼容的 Chat Completions 服务，通过 `function calling`（`record_transaction`）拿到结构化字段；未配置 Key、断网或模型调用失败时，自动降级到本地规则解析，应用始终可用。
- **多用户与数据隔离**：基于 HttpOnly Session 的账号体系，PBKDF2 密码哈希，支持注册、登录、改密、退出与切换账号；账户、分类、账目全部按 `user_id` 隔离。
- **账目与余额一致**：金额以「分」为单位的 `BIGINT` 存储，记账、改账、删账与账户余额变更加在同一事务内完成。
- **全栈单体交付**：Vue 3 前端构建后内嵌进 Spring Boot，单个 jar 即可运行；同时提供 Dockerfile，一条命令容器化部署。
- **PWA 体验**：支持添加到手机主屏幕、安全区适配、移动端优先布局。
- **可运维**：SQLite `VACUUM INTO` 每日自动备份并滚动保留；生产默认关闭 SQL 日志。
- **测试覆盖**：55 个后端测试 + 12 个前端测试，覆盖 AI 解析与兜底、鉴权与用户隔离、金额换算、余额联动、统计与定时备份。

## 功能

- 自然语言记账，AI 生成草稿后二次确认
- 多账户管理（现金 / 微信 / 支付宝 / 银行卡，可自定义），余额自动联动
- 分类管理（默认支出 9 类、收入 4 类，可自定义）
- 月度收支统计、分类占比图表
- 明细按月查询、编辑、删除
- CSV 导出：本月 / 全部
- 账号体系：注册、登录、修改密码、退出、切换账号
- AI 配置：Base URL / API Key / 模型，Key 脱敏展示
- 自动备份、Docker 部署、PWA

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 8、Spring Boot 2.7.18、MyBatis-Plus 3.5.7、HikariCP |
| 前端 | Vue 3、TypeScript、Vant 4、Pinia、Vue Router、ECharts、Vite |
| 数据库 | SQLite（`sqlite-jdbc`），金额以分为单位存储 |
| 鉴权 | HttpSession + HttpOnly / SameSite Cookie，PBKDF2WithHmacSHA256 |
| 部署 | 单可执行 jar（前端内嵌）或 Docker |

> 为兼容 Java 8 环境，后端使用 Spring Boot 2.7.x（最后一个支持 Java 8 的版本）。

## 架构

```mermaid
flowchart LR
    A["手机浏览器 / PWA"] -->|"REST · JSESSIONID"| B["Spring Boot 2.7<br/>API + 前端静态资源"]
    B --> C[("SQLite<br/>app.db")]
    B -->|"OpenAI 兼容 API"| D["LLM<br/>DeepSeek / OpenAI / ..."]
    B --> E["每日定时备份<br/>data/backups"]
```

核心流程：

1. 用户在记账页输入自然语言；
2. 后端把「当前用户的账户与分类」注入系统提示词，调用模型并强制使用 `record_transaction` 工具；
3. 模型返回结构化草稿，后端完成分类/账户校验、金额与时间归一化；
4. 用户确认后写入账目，并在同一事务内更新账户余额；
5. 统计页按月份聚合收支与分类占比。

## 快速开始

### 1. 构建前端

```bash
cd frontend
npm install
npm run build       # 产物写入 ../src/main/resources/static
```

### 2. 构建并启动后端

需要 JDK 8：

```bash
mvn clean package
java -jar target/ai-bookkeeping-0.0.1.jar
```

打开 `http://localhost:8080`。同一 Wi-Fi 下可用手机访问 `http://<电脑局域网IP>:8080`。

首次启动会自动创建 `data/app.db`，并写入：

- 用户 `admin / 123456`（PBKDF2 哈希），访问首页需先登录
- 账户：现金（默认）、微信、支付宝、银行卡
- 分类：支出 9 类、收入 4 类

登录页可直接注册新账号，新账号会自动获得默认账户与分类。**首次部署请登录后立即在「我的 → 修改密码」修改默认密码。**

### 开发模式

```bash
# 终端 1：后端（:8080）
mvn spring-boot:run

# 终端 2：前端（:5173，Vite 代理 /api 到 8080）
cd frontend && npm run dev
```

## AI 配置

支持两类配置，**数据库设置优先于环境变量**：

1. 应用内「我的 → AI 设置」填写 Base URL / API Key / 模型（读取时 Key 只显示后 4 位）。
2. 启动前设置环境变量：

```bash
AI_BASE_URL=https://api.deepseek.com/v1
AI_API_KEY=sk-xxx
AI_MODEL=deepseek-chat
```

任何 OpenAI 兼容的 Chat Completions 服务均可（DeepSeek、OpenAI、Moonshot、通义兼容模式、Ollama 等）。模型最好支持 function calling；不支持时会尝试解析 `message.content` 中的 JSON，仍失败则退回本地规则解析。

调用模型时会把当前用户的账户与分类列表注入提示词，因此 AI 可以直接使用你自定义的分类和账户。

## 自动备份

服务每天 03:30 用 SQLite 的 `VACUUM INTO` 生成一致性快照到 `data/backups`（Docker 下即 `/app/data/backups`），默认保留最近 7 份。可用环境变量调整：

- `APP_BACKUP_ENABLED`：是否启用，默认 `true`
- `APP_BACKUP_DIR`：备份目录，默认 `./data/backups`
- `APP_BACKUP_CRON`：Spring cron 表达式，默认 `0 30 3 * * *`
- `APP_BACKUP_KEEP`：保留份数，默认 `7`

## 项目结构

```text
├── pom.xml
├── Dockerfile
├── LICENSE
├── src/main/java/com/example/aibook/
│   ├── client/          # OpenAI 兼容 LLM 客户端与 DTO
│   ├── common/          # Result / ErrorCode / 异常 / 时间工具
│   ├── config/          # MyBatis-Plus、CORS、AI、备份配置
│   ├── controller/      # REST 接口
│   ├── initializer/     # 演示用户与种子数据
│   ├── mapper/          # MyBatis-Plus Mapper
│   ├── model/           # entity / dto / vo
│   ├── security/        # Session 拦截器、PBKDF2
│   ├── service/         # 业务规则（接口 + impl）
│   └── task/            # 定时备份
├── src/main/resources/
│   ├── application.yml
│   ├── schema.sql
│   ├── prompts/         # 记账系统提示词
│   └── static/          # 前端构建产物（自动生成）
├── src/test/java/       # 后端测试
└── frontend/            # Vue 3 前端
```

## 接口一览

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/health` | 健康检查（无需登录） |
| POST | `/api/auth/login` | 账号密码登录，建立会话 |
| POST | `/api/auth/register` | 注册并自动登录 |
| POST | `/api/auth/logout` | 退出登录 |
| GET | `/api/auth/me` | 当前登录用户（未登录返回 null） |
| PUT | `/api/auth/password` | 修改当前账号密码 |
| POST | `/api/ai/parse` | 解析自然语言（只写日志，无账务副作用） |
| GET/POST/PUT/DELETE | `/api/accounts` | 账户管理 |
| GET/POST/PUT/DELETE | `/api/categories` | 分类管理 |
| GET/POST | `/api/transactions` | 按月/全部、按类型查询，记一笔 |
| PUT/DELETE | `/api/transactions/{id}` | 修改/删除（联动余额） |
| GET | `/api/stats/monthly?month=yyyy-MM` | 月度统计与分类占比 |
| GET/PUT | `/api/settings/ai` | AI 配置（Key 脱敏） |

所有响应统一为 `{"code":0,"message":"ok","data":...}`；未登录访问受保护接口返回 HTTP 401。金额接口使用元（最多两位小数），数据库以分（BIGINT）存储。

## 测试

```bash
mvn test                    # 55 个后端测试
cd frontend && npm test     # 12 个前端测试
```

覆盖：鉴权与用户隔离、修改密码、AI 工具调用与规则兜底、自定义分类注入、金额转分与余额联动、按月/全部查询、统计百分比、定时备份、前端 Store 与 AI 草稿卡片。

## Docker

```bash
docker build -t ai-bookkeeping .
docker run -d --name ai-bookkeeping \
  -p 8080:8080 \
  -v ./data:/app/data \
  -e AI_API_KEY=sk-xxx \
  ai-bookkeeping
```

宿主机 `./data` 中包含 `app.db` 与 `backups/`。构建镜像使用 JDK 8 的 Maven 镜像，运行镜像使用 `eclipse-temurin:8-jre-jammy`（glibc），避免 sqlite-jdbc 原生库的 musl 兼容问题。

## 配置项

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `SERVER_PORT` | `8080` | HTTP 端口 |
| `APP_DATA_DIR` | `./data` | SQLite 数据目录 |
| `AI_BASE_URL` | `https://api.openai.com/v1` | OpenAI 兼容接口地址 |
| `AI_API_KEY` | 空 | API Key |
| `AI_MODEL` | `gpt-4o-mini` | 模型名 |
| `AI_TIMEOUT_MS` | `10000` | LLM 超时（毫秒） |
| `APP_BACKUP_ENABLED` | `true` | 是否启用自动备份 |
| `APP_BACKUP_DIR` | `./data/backups` | 备份目录 |
| `APP_BACKUP_CRON` | `0 30 3 * * *` | 备份 cron |
| `APP_BACKUP_KEEP` | `7` | 保留份数 |

## 安全说明

- 注册接口默认开放；如需部署到公网，建议置于 HTTPS 反向代理之后，或按需收紧注册入口。
- Session 保存在内存中：服务重启后需要重新登录，适合单实例部署。
- AI API Key 以明文存储在 SQLite 的 `app_setting` 表中，请妥善保护 `data/` 目录与备份文件。
- 请在首次部署后修改默认密码；修改密码目前不会强制其他设备下线。

## Roadmap

- [ ] 预算与超支提醒
- [ ] 数据导入与恢复（JSON / 备份还原）
- [ ] 多币种
- [ ] 会话持久化与改密后全端下线
- [ ] 升级 Spring Boot 3 / Java 17
- [ ] 更完善的无障碍与桌面端布局

## Contributing

欢迎 Issue 和 PR。提交前请确保：

```bash
mvn test
cd frontend && npm test && npm run build
```

## License

本项目基于 [MIT License](LICENSE) 开源。