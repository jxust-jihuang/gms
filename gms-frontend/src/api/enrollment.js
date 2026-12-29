import request from './request'

export const getAvailableClasses = (params) => request.get('/enrollments/available', { params })
export const getMyEnrollments = (params) => request.get('/enrollments/my', { params })
export const enrollClass = (tcId) => request.post('/enrollments', { tcId })
export const dropEnrollment = (enrollId) => request.delete(`/enrollments/${enrollId}`)
