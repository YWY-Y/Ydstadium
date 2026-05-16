import { createRouter, createWebHistory } from 'vue-router'
import { useAppStore } from '@/stores'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/FrontLayout.vue'),
      children: [
        { path: '', name: 'Home', component: () => import('@/views/front/Home.vue'), meta: { title: '首页', noAuth: true } },
        { path: 'courses', name: 'CoursesCenter', component: () => import('@/views/front/CoursesCenter.vue'), meta: { title: '课程中心', noAuth: true } },
        { path: 'course/:id', name: 'CourseDetail', component: () => import('@/views/front/CourseDetail.vue'), meta: { title: '课程详情', noAuth: true } },
        { path: 'coaches', name: 'CoachList', component: () => import('@/views/front/CoachList.vue'), meta: { title: '教练团队', noAuth: true } },
        { path: 'coach/:id', name: 'CoachDetail', component: () => import('@/views/front/CoachDetail.vue'), meta: { title: '教练详情', noAuth: true } },
        { path: 'venues', name: 'VenueDisplay', component: () => import('@/views/front/VenueDisplay.vue'), meta: { title: '场地展示', noAuth: true } },
        { path: 'events', name: 'Events', component: () => import('@/views/front/Events.vue'), meta: { title: '赛事活动', noAuth: true } },
        { path: 'event/:id', name: 'EventDetail', component: () => import('@/views/front/EventDetail.vue'), meta: { title: '赛事详情', noAuth: true } },
        { path: 'trial', name: 'TrialPublic', component: () => import('@/views/front/TrialBookingForm.vue'), meta: { title: '免费体验', noAuth: true } },
        { path: 'notices', name: 'NoticesPublic', component: () => import('@/views/front/NoticesPublic.vue'), meta: { title: '公告动态', noAuth: true } },
        { path: 'ranking', name: 'ScoreRanking', component: () => import('@/views/front/ScoreRanking.vue'), meta: { title: '成绩排行榜', noAuth: true } },
        { path: 'products', name: 'ProductsFront', component: () => import('@/views/front/Products.vue'), meta: { title: '套餐产品', noAuth: true } },
        { path: 'about', name: 'About', component: () => import('@/views/front/About.vue'), meta: { title: '关于我们', noAuth: true } },
        { path: 'member/courses', name: 'MemberCourses', component: () => import('@/views/front/MemberCenter.vue'), meta: { title: '我的课程' } },
        { path: 'member/attendance', name: 'MemberAttendance', component: () => import('@/views/front/MemberCenter.vue'), meta: { title: '考勤记录' } },
        { path: 'member/payments', name: 'MemberPayments', component: () => import('@/views/front/MemberCenter.vue'), meta: { title: '缴费记录' } },
        { path: 'member/mc-courses', name: 'MemberMcCourses', component: () => import('@/views/front/MemberCenter.vue'), meta: { title: '我的课时' } }
      ]
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/front/Register.vue'),
      meta: { title: '会员注册', noAuth: true }
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { title: '登录', noAuth: true }
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      redirect: '/admin/dashboard',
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
        { path: 'coach-summary', name: 'CoachSummary', component: () => import('@/views/CoachSummary.vue'), meta: { title: '教练课程汇总', admin: true } },
        { path: 'trial', name: 'TrialAdmin', component: () => import('@/views/TrialBooking.vue'), meta: { title: '体验课管理' } },
        { path: 'products', name: 'Products', component: () => import('@/views/Products.vue'), meta: { title: '套餐产品', admin: true } }
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/' }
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
  if (to.meta.admin && !store.isAdmin && !store.isCoach) {
    next('/')
    return
  }
  next()
})

export default router
