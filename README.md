# 企业内部培训管理系统

> 面向企业内部培训的「课程学习 + 班级管理 + 积分商城 + 社区互动」一体化平台
>
> 后端：Spring Boot 3.4.3 · MyBatis · JWT · MySQL 8 · Redis　｜　前端：Vue 3 · Element Plus · Vite（同仓库 [`frontend/`](frontend/)）

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.0.4-red.svg)](https://mybatis.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883.svg)](https://vuejs.org/)
[![JDK](https://img.shields.io/badge/JDK-17%2B-orange.svg)](https://www.oracle.com/java/)

---

## ✨ 项目简介

本系统采用前后端分离架构，包含**教师端管理后台**与**学生端学习门户**两套界面，共用同一套 REST API。

- **教师端**：课程 / 章节 / 实践 / 班级 / 学生管理，资讯发布，话题答疑与采纳，课程评价与学生订单查询，数据看板，个人中心。
- **学生端**：课程商城与搜索、课程详情、购物车与积分结算、我的课程、订单、个人中心、每日签到、学习进度与积分明细、资讯、话题社区、实践报名、课程评价。
- **平台能力**：JWT 无状态鉴权与角色校验、Redis Bitmap 签到、统一积分账本、站内消息、内容风控记录、文件上传与静态资源访问、Swagger/OpenAPI 文档。

后端当前包含 **15 个业务模块、27 个 Controller、约 200 个 REST 接口、34 个 MyBatis Mapper、46 张数据表**。

---

## 🧱 技术栈

| 层次 | 技术选型 |
| :--- | :--- |
| 开发语言 | Java 17+ |
| 应用框架 | Spring Boot 3.4.3（Web / Security / Validation / Actuator / Data Redis） |
| 持久层 | MyBatis 3.0.4 + XML Mapper + PageHelper 1.4.6 |
| 数据库 | MySQL 8（`training_db`，库名可改） |
| 缓存 | Redis（签到 Bitmap、热门搜索 ZSet，非强依赖） |
| 认证 | JWT（jjwt 0.11.5，HS256，默认 24h）+ BCrypt |
| 接口文档 | springdoc-openapi 2.8.6（Swagger UI） |
| 工具 | Lombok、Maven |
| 前端 | Vue 3.5、Element Plus、Axios、Vue Router、Vite 6 |

---

## 🏗️ 系统架构

```mermaid
graph LR
    T[教师端 Web] -->|REST + JWT| API[Spring Boot :8080]
    S[学生端门户] -->|REST + JWT| API
    API --> DB[(MySQL 8<br/>training_db)]
    API --> R[(Redis<br/>签到 Bitmap / 热门搜索)]
    API --> FS[本地文件系统<br/>uploads/]
    API --> DOC[Swagger UI<br/>/swagger-ui/index.html]
```

请求链路：

```text
浏览器 → Vite Dev Server(/api、/uploads 代理) → Spring Boot :8080
       → JwtAuthenticationFilter(校验 token，写入 userId)
       → Controller(参数校验 + AuthUtil 角色/归属校验)
       → Service(事务与业务规则) → MyBatis Mapper → MySQL / Redis
```

---

## 📁 目录结构

```text
Training-manage-system-backend-master/
├── src/main/java/com/company/training/
│   ├── TrainingApplication.java          # 启动类（MapperScan / 事务）
│   ├── common/
│   │   ├── config/                       # Security / Web(CORS、静态资源) / Redis / MyBatis
│   │   ├── security/                     # JwtUtil、JwtAuthenticationFilter、AuthUtil
│   │   ├── util/                         # 图片等工具类
│   │   └── web/                          # Result、BusinessException、GlobalExceptionHandler
│   └── modules/
│       ├── auth/                         # 登录、BCrypt、JWT 签发
│       ├── teacher/                      # 教师资料与账号
│       ├── student/                      # 学生档案、组合建号、购课、班级课程
│       ├── course/                       # 课程、章节、分类、搜索、上下架
│       ├── clazz/                        # 班级、成员、班级课程、教师绑定
│       ├── practice/                     # 实践项目、学生报名
│       ├── order/                        # 购物车、订单、支付/取消/退款
│       ├── interaction/                  # 课程评价、收藏、点赞
│       ├── information/                  # 资讯、评论、点赞/收藏
│       ├── community/                    # 话题问答、回答、采纳、图片
│       ├── learning/                     # 签到、积分账本、学习进度
│       ├── dashboard/                    # 教师/平台看板统计
│       ├── message/                      # 站内信
│       ├── moderation/                   # 文本/图片违规处置
│       └── file/                         # 视频/图片/头像上传与删除
├── src/main/resources/
│   ├── application.yml                   # 数据源、Redis、上传、JWT、端口
│   ├── db/                               # schema.sql（建表）+ data.sql（初始化数据）
│   └── mapper/**/*.xml                   # MyBatis 映射
├── src/test/java/                        # 签到/进度/积分/消息单元测试
├── frontend/                             # Vue 3 教师端 + 学生端
├── uploads/                              # 运行期上传目录（相对项目根目录）
└── pom.xml
```

---

## 🚀 快速开始

### 1. 环境要求

| 组件 | 版本 | 说明 |
| :--- | :--- | :--- |
| JDK | 17+ | Spring Boot 3.x 最低要求 |
| Maven | 3.6+ | 使用 `mvn` 构建 |
| MySQL | 8.0+ | 默认库名 `training_db` |
| Redis | 6+（推荐） | 签到 Bitmap、热门搜索；不可用时自动降级 |
| Node.js | 18+（推荐 20 LTS） | 仅前端需要 |

### 2. 初始化数据库

默认连接信息见 [`application.yml`](src/main/resources/application.yml)：`localhost:3306/training_db`，账号 `training_db`，密码 `200211`（**部署前请改为环境变量或本地配置**）。

```bash
# 1) 创建库与账号（示例）
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS training_db DEFAULT CHARSET utf8mb4;
CREATE USER IF NOT EXISTS 'training_db'@'localhost' IDENTIFIED BY '200211';
GRANT ALL PRIVILEGES ON training_db.* TO 'training_db'@'localhost'; FLUSH PRIVILEGES;"

# 2) 建表（46 张表，只含结构）
mysql -utraining_db -p training_db < src/main/resources/db/schema.sql

# 3) 写入初始化数据（重点覆盖课程、章节、实践、订单、评价等）
mysql -utraining_db -p training_db < src/main/resources/db/data.sql
```

| 脚本 | 作用 | 是否必须 |
| :--- | :--- | :--- |
| [`schema.sql`](src/main/resources/db/schema.sql) | 46 张表的完整建表语句，只含结构、不含数据 | 必须 |
| [`data.sql`](src/main/resources/db/data.sql) | 初始化数据：6 名教师、30 名学生、24 个分类、40 门课程、220 个章节、40 个实践、6 个班级、120 笔订单及评价/收藏/签到/资讯/话题等 | 建议 |

> `schema.sql` 适用于空数据库；执行前请确认目标库为空。
> `data.sql` 会先 `TRUNCATE` 全部 46 张表再写入，可重复执行。签到记录写在 `student_clock` 表；若 Redis 中尚无签到位，可调用 `POST /api/admin/checkin/rebuild?month=YYYY-MM` 重建，或等待新签到写入。

### 3. 关键配置

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `server.port` | `8080` | 后端端口 |
| `spring.datasource.*` | `localhost:3306/training_db` | MySQL 连接 |
| `spring.data.redis.*` | `localhost:6379`，密码 `200211` | 支持 `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` 覆盖 |
| `jwt.secret` / `jwt.expiration` | 固定密钥 / `86400000` | **生产环境务必替换密钥** |
| `app.auth.enabled` | `true` | 全局 token 校验开关（默认开启） |
| `app.checkin.*` | Bitmap 前缀、TTL 400 天、Redis 降级开关 | 签到 |
| `file.upload.*` | `uploads/video`、`uploads/img`、`uploads/avatar` | 相对项目根目录 |
| `spring.servlet.multipart.*` | 单文件 520MB | 视频上传上限 |

### 4. 启动后端

```bash
# 开发运行
mvn spring-boot:run

# 打包运行
mvn clean package -DskipTests
java -jar target/training-manage-system-2026-1.0-SNAPSHOT.jar
```

启动后：

- 服务地址：`http://localhost:8080`
- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- 健康检查：`http://localhost:8080/actuator/health`

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认访问 `http://localhost:5173`。Vite 已把 `/api`、`/uploads` 代理到 `8080`，前端细节见 [frontend/README.md](frontend/README.md)。

测试账号（统一密码为 `123456`）：

| 端 | 入口 | 账号 |
| :--- | :--- | :--- |
| 教师端 | `/login` | `teacher1` / `teacher2` 等 |
| 学生端 | `/student/login` | `student1` / `student2` 等 |

### 6. 运行测试

```bash
mvn test
```

共 10 个基于 Mockito 的测试类，覆盖签到、进度、积分、消息、文件上传、鉴权与 Controller，无需启动 MySQL/Redis。

### 7. 日志

后端默认输出 **INFO 级别、仅控制台** 日志，格式为：

```text
2026-11-26 10:30:15.123 INFO  [http-nio-8080-exec-1] c.c.t.m.a.s.i.AuthServiceImpl - 登录成功: username=teacher1, role=0, userId=1001
```

- 登录、课程/章节、班级、购物车/订单、积分、签到、进度、消息、文件上传等关键操作会有对应的 INFO/WARN/ERROR 日志。
- 认证失败、权限拒绝、参数校验失败、重复操作、积分不足、Redis 降级等会输出 WARN。
- 未处理异常、事务/数据库/IO 失败会输出 ERROR 并带堆栈。
- **不会记录密码、Token、Authorization Header 和请求体。**

查看 SQL 或更详细日志：

```bash
# Windows PowerShell
$env:APP_LOG_LEVEL="DEBUG"; mvn spring-boot:run

# Linux / macOS / Git Bash
APP_LOG_LEVEL=DEBUG mvn spring-boot:run
```

`APP_LOG_LEVEL=DEBUG` 会同时打开应用 DEBUG 日志和 MyBatis Mapper 的 SQL/参数输出；默认 INFO 不打印 SQL。

> Windows 终端中文乱码时，先执行 `chcp 65001` 切到 UTF-8。

---

## 🔐 认证与权限

### 登录

| 端 | 接口 | 角色限制 | 返回结构 |
| :--- | :--- | :--- | :--- |
| 教师 | `POST /api/auth/login` | `user.role = 0` | `Result<LoginResponse>`：`{code,message,data:{token,userInfo:{id,username,role}}}` |
| 学生 | `POST /api/student/login` | `user.role = 1` | 裸结构：`{success,message,token,user}` |

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"teacher1","password":"123456"}'
```

- 密码校验：BCrypt `matches`；存量明文密码在首次登录成功后自动升级为 BCrypt 哈希。
- JWT：HS256，`sub = user.id`，默认有效期 24 小时；请求头 `Authorization: Bearer <token>`（也接受不带 `Bearer ` 前缀的 token）。

### 全局过滤器

`JwtAuthenticationFilter` 对除白名单外的所有请求校验 token，并把 `userId` 写入 request attribute：

- 白名单：`/`、`/api/auth/login`、`/api/student/login`、`/error`、`/uploads/**`、`/swagger-ui/**`、`/v3/api-docs/**`、`/actuator/**`、`OPTIONS` 预检。
- 未携带或 token 无效：返回 HTTP 401 与 `{"code":401,"message":"...","data":null}`。

### 角色与归属校验

`AuthUtil` 在前置过滤器之后按数据库中的 `user.role` 做细粒度校验：

| 方法 | 作用 |
| :--- | :--- |
| `requireTeacher` | 仅 `role=0` 教师可访问 |
| `requireStudent` | 仅 `role=1` 学生可访问 |
| `requireAdmin` | `role=2` 或 `app.auth.admin-usernames` 白名单中的管理员 |
| `requireSelfOrTeacher` | 学生只能访问自己的 `stuId` 数据，教师可跨学生访问 |
| `requireSelfTeacher` | 教师只能操作自己的 `teacherId`；管理员可跨教师 |
| `requireClassTeacher` | 只有绑定了该班级的教师（`teacher_class`）或管理员可修改班级 |
| `requireCourseAccess` | 学生必须已购买课程，或通过班级获得课程，才能学习/评价/报名 |
| `requireCommentOwnerOrTeacher` | 评论作者本人、教师或管理员可删除评论 |
| `currentUserId` / `currentUser` | 当前登录用户 |
| `currentStudentId` / `currentTeacherId` | 当前登录人对应的 `student.id` / `teacher.id` |

管理员通过 `app.auth.admin-usernames` 用户名白名单授予（逗号分隔，默认 `teacher1`，可用环境变量 `APP_ADMIN_USERNAMES` 覆盖）。

这些 helper 已接入班级管理、资讯/话题评论、教师自服务、课程评价、学习进度、实践报名等关键接口。注意：

- 教师新增/删除、班级教师绑定/解绑要求管理员；普通教师只能修改自己的资料/密码。
- 班级修改、学生/课程分配要求当前教师已绑定该班级（`teacher_class`）；新班级创建仍使用 `requireTeacher`，创建后由管理员先绑定教师。
- 课程评价提交/学习进度/实践报名要求已购买课程或通过班级获得课程。

### ID 语义（重要）

| 字段 | 含义 | 典型场景 |
| :--- | :--- | :--- |
| `userId` | `user.id` | 登录、资讯/话题评论作者 |
| `stuId` | `student.id` | 课程收藏/点赞、实践报名、购物车、订单、签到、积分 |
| `teaId` | `teacher.id` | 课程、实践、班级归属教师 |

### 统一响应

大部分接口返回：

```json
{ "code": 200, "message": "success", "data": {} }
```

- 业务异常由 `GlobalExceptionHandler` 统一转换为 `Result`，`400/401/403/404` 使用对应 HTTP 状态码。

---

## 📚 接口总览

完整参数与在线调试请打开 Swagger UI。下表为主要接口分组（省略了部分同类 CRUD 明细）。

### 认证与人员

| 模块 | 主要接口 | 说明 |
| :--- | :--- | :--- |
| 认证 | `POST /api/auth/login`、`POST /api/student/login` | 教师 / 学生登录 |
| 教师 | `GET /api/teacher/current`、`/list`、`/{id}`、`/{id}/account`、`/{teacherId}/classes` | 当前教师、列表、详情、账号、所带班级 |
| 教师管理 | `POST /api/teacher`、`PUT /api/teacher/{id}`、`PUT /api/teacher/{id}/password`、`DELETE /api/teacher/{id}`、`PUT /api/teacher/profile` | 教师账号 CRUD、改密、个人资料 |
| 学生 | `GET /api/student/list`、`/all-active`、`/{id}`、`/profile` | 学生分页、活跃学生、详情、学生本人资料 |
| 学生管理 | `POST /api/student`、`POST /api/student/with-user`、`PUT /api/student`、`DELETE /api/student/{id}` | 学生 CRUD；`with-user` 事务内同时创建 `user(role=1)` 与 `student` |

### 课程与学习内容

| 模块 | 主要接口 | 说明 |
| :--- | :--- | :--- |
| 课程 | `GET /api/course/list`、`/search`、`/{id}`、`/detail/{courseId}`、`/types`、`/hot-searches` | 分页、搜索、详情聚合、分类树、热门搜索 |
| 课程管理 | `POST /api/course`、`PUT /api/course`、`DELETE /api/course/{id}`、`PUT /api/course/{id}/status` | 课程 CRUD、上下架（0 草稿 / 1 上架 / 2 下架），教师只能操作自己的课程 |
| 课程互动 | `POST /api/course/{id}/click`、`POST /api/course/{id}/share`、`GET /api/course/{id}/students` | 点击、分享计数、课程学生名单 |
| 章节 | `GET /api/chapter/list/{courseId}`、`POST/PUT /api/chapter`、`DELETE /api/chapter/{id}`、`POST /api/chapter/batch` | 章节 CRUD、排序、批量保存；增删自动维护 `cou_cata_num` |
| 分类 | `GET /api/course-type/tree`、`/children/{parentId}`；`POST/PUT/DELETE /api/course-type` | 分类树与 CRUD |
| 实践 | `GET /api/practice/all`、`/list/{courseId}`、`/teacher/{teacherId}`；`POST/PUT /api/practice`、`DELETE /api/practice/{id}` | 实践项目 CRUD |
| 实践报名 | `GET /api/student-practice/practice/{practiceId}`、`/student/{studentId}`；`POST/PUT /api/student-practice`、`DELETE /api/student-practice/{id}` | 报名、取消、名单 |

### 班级、订单与互动

| 模块 | 主要接口 | 说明 |
| :--- | :--- | :--- |
| 班级 | `GET /api/class/list`、`/all`、`/{id}`；`POST/PUT /api/class`、`DELETE /api/class/{id}` | 班级 CRUD，`class_stu_num` 自动维护 |
| 班级成员 | `GET /api/class/{classId}/students`、`/available-students`；`POST /api/class/{classId}/students/{studentId}`、`POST /api/class/{classId}/students/batch`、`DELETE ...` | 成员查询、批量加入、移除 |
| 班级课程 | `GET /api/class/{classId}/courses`、`/available-courses`；`POST/DELETE /api/class/{classId}/courses/{courseId}` | 课程分配与移除 |
| 班级教师 | `GET /api/class/{classId}/teachers`、`POST/DELETE /api/class/{classId}/teachers/{teacherId}` | 教师绑定 |
| 购物车 | `POST /api/cart/add`、`DELETE /api/cart/remove`、`DELETE /api/cart/remove-batch`、`DELETE /api/cart/clear`、`GET /api/cart/list`、`GET /api/cart/count`、`GET /api/cart/check`、`POST /api/cart/checkout` | 加购、移除、清空、结算（积分扣减） |
| 学生订单 | `GET /api/student/order/list/{stuId}`、`/detail/{orderId}`、`/list-with-summary/{stuId}`、`/purchased-courses/{stuId}`、`POST /api/student/order/{id}/pay`、`PUT /api/student/order/{id}/status` | 订单列表/详情、支付、取消/退款 |
| 教师订单 | `GET /api/order/list`、`GET /api/order/{id}` | 教师端订单查询 |
| 购课 | `GET /api/student/course/purchased/{courseId}`、`POST /api/student/course/purchase`、`GET /api/student/courses` | 购买状态、立即购买、已购课程 |
| 课程评价 | `GET /api/student-course-appraise/course/{couId}`、`/course/{couId}/statistics`、`/my-appraises`；`POST /api/student-course-appraise/submit`、`DELETE /{id}` | 评价列表、统计、提交/删除 |
| 收藏 / 点赞 | `POST /api/student/collection/add`、`DELETE /api/student/collection/remove`、`GET /api/student/collection/list/{stuId}`、`/check`、`/count/{couId}`（`fancy` 同构） | 课程收藏与点赞 |
| 教师评价 | `GET /api/teacher/appraise/course/{couId}`、`DELETE /api/teacher/appraise/{id}` | 教师查看/删除课程评价 |

### 资讯、社区与消息

| 模块 | 主要接口 | 说明 |
| :--- | :--- | :--- |
| 资讯 | `GET /api/information/list`、`/{id}`、`/teacher/{teaId}`；`POST /api/information`、`PUT /{id}`、`DELETE /{id}` | 资讯 CRUD |
| 资讯评论 | `GET /api/information/{id}/comments`、`/comments`、`/comments/{commentId}/replies`；`POST /api/information/{infoId}/comments`、`DELETE /comments/{commentId}` | 评论与回复 |
| 资讯互动 | `POST/DELETE /api/information/{infoId}/like/{stuId}`、`/collect/{stuId}`、`/comments/{commentId}/like/{stuId}`；各 `status` 查询 | 点赞、收藏、评论点赞 |
| 话题问答 | `GET /api/topic-question/list`、`/{id}`、`/student/{stuId}`、`/class/{classId}`、`/types`；`POST /create`、`PUT /update/{id}`、`DELETE /delete/{id}` | 问题 CRUD |
| 话题互动 | `POST /like/{id}`、`POST /collect/{id}`、`GET /{id}/collect/status/{stuId}`、`GET /collected` | 点赞、收藏、我的收藏 |
| 话题回答 | `GET /{id}/comments`、`/comments/{commentId}/replies`；`POST /{id}/comments`、`DELETE /comments/{commentId}`；评论点赞 | 回答、回复、评论点赞 |
| 采纳 | `PUT /{id}/adopt`、`PUT /{id}/cancel-adopt`、`PUT /batch-adopt`、`PUT /{id}/reject` | 教师采纳/取消/批量采纳/不采纳 |
| 话题图片 | `GET /{id}/images`、`POST /{id}/images`、`DELETE /images/{imageId}` | 图片关联 |
| 站内信 | `GET /api/message/list`、`/unread-count`、`/summary`；`PUT /{id}/read`、`PUT /read-all`、`DELETE /{id}` | 学生/教师自动识别身份 |
| 风控 | `GET /api/admin/violations/context`、`/image`、`/summary`；`PUT /api/admin/violations/{type}/{id}/handle` | 违规记录分页、汇总与处置 |

### 学习、看板与文件

| 模块 | 主要接口 | 说明 |
| :--- | :--- | :--- |
| 签到 | `POST /api/student/checkin`、`GET /api/student/checkin/calendar`、`/streak` | 每日签到、月历、连续天数 |
| 签到运维 | `POST /api/admin/checkin/rebuild?month=YYYY-MM` | 按 `student_clock` 重建 Redis Bitmap（教师 token） |
| 学习进度 | `POST /api/progress`、`GET /api/progress/student/{stuId}`、`/student/{stuId}/course/{couId}`、`/course/{couId}/students` | 上报进度、学生进度、章节进度、教师查看班级进度 |
| 积分 | `GET /api/student/score/details`、`/score/summary`、`/situation` | 积分明细、总/日/周汇总、每日趋势 |
| 学习概览 | `GET /api/student/overview` | 积分、学习时长、班级数、收藏数、连续签到 |
| 看板 | `GET /api/dashboard/stats`、`/teacher/stats`、`/trend`、`/latest-courses`、`/latest-comments`、`/latest-purchases` | 平台/教师统计、趋势、最新动态 |
| 文件 | `POST /api/upload/video`、`/image`、`/avatar`、`DELETE /api/upload/{type}/{filename}` | 视频/图片/头像上传与删除，字段名 `file` |
| 静态资源 | `GET /uploads/**` | 映射到项目根目录 `uploads/` |

---

## ⚙️ 核心业务规则

### 积分体系

所有加减分统一经过 `ScoreService.award(stuId, points, way, detail, date)`，一次事务内同步三处数据，保证账实一致：

- `student.stu_score`：当前总积分；
- `student_score_detail`：每笔变动（`points` 正加负减）；
- `today_situation`：按天汇总净变动。

兑换比例固定为 **1 元 = 10 积分**：

| 场景 | 变动 | 备注 |
| :--- | :--- | :--- |
| 每日签到 | +10 | 每天仅一次，Redis + 数据库双重幂等 |
| 完成章节 | +5 | `student_course_progress.score_awarded` 保证每章只发一次 |
| 购物车结算 / 立即购买 | 按课程价格 × 10 扣减 | 积分不足抛业务异常并回滚 |
| 订单退款 | 按 `ScoreService` 返还 | 见订单状态流转 |

### 签到（Redis Bitmap）

- Key：`training:checkin:stu:{stuId}:{yyyy-MM}`，offset = `dayOfMonth - 1`，TTL 默认 400 天。
- Lua 脚本原子执行 `SETBIT` + `EXPIRE`，返回旧位判断是否首次签到。
- `student_clock` 作为审计落库，`(stu_id, check_date)` 唯一索引兜底。
- Redis 不可用时自动降级为数据库判定（`app.checkin.redis-fallback=true`）。
- 数据库或积分写入失败会回滚 Redis 位，保证幂等。
- 本周打卡串由 `student_clock` / Redis 实时计算。

### 学习进度

`POST /api/progress` 接收章节、播放位置、本次学习秒数、媒体总时长：

- 当 `position >= mediaDuration` 或前端显式 `completed=true` 时标记章节完成；
- 学习秒数累加到 `student.study_seconds`，分钟数由 SQL 派生；
- 章节首次完成发放 5 积分，条件更新 `score_awarded` 防止并发重复发放。

### 课程与搜索

- 课程状态：`0` 草稿、`1` 上架、`2` 下架；`GET /api/course/search` 默认只返回上架课程。
- 搜索关键词写入 Redis ZSet（`training:search:hot`），保留前 100，读取前 10；Redis 故障时返回默认热词。
- 课程价格按**整数元**存储与录入；名称最长 20 字，分类只能选择二级叶子节点。
- 写操作校验课程归属：教师只能修改/删除自己创建的课程及其章节。

### 订单与班级

- 购物车结算、立即购买、待支付订单支付/退款路径中，订单 `amount` 统一按**积分**存储（`amount_unit=points`）；状态 `0` 待支付、`1` 已支付、`2` 已取消、`3` 已退款。
- 购物车结算与立即购买都先扣积分、再生成订单/明细、累加课程购买数，并发送站内信。
- 班级加入学生或分配课程时，会为相关学生自动补建订单（不扣积分），用于形成“已购/可学”关系。
- 班级人数由加入/移除操作维护。

### 消息与风控

- `message_system` 同时支持学生（`stu_id = student.id`）与教师（`tea_id = teacher.id`）接收。
- 消息类型 `role`：`1` 系统、`2` 订单、`3` 采纳/驳回、`4-11` 违规处理。
- 风控接口使用教师 token 或管理员白名单：处置违规会逻辑删除记录、累加用户违规次数并向作者发送通知。

### 文件上传

| 类型 | 接口 | 权限 | 格式 | 大小上限 |
| :--- | :--- | :--- | :--- | :--- |
| 视频 | `POST /api/upload/video` | 仅教师 | MP4 / WebM / MOV / AVI | 500MB |
| 图片 | `POST /api/upload/image` | 教师 / 学生 | JPG / JPEG / PNG / GIF | 5MB |
| 头像 | `POST /api/upload/avatar` | 教师 / 学生 | JPG / JPEG / PNG / GIF / BMP | 2MB |

- 上传会校验扩展名、Content-Type、文件头（图片用 `ImageIO`，视频校验 MP4/WebM/AVI magic bytes），并限制图片像素尺寸；JPG/PNG 会重新编码以清理 EXIF。
- 文件名使用 UUID 重命名，元数据写入 `sys_file`（上传人、类型、大小、MIME、SHA-256、状态）。
- 删除接口校验上传人/教师身份、文件名白名单、canonical path，并拒绝删除仍被课程/章节/资讯/话题引用的文件。
- 每天 03:30 自动清理超过 24 小时且未被业务表引用的孤儿文件，可通过 `file.cleanup.*` 调整。
- `/uploads/**` 已放行鉴权并映射到项目根目录下的 `uploads/`，需保证运行用户对该目录有写权限；`uploads/` 已加入 `.gitignore`。

---

## 🗄️ 数据库说明

默认库 `training_db`，共 46 张表，按领域划分：

| 领域 | 主要表 |
| :--- | :--- |
| 用户与人员 | `user`、`teacher`、`student` |
| 课程内容 | `course`、`course_type`、`chapter`、`practice`、`course_appraise` |
| 班级 | `class`、`student_class`、`course_class`、`teacher_class` |
| 学习与积分 | `student_course`、`student_course_progress`、`student_clock`、`student_score_detail`、`today_situation`、`learning_progress` |
| 订单 | `student_order`、`student_order_detail`、`student_course_cart` |
| 课程互动 | `student_course_appraise`、`student_course_collection`、`student_course_fancy`、`course_interaction` |
| 资讯 | `information`、`information_like`、`information_collection`、`information_comments`、`information_comments_like` |
| 话题社区 | `topic_question`、`topic_question_img`、`topic_question_comment`、`topic_question_like`、`topic_question_collection`、`topic_question_comment_like` |
| 消息 | `message_system`、`message_comments`、`message_like` |
| 内容风控 | `context_violations`、`image_violations`、`user_violations`、`context_subtype`、`image_subtype` |
| 文件 | `sys_file`（上传人、大小、MIME、SHA-256、状态） |

---

## 🔗 相关文档

- 前端说明与页面/路由清单：[frontend/README.md](frontend/README.md)
- 在线接口文档：`http://localhost:8080/swagger-ui/index.html`

---

<p align="center">企业内部培训管理系统 · 教师端 + 学生端 · Spring Boot 3 + Vue 3</p>
