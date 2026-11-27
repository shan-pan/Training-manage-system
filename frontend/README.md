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

打开终端提示的地址，默认 `http://localhost:5173`。

### 登录入口

| 端 | 入口 | 测试账号 | 说明 |
| :--- | :--- | :--- | :--- |
| 教师端 | `/login` | `teacher1` / `123456` | `POST /api/auth/login`，后端校验 `role=0` |
| 学生端 | `/student/login` | `student1` / `123456` | `POST /api/student/login`，后端校验 `role=1` |

> 密码由后端 BCrypt 校验。执行 `src/main/resources/db/data.sql` 后，测试账号密码统一为 `123456`；未导入初始化数据时请使用账号的真实密码。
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
## 相关文档

- 后端说明与接口总览：[../README.md](../README.md)
- 在线接口文档：`http://localhost:8080/swagger-ui/index.html`
