export const ROLE_LABELS = { ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }

export const ROLE_TAG_TYPES = { ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'primary' }

export const GRADE_STATUS_LABELS = {
  DRAFT: '草稿',
  SUBMITTED: '待审核',
  APPROVED: '已通过',
  REJECTED: '已驳回',
  NONE: '未录入'
}

export const GRADE_STATUS_TYPES = {
  DRAFT: 'info',
  SUBMITTED: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger',
  NONE: 'info'
}

export const COURSE_TYPES = ['必修', '选修', '通识']

export function roleLabel(role) {
  return ROLE_LABELS[role] || role || '-'
}

export function gradeStatusLabel(status) {
  return GRADE_STATUS_LABELS[status] || (status ? status : '未录入')
}

export function gradeStatusType(status) {
  return GRADE_STATUS_TYPES[status] || 'info'
}

/** 补零：2026-1-5 10:3 -> 2026-01-05 10:03 */
function pad(n) {
  return String(n).padStart(2, '0')
}

/** 将后端返回的日期/时间字符串格式化为 YYYY-MM-DD 或 YYYY-MM-DD HH:mm */
export function formatDate(value, withTime = false) {
  if (!value) return '-'
  let d
  if (Array.isArray(value)) {
    // LocalDate 被序列化为数组 [2026, 12, 21]
    d = new Date(value[0], (value[1] || 1) - 1, value[2] || 1, value[3] || 0, value[4] || 0, value[5] || 0)
  } else {
    d = new Date(String(value).replace(' ', 'T'))
  }
  if (Number.isNaN(d.getTime())) return String(value).replace('T', ' ').slice(0, withTime ? 16 : 10)
  const date = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
  return withTime ? `${date} ${pad(d.getHours())}:${pad(d.getMinutes())}` : date
}

/** 数字保留固定小数位（空值显示 -） */
export function fixed(value, digits = 1) {
  if (value === null || value === undefined || value === '') return '-'
  const n = Number(value)
  return Number.isNaN(n) ? String(value) : n.toFixed(digits)
}

/** 百分比显示：99.71 -> 99.71% */
export function percent(value, digits = 2) {
  if (value === null || value === undefined || value === '') return '-'
  return Number(value).toFixed(digits) + '%'
}

/** 把 0.3 显示为 30% */
export function ratioText(value) {
  if (value === null || value === undefined) return '-'
  return Math.round(Number(value) * 100) + '%'
}

/** 提取姓名或账号的首字用于头像 */
export function initialOf(name) {
  return (name || '?').trim().slice(0, 1).toUpperCase()
}
