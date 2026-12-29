import request from './request'

export const getTeachingClassStats = (tcId) => request.get(`/stats/teaching-class/${tcId}`)
export const getOverview = () => request.get('/stats/overview')
export const getSemesterStats = (semesterId) => request.get(`/stats/semester/${semesterId}`)
export const getClassRanking = (classId, params) => request.get(`/stats/class/${classId}/ranking`, { params })
