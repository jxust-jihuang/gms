import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import MainLayout from '@/layouts/MainLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '工作台' }
      },
      {
        path: 'system/users',
        name: 'Users',
        component: () => import('@/views/system/UserView.vue'),
        meta: { title: '用户管理', roles: ['ADMIN'] }
      },
      {
        path: 'base/colleges',
        name: 'Colleges',
        component: () => import('@/views/base/CollegeView.vue'),
        meta: { title: '学院管理', roles: ['ADMIN'] }
      },
      {
        path: 'base/majors',
        name: 'Majors',
        component: () => import('@/views/base/MajorView.vue'),
        meta: { title: '专业管理', roles: ['ADMIN'] }
      },
      {
        path: 'base/classes',
        name: 'Classes',
        component: () => import('@/views/base/ClassView.vue'),
        meta: { title: '班级管理', roles: ['ADMIN'] }
      },
      {
        path: 'base/students',
        name: 'Students',
        component: () => import('@/views/base/StudentView.vue'),
        meta: { title: '学生管理', roles: ['ADMIN'] }
      },
      {
        path: 'base/teachers',
        name: 'Teachers',
        component: () => import('@/views/base/TeacherView.vue'),
        meta: { title: '教师管理', roles: ['ADMIN'] }
      },
      {
        path: 'base/semesters',
        name: 'Semesters',
        component: () => import('@/views/base/SemesterView.vue'),
        meta: { title: '学期管理', roles: ['ADMIN'] }
      },
      {
        path: 'course/courses',
        name: 'Courses',
        component: () => import('@/views/course/CourseView.vue'),
        meta: { title: '课程管理', roles: ['ADMIN'] }
      },
      {
        path: 'course/teaching-classes',
        name: 'TeachingClasses',
        component: () => import('@/views/course/TeachingClassView.vue'),
        meta: { title: '教学班管理', roles: ['ADMIN'] }
      },
      {
        path: 'teaching/my-classes',
        name: 'MyTeachingClasses',
        component: () => import('@/views/teach/MyTeachingClassesView.vue'),
        meta: { title: '我的教学班', roles: ['TEACHER'] }
      },
      {
        path: 'teaching/schedule',
        name: 'MySchedule',
        component: () => import('@/views/teach/ScheduleView.vue'),
        meta: { title: '我的课表', roles: ['TEACHER', 'STUDENT'] }
      },
      {
        path: 'teaching/schedule-change/apply',
        name: 'ScheduleChangeApply',
        component: () => import('@/views/teach/ScheduleChangeApplyView.vue'),
        meta: { title: '调课申请', roles: ['TEACHER'] }
      },
      {
        path: 'teaching/schedule-change/review',
        name: 'ScheduleChangeReview',
        component: () => import('@/views/teach/ScheduleChangeReviewView.vue'),
        meta: { title: '调课审核', roles: ['ADMIN'] }
      },
      {
        path: 'exams/my',
        name: 'MyExams',
        component: () => import('@/views/teach/MyExamView.vue'),
        meta: { title: '考试安排', roles: ['TEACHER', 'STUDENT'] }
      },
      {
        path: 'exams/manage',
        name: 'ExamManage',
        component: () => import('@/views/teach/ExamManageView.vue'),
        meta: { title: '考试安排管理', roles: ['ADMIN'] }
      },
      {
        path: 'notices',
        name: 'Notices',
        component: () => import('@/views/notice/NoticeView.vue'),
        meta: { title: '通知公告' }
      },
      {
        path: 'enrollment/center',
        name: 'EnrollCenter',
        component: () => import('@/views/enrollment/EnrollCenterView.vue'),
        meta: { title: '选课中心', roles: ['STUDENT'] }
      },
      {
        path: 'enrollment/my',
        name: 'MyEnrollment',
        component: () => import('@/views/enrollment/MyEnrollmentView.vue'),
        meta: { title: '我的选课', roles: ['STUDENT'] }
      },
      {
        path: 'grade/entry/:tcId',
        name: 'GradeEntry',
        component: () => import('@/views/grade/GradeEntryView.vue'),
        meta: { title: '成绩录入', roles: ['TEACHER'] }
      },
      {
        path: 'grade/review',
        name: 'GradeReview',
        component: () => import('@/views/grade/GradeReviewView.vue'),
        meta: { title: '成绩审核', roles: ['ADMIN'] }
      },
      {
        path: 'grade/query',
        name: 'GradeQuery',
        component: () => import('@/views/grade/GradeQueryView.vue'),
        meta: { title: '成绩查询', roles: ['STUDENT'] }
      },
      {
        path: 'grade/transcript',
        name: 'Transcript',
        component: () => import('@/views/grade/TranscriptView.vue'),
        meta: { title: '我的成绩单', roles: ['STUDENT'] }
      },
      {
        path: 'stats/teaching-class/:tcId',
        name: 'TeachingClassStats',
        component: () => import('@/views/stats/TeachingClassStatsView.vue'),
        meta: { title: '教学班统计', roles: ['TEACHER', 'ADMIN'] }
      },
      {
        path: 'stats/overview',
        name: 'StatsOverview',
        component: () => import('@/views/stats/StatsOverviewView.vue'),
        meta: { title: '统计概览', roles: ['ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/ProfileView.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/ForbiddenView.vue'),
    meta: { public: true, title: '无权限' }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/NotFoundView.vue'),
    meta: { public: true, title: '页面不存在' }
  },
  { path: '/:pathMatch(.*)*', redirect: '/404' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.public) return true
  if (!store.token) return { path: '/login', query: { redirect: to.fullPath } }
  if (to.meta.roles && !to.meta.roles.includes(store.role)) return '/403'
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 大学成绩管理系统` : '大学成绩管理系统'
})

export default router
