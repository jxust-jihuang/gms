import request from './request'

export const getSheet = (tcId) => request.get(`/grades/sheet/${tcId}`)
export const saveSheet = (tcId, items) => request.put(`/grades/sheet/${tcId}`, { items })
export const submitSheet = (tcId) => request.post(`/grades/sheet/${tcId}/submit`)
export const importGrades = (tcId, file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post(`/grades/sheet/${tcId}/import`, form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const exportSheet = (tcId) => request.get(`/grades/sheet/${tcId}/export`, { responseType: 'blob' })

export const getPendingReviews = (params) => request.get('/grades/review/pending', { params })
export const reviewGrades = (tcId, data) => request.post(`/grades/review/${tcId}`, data)

export const getMyGrades = (params) => request.get('/grades/my', { params })
export const getMyTranscript = (params) => request.get('/grades/my/transcript', { params })
export const getMyGpa = () => request.get('/grades/my/gpa')
