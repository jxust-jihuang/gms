import request from './request'

// ---------- 我的课表 ----------
export const getMySchedule = (params) => request.get('/schedules/my', { params })

// ---------- 调课申请与审核 ----------
export const applyScheduleChange = (data) => request.post('/schedule-changes', data)
export const getMyScheduleChanges = (params) => request.get('/schedule-changes/my', { params })
export const cancelScheduleChange = (id) => request.put(`/schedule-changes/${id}/cancel`)
export const getAdminScheduleChanges = (params) => request.get('/schedule-changes/admin/list', { params })
export const getPendingChangeCount = () => request.get('/schedule-changes/admin/pending-count')
export const reviewScheduleChange = (id, data) => request.put(`/schedule-changes/admin/${id}/review`, data)

// ---------- 考试安排 ----------
export const getMyExams = (params) => request.get('/exams/my', { params })
export const getAdminExams = (params) => request.get('/exams', { params })
export const createExam = (data) => request.post('/exams', data)
export const updateExam = (id, data) => request.put(`/exams/${id}`, data)
export const deleteExam = (id) => request.delete(`/exams/${id}`)

// ---------- 通知公告 ----------
export const getNotices = (params) => request.get('/notices', { params })
export const getUnreadCount = () => request.get('/notices/unread-count')
export const getNoticeDetail = (id) => request.get(`/notices/${id}`)
export const markAllNoticesRead = () => request.put('/notices/read-all')
export const publishNotice = (data) => request.post('/notices', data)
export const deleteNotice = (id) => request.delete(`/notices/${id}`)
