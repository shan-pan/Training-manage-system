# 企业内部培训管理系统 · 前端

> 教师端管理后台 + 学生端学习门户
>
> **技术栈**：Vue 3 + Element Plus + Axios + Vue Router + Vite
>
> **数据来源**：全部页面均接入真实后端 `http://localhost:8080`。

---

## 快速开始

环境要求：Node.js ≥ 18（推荐 20 LTS）。教师端与学生端联调还需要：

- 后端 `Spring Boot` 运行在 `8080`
- MySQL `training_db` 已初始化
- Redis 已启动（签到 Bitmap、热门搜索；不可用时后端自动降级）

```bash
cd frontend
npm install
npm run dev
```

打开终端提示的地址，默认 `http://localhost:5173`。

### 登录入口

| 端 | 入口 | 测试账号 | 说明 |
| :--- | :--- | :--- | :--- |
| 教师端 | `/login` | `teacher1` / `123456` | `POST /api/auth/login`，后端校验 `role=0` |
| 学生端 | `/student/login` | `student1` / `123456` | `POST /api/student/login`，后端校验 `role=1` |

> 密码由后端 BCrypt 校验。执行 `src/main/resources/db/data.sql` 后，测试账号密码统一为 `123456`；未导入初始化数据时请使用账号的真实密码。

### 生产构建

```bash
npm run build
npm run preview
```

构建产物在 `dist/`。`vite.config.js` 已把 `/api`、`/uploads` 代理到后端 `8080`。

---

## 目录结构

```text
src/
├─ api/                 # 每个业务模块一个文件，全部指向真实后端
│  ├─ auth.js / studentAuth.js
│  ├─ course.js / chapter.js / courseType.js / practice.js
│  ├─ class.js / student.js / teacher.js
│  ├─ studentCourse.js / studentCart.js / studentOrder.js
│  ├─ studentProfile.js / studentAppraise.js / studentPractice.js
│  ├─ studentInformation.js / studentTopic.js / studentMessage.js / studentScore.js
│  ├─ progress.js / upload.js / violation.js
│  └─ dashboard.js / teacherInformation.js / teacherTopic.js / teacherAppraise.js / teacherOrder.js / teacherProfile.js
├─ components/          # PageHeader / AppPagination / StatusTag / CourseCover / ImageUploader
│  ├─ login/            # 教师端、学生端登录面板
│  └─ student/          # StudentCourseCard
├─ layout/              # 教师端 AppLayout/SidebarMenu；学生端 StudentLayout
├─ router/              # 路由表 + 教师/学生双登录守卫
├─ stores/              # teacher.js、student.js（登录态、积分、购物车数量）
├─ styles/              # 全局样式与品牌变量
├─ utils/               # request.js / studentRequest.js、auth.js / studentAuth.js、format.js
└─ views/
   ├─ login/            # 双端登录入口
   ├─ dashboard/        # 教师首页看板
   ├─ course/           # 课程列表 + 表单抽屉
   ├─ chapter/          # 章节管理
   ├─ courseType/       # 课程分类
   ├─ progress/         # 学习进度
   ├─ practice/         # 实践管理 + 报名名单
   ├─ class/            # 班级列表 + 班级详情
   ├─ student/          # 学生管理 + 学生端全部页面
   ├─ teacher/          # 教师管理
   ├─ information/      # 资讯管理
   ├─ comment/          # 评论管理
   ├─ topic/            # 话题问答（教师端）
   ├─ appraise/         # 课程评价
   ├─ order/            # 学生订单（教师端）
   ├─ moderation/       # 内容风控
   ├─ profile/          # 教师个人中心
   └─ error/            # 404
```

---

## 页面与路由

### 教师端

| 路由 | 页面 | 说明 |
| :--- | :--- | :--- |
| `/login` | 登录 | 真实 `POST /api/auth/login` |
| `/dashboard` | 首页看板 | 平台/教师统计、趋势、最新课程/评论/购买 |
| `/course` | 课程管理 | 查询、分页、新增/编辑、删除、上下架、跳章节 |
| `/course/:id/chapter` | 章节管理 | 章节排序、视频地址、批量保存 |
| `/course-type` | 课程分类 | 分类树 + 新增/编辑/删除 |
| `/progress` | 学习进度 | 按课程/班级查看学生进度 |
| `/practice` | 实践管理 | 课程/状态筛选、增删改、报名名单 |
| `/class` | 班级管理 | 查询、分页、增删改 |
| `/class/:id` | 班级详情 | 学生/课程/教师三个 Tab |
| `/students` | 学生管理 | 查询、分页、组合建号、编辑、详情、本周签到 |
| `/teachers` | 教师管理 | 教师账号 CRUD、改密 |
| `/information` | 资讯管理 | 列表、创建/编辑（HTML）、删除、评论 |
| `/comments` | 评论管理 | 资讯评论列表与删除 |
| `/topic` | 话题问答 | 答复、回复、采纳/取消/批量采纳/不采纳、删除 |
| `/appraise` | 课程评价 | 按课程查看统计与评价、删除 |
| `/student-order` | 学生订单 | 按学生查看订单/详情 |
| `/violations` | 内容风控 | 文本/图片违规记录、汇总、处置 |
| `/profile` | 个人中心 | 教师资料、头像、改密 |

### 学生端

| 路由 | 页面 | 说明 |
| :--- | :--- | :--- |
| `/student/login` | 学生登录 | 真实 `POST /api/student/login` |
| `/student/home` | 课程商城 | 搜索、热门词、分类、排序、分页（服务端筛选） |
| `/student/course/:id` | 课程详情 | 章节/实践/评价；收藏、点赞、加购、立即购买、报名、学习进度 |
| `/student/cart` | 购物车 | 真实购物车，过滤已购课程，积分结算 |
| `/student/my-courses` | 我的课程 | 已购课程 + 班级课程，合并展示学习进度 |
| `/student/orders` | 我的订单 | 订单列表/详情、支付、取消、退款 |
| `/student/messages` | 消息中心 | 站内信列表、未读数、已读、删除 |
| `/student/score` | 积分中心 | 总/日/周积分、明细、每日趋势 |
| `/student/profile` | 个人中心 | 真实积分、班级、签到、收藏/点赞、我的评价/实践、资料编辑 |
| `/student/information`、`/student/information/:id` | 资讯 | 列表/详情/评论/点赞/收藏/评论点赞 |
| `/student/topic`、`/student/topic/:id` | 话题社区 | 列表/详情/评论/回复/点赞/收藏/图片 |
| `/student/topic/create`、`/student/topic/:id/edit` | 发布/编辑问题 | 文字 + 图片上传 |

> 教师端学生管理路径为 `/students`，学生端统一使用 `/student/*`，两者互不冲突。

---

## 数据接入

### 请求封装

| 文件 | 用途 |
| :--- | :--- |
| `src/utils/request.js` | 教师端 axios 实例，自动携带教师 token；统一处理 `Result<T>`、`{success:false}` 与裸返回 |
| `src/utils/studentRequest.js` | 学生端 axios 实例，自动携带学生 token（与教师 token 分开存储） |

- token 存储：教师端 `token` / `user`，学生端 `student_token` / `student_profile`。
- 401：自动清理登录态；登录接口本身不跳转。
- 分页：后端 `PageHelper` 返回 `PageInfo { list, total, pageNum, pageSize, pages, ... }`。

### 已接入的后端能力

| 模块 | 前端页面 | 主要接口 |
| :--- | :--- | :--- |
| 登录 | 双端登录 | `/api/auth/login`、`/api/student/login`、`/api/student/profile` |
| 看板 | 教师首页 | `/api/dashboard/stats`、`/teacher/stats`、`/trend`、`/latest-*` |
| 课程 | 课程管理 / 商城 / 详情 | `/api/course/list`、`/search`、`/{id}`、`/detail/{id}`、`/types`、`/hot-searches` |
| 章节 | 章节管理 / 详情 | `/api/chapter/list/{courseId}`、`POST/PUT/DELETE /api/chapter` |
| 分类 | 课程分类 / 商城筛选 | `/api/course-type/tree`、`POST/PUT/DELETE /api/course-type` |
| 实践 | 实践管理 / 详情 / 个人中心 | `/api/practice/*`、`/api/student-practice/*` |
| 班级 | 班级管理 / 详情 | `/api/class/*`（含学生、课程、教师绑定） |
| 学生 | 学生管理 | `/api/student/list`、`/all-active`、`/{id}`、`/with-user`、`PUT/DELETE` |
| 教师 | 教师管理 / 个人中心 | `/api/teacher/list`、`/current`、`/{id}`、`/profile`、`/{id}/password` |
| 购物车 | 购物车 | `/api/cart/add|remove|remove-batch|clear|list|count|check|checkout` |
| 订单 | 我的订单 / 学生订单 | `/api/student/order/*`、`/api/order/*` |
| 评价 | 课程详情 / 个人中心 / 教师评价 | `/api/student-course-appraise/*`、`/api/teacher/appraise/*` |
| 收藏/点赞 | 详情 / 个人中心 | `/api/student/collection/*`、`/api/student/fancy/*` |
| 签到 | 个人中心 | `/api/student/checkin`、`/calendar`、`/streak` |
| 积分 | 积分中心 | `/api/student/score/*`、`/situation`、`/overview` |
| 进度 | 我的课程 / 课程详情 / 学习进度 | `/api/progress`、`/progress/student/*`、`/progress/course/*` |
| 资讯 | 资讯管理 / 资讯列表/详情 | `/api/information/*` |
| 话题 | 话题管理 / 社区 | `/api/topic-question/*` |
| 消息 | 消息中心 | `/api/message/*` |
| 风控 | 内容风控 | `/api/admin/violations/*` |
| 文件 | 封面/视频/头像/话题图片 | `/api/upload/video|image|avatar`、`DELETE /api/upload/{type}/{filename}` |

### ID 语义

| 字段 | 含义 | 前端使用场景 |
| :--- | :--- | :--- |
| `userId` | `user.id` | 登录、资讯/话题评论作者 |
| `stuId` | `student.id` | 收藏/点赞、实践报名、购物车、订单、签到、积分 |
| `teaId` | `teacher.id` | 课程、实践、班级归属教师 |

---

## 关键业务规则

- **积分**：1 元 = 10 积分；每日签到 +10；章节首次完成 +5；购物车结算与立即购买按 `课程价格 × 10` 扣减。
- **签到**：以服务端签到记录为准，个人中心的周打卡条来自后端实时计算的 `clock`；今日是否已签到取 `checkinDate` / `POST /api/student/checkin` 的结果。
- **订单**：订单 `amount` 统一按积分记录（`amount_unit=points`）；状态 `0` 待支付、`1` 已支付、`2` 已取消、`3` 已退款。部分订单可能使用 `cent` 单位，页面按 `amountUnit` 展示。
- **收藏/点赞**：课程详情与个人中心均调用真实接口。
- **学习进度**：详情页上报播放位置与学习时长；后端累计秒数并派生分钟数，章节完成后只发一次积分。
- **班级**：加入学生/分配课程时后端会自动补建订单记录（不扣积分），前端操作前有提示。
- **上传**：视频 ≤ 520MB，图片 ≤ 5MB，头像 ≤ 2MB；统一返回 `/uploads/...` 地址。
- **资讯正文**：后端允许 HTML，前端渲染前会移除脚本/事件属性，并对图片加载失败做占位。

---

## 字段约定

- 字段名保持后端 camelCase：`couName`、`teaId`、`chaIndex`、`classStuNum`、`stuStudyTime`、`stuScore`、`clock` 等。
- 日期统一展示 `yyyy-MM-dd HH:mm:ss`。
- 课程价格 `couPrice` 单位为**元**。
- 订单 `amount` 单位为**积分**（`amount_unit=points`）；`cent` 单位按分换算。
- `stuStudyTime` 单位为**分钟**，后端由 `study_seconds` 派生。
- `clock` 为后端按本周实时计算的 7 位 0/1 字符串，分别代表周一至周日，为只读展示字段。

---

## 相关文档

- 后端说明与接口总览：[../README.md](../README.md)
- 在线接口文档：`http://localhost:8080/swagger-ui/index.html`
