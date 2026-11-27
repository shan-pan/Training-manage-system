import { createRouter, createWebHistory } from 'vue-router'
import { isLoggedIn } from '@/utils/auth'
import { isStudentLoggedIn } from '@/utils/studentAuth'

import AppLayout from '@/layout/AppLayout.vue'
import LoginEntryView from '@/views/login/LoginEntryView.vue'
import DashboardView from '@/views/dashboard/DashboardView.vue'
import CourseListView from '@/views/course/CourseListView.vue'
import ChapterListView from '@/views/chapter/ChapterListView.vue'
import PracticeListView from '@/views/practice/PracticeListView.vue'
import ClassListView from '@/views/class/ClassListView.vue'
import ClassDetailView from '@/views/class/ClassDetailView.vue'
import StudentListView from '@/views/student/StudentListView.vue'
import TeacherListView from '@/views/teacher/TeacherListView.vue'
import ProgressView from '@/views/progress/ProgressView.vue'
import CourseTypeView from '@/views/courseType/CourseTypeView.vue'
import InformationManageView from '@/views/information/InformationManageView.vue'
import CommentManageView from '@/views/comment/CommentManageView.vue'
import TopicManageView from '@/views/topic/TopicManageView.vue'
import AppraiseView from '@/views/appraise/AppraiseView.vue'
import StudentOrderView from '@/views/order/StudentOrderView.vue'
import TeacherProfileView from '@/views/profile/TeacherProfileView.vue'
import ViolationView from '@/views/moderation/ViolationView.vue'
import NotFoundView from '@/views/error/NotFoundView.vue'

import StudentLayout from '@/layout/StudentLayout.vue'
import StudentHomeView from '@/views/student/StudentHomeView.vue'
import StudentCourseDetailView from '@/views/student/StudentCourseDetailView.vue'
import StudentCartView from '@/views/student/StudentCartView.vue'
import StudentMyCoursesView from '@/views/student/StudentMyCoursesView.vue'
import StudentOrdersView from '@/views/student/StudentOrdersView.vue'
import StudentProfileView from '@/views/student/StudentProfileView.vue'
import StudentInformationListView from '@/views/student/StudentInformationListView.vue'
import StudentInformationDetailView from '@/views/student/StudentInformationDetailView.vue'
import StudentTopicListView from '@/views/student/StudentTopicListView.vue'
import StudentTopicDetailView from '@/views/student/StudentTopicDetailView.vue'
import StudentTopicFormView from '@/views/student/StudentTopicFormView.vue'
import StudentMessagesView from '@/views/student/StudentMessagesView.vue'
import StudentScoreView from '@/views/student/StudentScoreView.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginEntryView,
    meta: { title: '登录', public: true }
  },
  {
    path: '/admin/login',
    name: 'admin-login',
    component: LoginEntryView,
    meta: { title: '管理端登录', public: true }
  },
  {
    path: '/',
    component: AppLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: DashboardView,
        meta: { title: '首页看板' }
      },
      {
        path: 'course',
        name: 'course',
        component: CourseListView,
        meta: { title: '课程管理' }
      },
      {
        path: 'course/:id/chapter',
        name: 'chapter',
        component: ChapterListView,
        meta: {
          title: '章节管理',
          parentTitle: '课程管理',
          activeMenu: '/course'
        }
      },
      {
        path: 'course-type',
        name: 'course-type',
        component: CourseTypeView,
        meta: { title: '课程分类' }
      },
      {
        path: 'progress',
        name: 'progress',
        component: ProgressView,
        meta: { title: '学习进度' }
      },
      {
        path: 'practice',
        name: 'practice',
        component: PracticeListView,
        meta: { title: '实践管理' }
      },
      {
        path: 'class',
        name: 'class',
        component: ClassListView,
        meta: { title: '班级管理' }
      },
      {
        path: 'class/:id',
        name: 'class-detail',
        component: ClassDetailView,
        meta: {
          title: '班级详情',
          parentTitle: '班级管理',
          activeMenu: '/class'
        }
      },
      {
        path: 'students',
        name: 'students',
        component: StudentListView,
        meta: { title: '学生管理' }
      },
      {
        path: 'teachers',
        name: 'teachers',
        component: TeacherListView,
        meta: { title: '教师管理' }
      },
      {
        path: 'information',
        name: 'information',
        component: InformationManageView,
        meta: { title: '资讯管理' }
      },
      {
        path: 'comments',
        name: 'comments',
        component: CommentManageView,
        meta: { title: '评论管理' }
      },
      {
        path: 'topic',
        name: 'topic',
        component: TopicManageView,
        meta: { title: '话题问答' }
      },
      {
        path: 'appraise',
        name: 'appraise',
        component: AppraiseView,
        meta: { title: '课程评价' }
      },
      {
        path: 'student-order',
        name: 'student-order',
        component: StudentOrderView,
        meta: { title: '学生订单' }
      },
      {
        path: 'violations',
        name: 'violations',
        component: ViolationView,
        meta: { title: '内容风控' }
      },
      {
        path: 'profile',
        name: 'profile',
        component: TeacherProfileView,
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/student/login',
    name: 'student-login',
    component: LoginEntryView,
    meta: { title: '学生登录', public: true }
  },
  {
    path: '/student',
    component: StudentLayout,
    redirect: '/student/home',
    children: [
      {
        path: 'home',
        name: 'student-home',
        component: StudentHomeView,
        meta: { title: '课程商城', student: true }
      },
      {
        path: 'course/:id',
        name: 'student-course-detail',
        component: StudentCourseDetailView,
        meta: { title: '课程详情', student: true }
      },
      {
        path: 'cart',
        name: 'student-cart',
        component: StudentCartView,
        meta: { title: '购物车', student: true }
      },
      {
        path: 'my-courses',
        name: 'student-my-courses',
        component: StudentMyCoursesView,
        meta: { title: '我的课程', student: true }
      },
      {
        path: 'orders',
        name: 'student-orders',
        component: StudentOrdersView,
        meta: { title: '我的订单', student: true }
      },
      {
        path: 'messages',
        name: 'student-messages',
        component: StudentMessagesView,
        meta: { title: '消息中心', student: true }
      },
      {
        path: 'score',
        name: 'student-score',
        component: StudentScoreView,
        meta: { title: '积分中心', student: true }
      },
      {
        path: 'profile',
        name: 'student-profile',
        component: StudentProfileView,
        meta: { title: '个人中心', student: true }
      },
      {
        path: 'information',
        name: 'student-information',
        component: StudentInformationListView,
        meta: { title: '资讯', student: true }
      },
      {
        path: 'information/:id',
        name: 'student-information-detail',
        component: StudentInformationDetailView,
        meta: { title: '资讯详情', student: true }
      },
      {
        path: 'topic',
        name: 'student-topic',
        component: StudentTopicListView,
        meta: { title: '话题社区', student: true }
      },
      {
        path: 'topic/create',
        name: 'student-topic-create',
        component: StudentTopicFormView,
        meta: { title: '发布问题', student: true }
      },
      {
        path: 'topic/:id/edit',
        name: 'student-topic-edit',
        component: StudentTopicFormView,
        meta: { title: '编辑问题', student: true }
      },
      {
        path: 'topic/:id',
        name: 'student-topic-detail',
        component: StudentTopicDetailView,
        meta: { title: '话题详情', student: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: NotFoundView,
    meta: { title: '页面不存在', public: true }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const baseTitle = '企业内部培训管理系统'
  document.title = to.meta && to.meta.title ? `${to.meta.title} - ${baseTitle}` : baseTitle

  if (to.meta && (to.meta.public || to.meta.studentPublic)) return true

  // 学生端路由使用独立的学生 token
  if (to.path === '/student' || to.path.startsWith('/student/')) {
    if (!isStudentLoggedIn()) {
      return { path: '/student/login', query: { redirect: to.fullPath } }
    }
    return true
  }

  if (!isLoggedIn()) {
    return { path: '/admin/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
