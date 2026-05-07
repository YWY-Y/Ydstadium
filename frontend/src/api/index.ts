import request from './request'

export const memberApi = {
  getPage: (params: any) => request.get('/api/member/page', { params }),
  getById: (id: number) => request.get(`/api/member/${id}`),
  add: (data: any) => request.post('/api/member', data),
  update: (data: any) => request.put('/api/member', data),
  delete: (id: number) => request.delete(`/api/member/${id}`),
  login: (data: any) => request.post('/api/member/login', data)
}

export const coachApi = {
  getPage: (params: any) => request.get('/api/coach/page', { params }),
  getById: (id: number) => request.get(`/api/coach/${id}`),
  add: (data: any) => request.post('/api/coach', data),
  update: (data: any) => request.put('/api/coach', data),
  delete: (id: number) => request.delete(`/api/coach/${id}`)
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
  delete: (id: number) => request.delete(`/api/booking/${id}`)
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
  create: (params: any) => request.post('/api/payment/create', null, { params }),
  complete: (id: number) => request.put(`/api/payment/complete/${id}`),
  cancel: (id: number) => request.put(`/api/payment/cancel/${id}`),
  refund: (id: number, reason: string) => request.put(`/api/payment/refund/${id}`, null, { params: { reason } }),
  getMemberTotal: (memberId: number) => request.get(`/api/payment/member/total/${memberId}`),
  getStatistics: (params: any) => request.get('/api/payment/statistics', { params }),
  add: (data: any) => request.post('/api/payment', data),
  update: (data: any) => request.put('/api/payment', data),
  delete: (id: number) => request.delete(`/api/payment/${id}`)
}

export const attendanceApi = {
  getPage: (params: any) => request.get('/api/attendance/page', { params }),
  getById: (id: number) => request.get(`/api/attendance/${id}`),
  sign: (data: any) => request.post('/api/attendance/sign', data),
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
  delete: (id: number) => request.delete(`/api/score/${id}`)
}

export const coachSummaryApi = {
  getCoaches: () => request.get('/api/coach-summary/coaches'),
  getSummary: (coachId: number) => request.get(`/api/coach-summary/summary/${coachId}`)
}
