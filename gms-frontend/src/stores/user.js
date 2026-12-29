import { defineStore } from 'pinia'
import { logout as logoutApi } from '@/api/auth'

const STORAGE_KEY = 'gms_user'

function readStorage() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => {
    const saved = readStorage() || {}
    return {
      token: saved.token || '',
      userId: saved.userId || null,
      username: saved.username || '',
      realName: saved.realName || '',
      role: saved.role || ''
    }
  },
  getters: {
    roleLabel: (state) => ({ ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }[state.role] || state.role),
    isAdmin: (state) => state.role === 'ADMIN',
    isTeacher: (state) => state.role === 'TEACHER',
    isStudent: (state) => state.role === 'STUDENT'
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.userId = data.userId
      this.username = data.username
      this.realName = data.realName
      this.role = data.role
      localStorage.setItem(STORAGE_KEY, JSON.stringify({
        token: data.token,
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role
      }))
    },
    clear() {
      this.token = ''
      this.userId = null
      this.username = ''
      this.realName = ''
      this.role = ''
      localStorage.removeItem(STORAGE_KEY)
    },
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        /* 令牌已失效时忽略退出接口错误 */
      }
      this.clear()
    }
  }
})
