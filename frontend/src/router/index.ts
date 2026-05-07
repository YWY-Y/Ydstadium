import { createRouter, createWebHistory } from 'vue-router'
import { useAppStore } from '@/stores'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { title: '登录', noAuth: true }
    },
    {
      path: '/',
      component: () => import('@/layouts/AdminLayout.vue'),
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '仪表盘' } },
        { path: 'members', name: 'Members', component: () => import('@/views/Members.vue'), meta: { title: '会员管理', admin: true } },
        { path: 'coaches', name: 'Coaches', component: () => import('@/views/Coaches.vue'), meta: { title: '教练管理', admin: true } },
        { path: 'courses', name: 'Courses', component: () => import('@/views/Courses.vue'), meta: { title: '课程管理' } },
        { path: 'bookings', name: 'Bookings', component: () => import('@/views/Bookings.vue'), meta: { title: '预约管理' } },
        { path: 'venues', name: 'Venues', component: () => import('@/views/Venues.vue'), meta: { title: '场馆管理', admin: true } },
        { path: 'competitions', name: 'Competitions', component: () => import('@/views/Competitions.vue'), meta: { title: '比赛管理' } },
        { path: 'equipment', name: 'Equipment', component: () => import('@/views/Equipment.vue'), meta: { title: '器材管理', admin: true } },
        { path: 'payments', name: 'Payments', component: () => import('@/views/Payments.vue'), meta: { title: '缴费管理' } },
        { path: 'attendance', name: 'Attendance', component: () => import('@/views/Attendance.vue'), meta: { title: '考勤管理' } },
        { path: 'notices', name: 'Notices', component: () => import('@/views/Notices.vue'), meta: { title: '公告管理' } },
        { path: 'scores', name: 'Scores', component: () => import('@/views/Scores.vue'), meta: { title: '成绩管理' } },
        { path: 'coach-summary', name: 'CoachSummary', component: () => import('@/views/CoachSummary.vue'), meta: { title: '教练课程汇总', admin: true } }
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
  ]
})

router.beforeEach((to, _from, next) => {
  if (to.meta.noAuth) {
    next()
    return
  }
  const store = useAppStore()
  if (!store.isLoggedIn) {
    next('/login')
    return
  }
  if (to.meta.admin && !store.isAdmin) {
    next('/dashboard')
    return
  }
  next()
})

export default router
