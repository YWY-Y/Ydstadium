import request from './request'

export const memberApi = {
  login: (data: any) => request.post('/api/member/login', data),
  getPage: (params: any) => request.get('/api/member/page', { params }),
  getById: (id: number) => request.get(`/api/member/${id}`),
  add: (data: any) => request.post('/api/member', data),
  update: (data: any) => request.put('/api/member', data),
  delete: (id: number) => request.delete(`/api/member/${id}`),
  getCourses: (memberId: number) => request.get(`/api/member/courses/${memberId}`),
  uploadAvatar: (formData: FormData) => request.post('/api/member/avatar', formData)
}

export const coachApi = {
  getPage: (params: any) => request.get('/api/coach/page', { params }),
  getById: (id: number) => request.get(`/api/coach/${id}`),
  add: (data: any) => request.post('/api/coach', data),
  update: (data: any) => request.put('/api/coach', data),
  delete: (id: number) => request.delete(`/api/coach/${id}`),
  setAccount: (id: number, password: string) => request.post(`/api/coach/${id}/set-account`, { password })
}

export const courseApi = {
  getPage: (params: any) => request.get('/api/course/page', { params }),
  getById: (id: number) => request.get(`/api/course/${id}`),
  add: (data: any) => request.post('/api/course', data),
  update: (data: any) => request.put('/api/course', data),
  delete: (id: number) => request.delete(`/api/course/${id}`)
}

export const bookingApi = {
  getPage: (params: any) => request.get('/api/booking/page', { params }),
  getById: (id: number) => request.get(`/api/booking/${id}`),
  book: (data: any) => request.post('/api/booking/book', data),
  cancel: (id: number) => request.put(`/api/booking/cancel/${id}`),
  getByMember: (memberId: number) => request.get(`/api/booking/member/${memberId}`),
  update: (data: any) => request.put('/api/booking', data),
  delete: (id: number) => request.delete(`/api/booking/${id}`),
  checkVenue: (params: any) => request.get('/api/booking/checkVenue', { params }),
  availableVenues: (params: any) => request.get('/api/booking/availableVenues', { params }),
  consumeHour: (id: number) => request.put(`/api/booking/consume/${id}`),
  updateHours: (id: number, data: any) => request.put(`/api/booking/hours/${id}`, data)
}

export const venueApi = {
  getPage: (params: any) => request.get('/api/venue/page', { params }),
  getById: (id: number) => request.get(`/api/venue/${id}`),
  add: (data: any) => request.post('/api/venue', data),
  update: (data: any) => request.put('/api/venue', data),
  delete: (id: number) => request.delete(`/api/venue/${id}`)
}

export const competitionApi = {
  getPage: (params: any) => request.get('/api/competition/page', { params }),
  getById: (id: number) => request.get(`/api/competition/${id}`),
  add: (data: any) => request.post('/api/competition', data),
  update: (data: any) => request.put('/api/competition', data),
  delete: (id: number) => request.delete(`/api/competition/${id}`)
}

export const equipmentApi = {
  getPage: (params: any) => request.get('/api/equipment/page', { params }),
  getById: (id: number) => request.get(`/api/equipment/${id}`),
  add: (data: any) => request.post('/api/equipment', data),
  update: (data: any) => request.put('/api/equipment', data),
  delete: (id: number) => request.delete(`/api/equipment/${id}`)
}

export const paymentApi = {
  getPage: (params: any) => request.get('/api/payment/page', { params }),
  getById: (id: number) => request.get(`/api/payment/${id}`),
  add: (data: any) => request.post('/api/payment', data),
  update: (data: any) => request.put('/api/payment', data),
  delete: (id: number) => request.delete(`/api/payment/${id}`)
}

export const attendanceApi = {
  getPage: (params: any) => request.get('/api/attendance/page', { params }),
  getById: (id: number) => request.get(`/api/attendance/${id}`),
  sign: (data: any) => request.post('/api/attendance/sign', data),
  checkOut: (id: number) => request.put(`/api/attendance/checkout/${id}`),
  update: (data: any) => request.put('/api/attendance', data),
  delete: (id: number) => request.delete(`/api/attendance/${id}`)
}

export const noticeApi = {
  getPage: (params: any) => request.get('/api/notice/page', { params }),
  getById: (id: number) => request.get(`/api/notice/${id}`),
  add: (data: any) => request.post('/api/notice', data),
  update: (data: any) => request.put('/api/notice', data),
  delete: (id: number) => request.delete(`/api/notice/${id}`)
}

export const scoreApi = {
  getPage: (params: any) => request.get('/api/score/page', { params }),
  getById: (id: number) => request.get(`/api/score/${id}`),
  add: (data: any) => request.post('/api/score', data),
  update: (data: any) => request.put('/api/score', data),
  delete: (id: number) => request.delete(`/api/score/${id}`),
  getTypes: () => request.get('/api/score/types')
}

export const coachSummaryApi = {
  getCoaches: () => request.get('/api/coach-summary/coaches'),
  getSummary: (coachId: number) => request.get(`/api/coach-summary/summary/${coachId}`)
}

export const trialApi = {
  getPage: (params: any) => request.get('/api/trial/page', { params }),
  book: (data: any) => request.post('/api/trial/book', data),
  cancel: (id: number) => request.put(`/api/trial/cancel/${id}`),
  checkVenue: (params: any) => request.get('/api/trial/checkVenue', { params }),
  availableVenues: (params: any) => request.get('/api/trial/availableVenues', { params }),
  update: (data: any) => request.put('/api/trial', data),
  delete: (id: number) => request.delete(`/api/trial/${id}`)
}

export const memberCourseApi = {
  getPage: (params: any) => request.get('/api/member-course/page', { params }),
  enroll: (data: any) => request.post('/api/member-course/enroll', data),
  consumeHour: (id: number) => request.put(`/api/member-course/consume/${id}`),
  updateHours: (id: number, data: any) => request.put(`/api/member-course/hours/${id}`, data),
  getMemberCourses: (memberId: number) => request.get(`/api/member-course/member/${memberId}`),
  delete: (id: number) => request.delete(`/api/member-course/${id}`)
}

export const scheduleApi = {
  getByCourse: (courseId: number) => request.get(`/api/course-schedule/course/${courseId}`),
  add: (data: any) => request.post('/api/course-schedule', data),
  update: (data: any) => request.put('/api/course-schedule', data),
  delete: (id: number) => request.delete(`/api/course-schedule/${id}`)
}

export const competitionRegApi = {
  register: (data: any) => request.post('/api/competition-reg', data),
  getByCompetition: (competitionId: number) => request.get(`/api/competition-reg/competition/${competitionId}`),
  delete: (id: number) => request.delete(`/api/competition-reg/${id}`)
}

export const productApi = {
  getPage: (params: any) => request.get('/api/product/page', { params }),
  getList: () => request.get('/api/product/list'),
  getById: (id: number) => request.get(`/api/product/${id}`),
  add: (data: any) => request.post('/api/product', data),
  update: (data: any) => request.put('/api/product', data),
  delete: (id: number) => request.delete(`/api/product/${id}`)
}
