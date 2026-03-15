# TaskManager Spring Boot 版本

基于 Spring Boot 3.4 的任务管理系统，迁移自 Python Flask 版本。

## 技术栈

- **Java**: OpenJDK 17
- **框架**: Spring Boot 3.4.2
- **构建工具**: Maven 3.9+
- **数据库**: H2 (开发) / PostgreSQL (生产)
- **ORM**: Spring Data JPA + Hibernate
- **CLI**: Picocli 4.7+

## 快速开始

### 1. 环境要求

- JDK 17 或更高版本
- Maven 3.9+

### 2. 构建项目

```bash
mvn clean package
```

### 3. 运行 Web 应用

```bash
mvn spring-boot:run
```

访问: http://localhost:5001

### 4. 运行 CLI

```bash
java -jar target/taskmanager-springboot-1.0.0.jar daily list
```

## REST API 端点

### 日任务 API

| 方法 | 端点 | 说明 |
|------|------|------|
| GET | `/api/daily?date=YYYY-MM-DD` | 获取日任务列表 |
| POST | `/api/daily` | 添加日任务 |
| PUT | `/api/daily/{taskId}` | 更新日任务 |
| DELETE | `/api/daily/{taskId}` | 删除日任务 |
| PUT | `/api/daily/reorder` | 重新排序 |

### 周任务 API

| 方法 | 端点 | 说明 |
|------|------|------|
| GET | `/api/weekly?year=YYYY&week=WN` | 获取周任务列表 |
| POST | `/api/weekly` | 添加周任务 |
| PUT | `/api/weekly/{taskId}` | 更新周任务 |
| DELETE | `/api/weekly/{taskId}` | 删除周任务 |
| PUT | `/api/weekly/reorder` | 重新排序 |

### 周目标 API

| 方法 | 端点 | 说明 |
|------|------|------|
| GET | `/api/weekly/goals` | 获取周目标列表 |
| POST | `/api/weekly/goals` | 添加周目标 |
| PUT | `/api/weekly/goals/{index}` | 更新周目标 |
| DELETE | `/api/weekly/goals/{index}` | 删除周目标 |

## 配置

编辑 `src/main/resources/application.yml`:

```yaml
taskmanager:
  data-dir: ./data              # 数据目录
  carryover:
    daily-lookback-days: 30     # 日任务回溯天数
    weekly-lookback-weeks: 4    # 周任务回溯周数
```

## 核心特性

### 1. 任务状态自动转换

- 进度 > 0 且状态为 TODO → 自动转为 IN_PROGRESS
- 进度 = 100 → 自动转为 DONE

### 2. 四象限优先级

- 紧急重要
- 紧急不重要
- 不紧急重要
- 不紧急不重要

### 3. 遗留任务结转

- 日任务：回溯 30 天
- 周任务：回溯 4 周
- 延迟完成任务自动标记

## 数据库

### H2 控制台

开发环境下访问: http://localhost:5001/h2-console

- JDBC URL: `jdbc:h2:file:./database/taskmanager`
- Username: `sa`
- Password: (留空)

### 生产环境 PostgreSQL

修改 `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskmanager
    username: your_username
    password: your_password
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

## 项目结构

```
src/main/java/com/taskmanager/
├── domain/              # 实体类
│   ├── Task.java
│   ├── WeeklyGoal.java
│   └── enums/          # 枚举类型
├── repository/         # JPA 仓库
├── service/            # 业务逻辑层
│   └── impl/
├── controller/         # REST API 控制器
├── cli/                # CLI 命令
├── util/               # 工具类
├── config/             # 配置类
└── listener/           # JPA 监听器
```

## 待实现功能

- [ ] CLI 命令行界面
- [ ] Markdown 导入导出
- [ ] 报告生成
- [ ] 定时任务（自动导出）
- [ ] 前端页面

## 许可证

与原 Python 版本保持一致
