import request from './request'

// ---------- 学院 ----------
export const getColleges = () => request.get('/colleges')
export const createCollege = (data) => request.post('/colleges', data)
export const updateCollege = (id, data) => request.put(`/colleges/${id}`, data)
export const deleteCollege = (id) => request.delete(`/colleges/${id}`)

// ---------- 专业 ----------
export const getMajors = (params) => request.get('/majors', { params })
export const createMajor = (data) => request.post('/majors', data)
export const updateMajor = (id, data) => request.put(`/majors/${id}`, data)
export const deleteMajor = (id) => request.delete(`/majors/${id}`)

// ---------- 班级 ----------
export const getClasses = (params) => request.get('/classes', { params })
export const createClass = (data) => request.post('/classes', data)
export const updateClass = (id, data) => request.put(`/classes/${id}`, data)
export const deleteClass = (id) => request.delete(`/classes/${id}`)

// ---------- 学期 ----------
export const getSemesters = () => request.get('/semesters')
export const createSemester = (data) => request.post('/semesters', data)
export const updateSemester = (id, data) => request.put(`/semesters/${id}`, data)
export const setCurrentSemester = (id) => request.put(`/semesters/${id}/current`)

// ---------- 学生 ----------
export const getStudents = (params) => request.get('/students', { params })
export const createStudent = (data) => request.post('/students', data)
export const updateStudent = (id, data) => request.put(`/students/${id}`, data)
export const deleteStudent = (id) => request.delete(`/students/${id}`)
export const importStudents = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/students/import', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}

// ---------- 教师 ----------
export const getTeachers = (params) => request.get('/teachers', { params })
export const createTeacher = (data) => request.post('/teachers', data)
export const updateTeacher = (id, data) => request.put(`/teachers/${id}`, data)
export const deleteTeacher = (id) => request.delete(`/teachers/${id}`)

// ---------- 课程 ----------
export const getCourses = (params) => request.get('/courses', { params })
export const createCourse = (data) => request.post('/courses', data)
export const updateCourse = (id, data) => request.put(`/courses/${id}`, data)
export const deleteCourse = (id) => request.delete(`/courses/${id}`)

// ---------- 教学班 ----------
export const getTeachingClasses = (params) => request.get('/teaching-classes', { params })
export const createTeachingClass = (data) => request.post('/teaching-classes', data)
export const updateTeachingClass = (id, data) => request.put(`/teaching-classes/${id}`, data)
export const deleteTeachingClass = (id) => request.delete(`/teaching-classes/${id}`)
export const getTeachingClassStudents = (id) => request.get(`/teaching-classes/${id}/students`)
