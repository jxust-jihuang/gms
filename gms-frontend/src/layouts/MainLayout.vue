<template>
  <el-container class="layout">
    <!-- 桌面端固定侧边栏（宽度 >= 768px 时渲染） -->
    <el-aside v-if="!isMobile" :width="collapsed ? '64px' : '224px'" class="layout-aside">
      <div class="brand" :class="{ mini: collapsed }">
        <div class="brand-logo">成</div>
        <span v-if="!collapsed" class="brand-name">大学成绩管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        router
        class="layout-menu"
        background-color="#10214a"
        text-color="#c7d2ea"
        active-text-color="#ffffff"
      >
        <template v-for="item in menus" :key="item.path || item.title">
          <el-sub-menu v-if="item.children" :index="item.title">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 移动端抽屉菜单 -->
    <el-drawer
      v-model="drawerVisible"
      direction="ltr"
      size="240px"
      :with-header="false"
      class="layout-drawer"
    >
      <div class="drawer-inner">
        <div class="brand">
          <div class="brand-logo">成</div>
          <span class="brand-name">大学成绩管理系统</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          class="layout-menu"
          background-color="#10214a"
          text-color="#c7d2ea"
          active-text-color="#ffffff"
          @select="drawerVisible = false"
        >
          <template v-for="item in menus" :key="item.path || item.title">
            <el-sub-menu v-if="item.children" :index="item.title">
              <template #title>
                <el-icon><component :is="item.icon" /></el-icon>
                <span>{{ item.title }}</span>
              </template>
              <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
                <el-icon><component :is="child.icon" /></el-icon>
                <span>{{ child.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="item.path">
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </div>
    </el-drawer>

    <el-container class="layout-body">
      <el-header class="layout-header" height="56px">
        <div class="header-left">
          <el-button v-if="isMobile" text class="icon-btn" @click="drawerVisible = true">
            <el-icon :size="20"><Menu /></el-icon>
          </el-button>
          <el-button v-else text class="icon-btn" @click="collapsed = !collapsed">
            <el-icon :size="18"><component :is="collapsed ? Expand : Fold" /></el-icon>
          </el-button>
          <span class="page-crumb">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notice-bell" @click="router.push('/notices')">
            <el-icon :size="20"><Bell /></el-icon>
          </el-badge>
          <el-dropdown trigger="click" @command="onCommand">
            <span class="user-box">
              <el-avatar :size="30" class="user-avatar">{{ initial }}</el-avatar>
              <span v-if="!isMobile" class="user-name">{{ store.realName || store.username }}</span>
              <el-tag v-if="!isMobile" size="small" effect="plain" round>{{ store.roleLabel }}</el-tag>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { initialOf } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const collapsed = ref(false)
const drawerVisible = ref(false)
const unreadCount = ref(0)
let unreadTimer = null

async function refreshUnread() {
  if (!store.token) return
  try {
    const { getUnreadCount } = await import('@/api/teachRun')
    unreadCount.value = (await getUnreadCount()) || 0
  } catch (e) { /* 静默处理角标失败 */ }
}
window.addEventListener('notice-badge-refresh', refreshUnread)
const windowWidth = ref(window.innerWidth)

const isMobile = computed(() => windowWidth.value < 768)

function onResize() {
  windowWidth.value = window.innerWidth
  // 768px ~ 1199px 自动收起为图标模式，宽屏重新展开
  if (window.innerWidth < 768) {
    drawerVisible.value = false
  } else if (window.innerWidth < 1200) {
    collapsed.value = true
  } else {
    collapsed.value = false
  }
}

onMounted(() => {
  onResize()
  window.addEventListener('resize', onResize)
  refreshUnread()
  unreadTimer = setInterval(refreshUnread, 30000)
})
onBeforeUnmount(() => { window.removeEventListener('resize', onResize); window.removeEventListener('notice-badge-refresh', refreshUnread); if (unreadTimer) clearInterval(unreadTimer) })

watch(() => route.path, () => refreshUnread())

const initial = computed(() => initialOf(store.realName || store.username))
const currentTitle = computed(() => route.meta.title || '工作台')

const ADMIN_MENUS = [
  { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
  { path: '/system/users', title: '用户管理', icon: 'UserFilled' },
  {
    title: '基础数据',
    icon: 'School',
    children: [
      { path: '/base/colleges', title: '学院管理', icon: 'OfficeBuilding' },
      { path: '/base/majors', title: '专业管理', icon: 'Collection' },
      { path: '/base/classes', title: '班级管理', icon: 'Postcard' },
      { path: '/base/students', title: '学生管理', icon: 'Avatar' },
      { path: '/base/teachers', title: '教师管理', icon: 'Briefcase' },
      { path: '/base/semesters', title: '学期管理', icon: 'Calendar' }
    ]
  },
  { path: '/course/courses', title: '课程管理', icon: 'Reading' },
  { path: '/course/teaching-classes', title: '教学班管理', icon: 'Notebook' },
  {
    title: '教学运行',
    icon: 'Calendar',
    children: [
      { path: '/teaching/schedule-change/review', title: '调课审核', icon: 'DocumentChecked' },
      { path: '/exams/manage', title: '考试安排管理', icon: 'Clock' }
    ]
  },
  { path: '/grade/review', title: '成绩审核', icon: 'Finished' },
  { path: '/stats/overview', title: '统计概览', icon: 'DataAnalysis' },
  { path: '/notices', title: '通知公告', icon: 'Bell' },
  { path: '/profile', title: '个人中心', icon: 'Setting' }
]

const TEACHER_MENUS = [
  { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
  { path: '/teaching/my-classes', title: '我的教学班', icon: 'Notebook' },
  { path: '/teaching/schedule', title: '我的课表', icon: 'Calendar' },
  { path: '/teaching/schedule-change/apply', title: '调课申请', icon: 'EditPen' },
  { path: '/exams/my', title: '考试安排', icon: 'Clock' },
  { path: '/notices', title: '通知公告', icon: 'Bell' },
  { path: '/profile', title: '个人中心', icon: 'Setting' }
]

const STUDENT_MENUS = [
  { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
  { path: '/enrollment/center', title: '选课中心', icon: 'ShoppingCart' },
  { path: '/enrollment/my', title: '我的选课', icon: 'List' },
  { path: '/teaching/schedule', title: '我的课表', icon: 'Calendar' },
  { path: '/exams/my', title: '考试安排', icon: 'Clock' },
  { path: '/grade/query', title: '成绩查询', icon: 'Search' },
  { path: '/grade/transcript', title: '我的成绩单', icon: 'Document' },
  { path: '/notices', title: '通知公告', icon: 'Bell' },
  { path: '/profile', title: '个人中心', icon: 'Setting' }
]

const menus = computed(() => {
  if (store.role === 'ADMIN') return ADMIN_MENUS
  if (store.role === 'TEACHER') return TEACHER_MENUS
  return STUDENT_MENUS
})

// 详情类页面（成绩录入、教学班统计）没有独立菜单项，高亮它所属的模块
const activeMenu = computed(() => {
  const p = route.path
  if (p.startsWith('/grade/entry')) return '/teaching/my-classes'
  if (p === '/notices') return '/notices'
  if (p.startsWith('/stats/teaching-class')) return store.role === 'ADMIN' ? '/stats/overview' : '/dashboard'
  return p
})

async function onCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
        confirmButtonText: '退出',
        cancelButtonText: '取消',
        type: 'warning'
      })
    } catch (e) {
      return
    }
    await store.logout()
    router.replace('/login')
  }
}
</script>

<style scoped>
.notice-bell { cursor: pointer; margin-right: 18px; display: inline-flex; align-items: center; color: #334155; }
.notice-bell:hover { color: #2563eb; }
.layout {
  height: 100vh;
  width: 100%;
}

.layout-aside {
  background: #10214a;
  transition: width 0.2s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.brand {
  height: 56px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  white-space: nowrap;
}

.brand.mini {
  padding: 0;
  justify-content: center;
}

.brand-logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #4f8bff, #2f6bff);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.brand-name {
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.layout-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
}

.layout-menu :deep(.el-menu-item.is-active) {
  background: #2f6bff;
}

.layout-body {
  min-width: 0;
  flex-direction: column;
}

.layout-header {
  background: #fff;
  border-bottom: 1px solid #e8ebf0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.icon-btn {
  padding: 6px;
}

.page-crumb {
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-box {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #1f2329;
}

.user-avatar {
  background: #2f6bff;
  color: #fff;
  font-weight: 600;
}

.user-name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.layout-main {
  padding: 0;
  background: #f4f6fa;
  overflow-y: auto;
}

.drawer-inner {
  height: 100%;
  background: #10214a;
  display: flex;
  flex-direction: column;
}

.drawer-inner .brand {
  padding: 0 16px;
}

:deep(.layout-drawer .el-drawer__body) {
  padding: 0;
}
</style>