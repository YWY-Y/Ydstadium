<template>
  <div class="member-center">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>会员中心</h1>
        <p>您好，{{ store.userInfo?.name || '会员' }}，欢迎回来</p>
      </div>
    </section>

    <div class="member-container">
      <div class="member-sidebar">
        <div class="member-profile">
          <div class="profile-avatar" @click="triggerUpload" title="点击更换头像">
            <img v-if="store.userInfo?.avatar" :src="avatarUrl" class="avatar-img" />
            <el-icon v-else :size="36"><User /></el-icon>
            <div class="avatar-overlay">
              <el-icon :size="16"><Edit /></el-icon>
            </div>
          </div>
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display: none"
            @change="handleFileChange"
          />
          <div class="profile-info">
            <h3>{{ store.userInfo?.name || '会员' }}</h3>
            <p>{{ store.userInfo?.phone || '' }}</p>
          </div>
        </div>
        <nav class="member-nav">
          <router-link
            v-for="tab in tabs"
            :key="tab.path"
            :to="tab.path"
            class="nav-tab"
            :class="{ active: $route.path === tab.path }"
          >
            <el-icon><component :is="tab.icon" /></el-icon>
            <span>{{ tab.label }}</span>
          </router-link>
        </nav>
      </div>

      <div class="member-content">
        <div v-if="$route.path === '/member/courses'" class="courses-panel">
          <div class="courses-list" v-loading="loading">
            <div class="course-item" v-for="item in myCourses" :key="item.id">
              <div class="course-header">
                <span class="course-name">{{ item.courseName || '未命名课程' }}</span>
                <span class="course-status" :class="getStatusClass(item.status)">{{ getStatusLabel(item.status) }}</span>
              </div>
              <div class="course-body">
                <div class="course-detail">
                  <p><el-icon><Guide /></el-icon> 教练：{{ item.coachName || '—' }}</p>
                  <p><el-icon><Location /></el-icon> 场地：{{ item.venueName || '—' }}</p>
                  <p><el-icon><Calendar /></el-icon> 日期：{{ item.bookingDate }}</p>
                  <p><el-icon><Clock /></el-icon> 时间：{{ item.timeSlot }}</p>
                </div>
                <div class="course-hours" v-if="item.totalHours">
                  <div class="hours-bar"><div class="hours-fill" :style="{ width: getProgress(item) + '%' }" :class="{ full: item.usedHours >= item.totalHours }"></div></div>
                  <span class="hours-text">{{ item.usedHours || 0 }} / {{ item.totalHours }} 课时</span>
                </div>
              </div>
            </div>
            <el-empty v-if="!loading && myCourses.length === 0" description="暂无预约课程" />
          </div>
        </div>

        <div v-if="$route.path === '/member/attendance'" class="attendance-panel">
          <el-table :data="attendances" v-loading="attLoading" stripe class="attend-table">
            <el-table-column prop="memberName" label="学员" />
            <el-table-column prop="courseName" label="课程" />
            <el-table-column label="签到时间">
              <template #default="{ row }">{{ formatDateTime(row.checkInTime) }}</template>
            </el-table-column>
            <el-table-column label="签退时间">
              <template #default="{ row }">{{ row.checkOutTime ? formatDateTime(row.checkOutTime) : '—' }}</template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="row.checkOutTime ? 'success' : 'warning'">{{ row.checkOutTime ? '已完成' : '未签退' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!attLoading && attendances.length === 0" description="暂无考勤记录" />
        </div>

        <div v-if="$route.path === '/member/payments'" class="payments-panel">
          <el-table :data="payments" v-loading="payLoading" stripe class="pay-table">
            <el-table-column prop="memberName" label="学员" />
            <el-table-column label="金额">
              <template #default="{ row }">
                <span style="color:#f39c12;font-weight:600">¥{{ row.amount || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" show-overflow-tooltip />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'">
                  {{ row.status === 1 ? '已完成' : row.status === 2 ? '已退款' : '待处理' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="160">
              <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!payLoading && payments.length === 0" description="暂无缴费记录" />
        </div>

        <div v-if="$route.path === '/member/mc-courses'" class="courses-panel">
          <div class="courses-list" v-loading="mcLoading">
            <div class="course-item" v-for="item in mcCourses" :key="item.memberCourseId">
              <div class="course-header">
                <span class="course-name">{{ item.courseName || '未命名课程' }}</span>
                <span class="course-status" :class="item.remainingHours > 0 ? 'status-booked' : 'status-cancelled'">
                  {{ item.remainingHours > 0 ? '进行中' : '已用完' }}
                </span>
              </div>
              <div class="course-body">
                <div class="course-detail">
                  <p><el-icon><Guide /></el-icon> 教练：{{ item.coachName || '—' }}</p>
                  <p><el-icon><Calendar /></el-icon> 报课时间：{{ formatDateTime(item.enrollTime) }}</p>
                  <p v-if="item.expireTime"><el-icon><Clock /></el-icon> 有效期至：{{ formatDateTime(item.expireTime) }}</p>
                </div>
                <div class="course-hours" v-if="item.totalHours">
                  <div class="hours-bar">
                    <div class="hours-fill" :style="{ width: getMcProgress(item) + '%' }" :class="{ full: item.remainingHours <= 0 }"></div>
                  </div>
                  <span class="hours-text">剩余 {{ item.remainingHours }} / {{ item.totalHours }} 课时</span>
                </div>
              </div>
            </div>
            <el-empty v-if="!mcLoading && mcCourses.length === 0" description="暂无已报课程" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute } from 'vue-router'
import { bookingApi, attendanceApi, paymentApi, memberApi, memberCourseApi } from '@/api'
import { useAppStore } from '@/stores'
import { User, Guide, Location, Calendar, Clock, Wallet, Edit } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const store = useAppStore()
const route = useRoute()

const loading = ref(false)
const attLoading = ref(false)
const payLoading = ref(false)
const myCourses = ref<any[]>([])
const attendances = ref<any[]>([])
const payments = ref<any[]>([])
const mcLoading = ref(false)
const mcCourses = ref<any[]>([])
const fileInput = ref<HTMLInputElement | null>(null)

const avatarUrl = computed(() => {
  const avatar = store.userInfo?.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return 'http://localhost:8081' + avatar
})

const tabs = [
  { path: '/member/courses', label: '我的课程', icon: 'Calendar' },
  { path: '/member/mc-courses', label: '我的课时', icon: 'Reading' },
  { path: '/member/attendance', label: '考勤记录', icon: 'Clock' },
  { path: '/member/payments', label: '缴费记录', icon: 'Wallet' }
]

const getStatusLabel = (status: number) => {
  const map: Record<number, string> = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

const getStatusClass = (status: number) => {
  const map: Record<number, string> = { 0: 'status-pending', 1: 'status-booked', 2: 'status-done', 3: 'status-cancelled' }
  return map[status] || ''
}

const getProgress = (item: any) => {
  if (!item.totalHours || item.totalHours === 0) return 0
  return Math.min(Math.round((item.usedHours || 0) / item.totalHours * 100), 100)
}

const getMcProgress = (item: any) => {
  if (!item.totalHours || item.totalHours === 0) return 0
  return Math.min(Math.round((item.usedHours || 0) / item.totalHours * 100), 100)
}

const formatDateTime = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

const fetchCourses = async () => {
  if (!store.userInfo?.id) return
  loading.value = true
  try {
    const res: any = await bookingApi.getByMember(store.userInfo.id)
    myCourses.value = res?.data || res || []
  } catch (err) {
    ElMessage.warning('获取课程列表失败')
  } finally { loading.value = false }
}

const fetchAttendance = async () => {
  attLoading.value = true
  try {
    const res: any = await attendanceApi.getPage({ page: 1, pageSize: 100 })
    const allRecords = res?.data?.records || res?.records || res?.data || []
    attendances.value = allRecords.filter((r: any) => r.memberId === store.userInfo?.id)
  } catch (err) {
    attendances.value = []
  } finally { attLoading.value = false }
}

const fetchPayments = async () => {
  payLoading.value = true
  try {
    const res: any = await paymentApi.getPage({ page: 1, pageSize: 100 })
    const allPayRecords = res?.data?.records || res?.records || res?.data || []
    payments.value = allPayRecords.filter((r: any) => r.memberId === store.userInfo?.id)
  } catch (err) {
    payments.value = []
  } finally { payLoading.value = false }
}

const fetchMcCourses = async () => {
  if (!store.userInfo?.id) return
  mcLoading.value = true
  try {
    const res: any = await memberCourseApi.getMemberCourses(store.userInfo.id)
    mcCourses.value = res?.data || res || []
  } catch (err) {
    mcCourses.value = []
  } finally { mcLoading.value = false }
}

watch(() => route.path, (val) => {
  if (val === '/member/courses') fetchCourses()
  else if (val === '/member/mc-courses') fetchMcCourses()
  else if (val === '/member/attendance') fetchAttendance()
  else if (val === '/member/payments') fetchPayments()
}, { immediate: true })

let updatingAvatar = false
const triggerUpload = () => {
  if (updatingAvatar) return
  fileInput.value?.click()
}

const handleFileChange = async (e: Event) => {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  if (!store.userInfo?.id) {
    ElMessage.warning('请先登录')
    return
  }

  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.warning('仅支持 JPG、PNG、GIF、WebP 格式图片')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 5MB')
    return
  }

  updatingAvatar = true
  const formData = new FormData()
  formData.append('file', file)
  formData.append('memberId', String(store.userInfo.id))

  try {
    const res: any = await memberApi.uploadAvatar(formData)
    const avatar = res?.data?.avatar || res?.avatar
    if (avatar) {
      store.setUserInfo({ ...store.userInfo, avatar })
      ElMessage.success('头像更新成功')
    }
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.message || '头像上传失败'
    ElMessage.error(msg)
  } finally {
    updatingAvatar = false
    if (fileInput.value) fileInput.value.value = ''
  }
}

onMounted(() => {
  fetchCourses()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.member-center { min-height: 100vh; background: #f5f7fa; }

.page-hero { position: relative; padding: 60px 24px; overflow: hidden; }
.page-hero-bg { position: absolute; inset: 0; background: linear-gradient(135deg, #3a8fd4 0%, #1a5276 100%); }
.page-hero-content { position: relative; z-index: 1; max-width: 1200px; margin: 0 auto; text-align: center; color: #fff;
  h1 { font-size: 36px; font-weight: 700; margin-bottom: 12px; }
  p { font-size: 16px; opacity: 0.9; }
}

.member-container { max-width: 1200px; margin: -20px auto 0; padding: 0 24px 60px; display: flex; gap: 30px; position: relative; z-index: 1; }
.member-sidebar { width: 240px; flex-shrink: 0; background: $bg-secondary; border-radius: $radius-lg; box-shadow: $shadow; overflow: hidden; height: fit-content; }

.member-profile { display: flex; align-items: center; gap: 12px; padding: 24px; background: linear-gradient(135deg, $accent, $accent-hover); color: #fff;
  .profile-avatar { width: 48px; height: 48px; border-radius: 50%; background: rgba(255,255,255,0.2); display: flex; align-items: center; justify-content: center; cursor: pointer; position: relative; overflow: hidden;
    .avatar-img { width: 100%; height: 100%; object-fit: cover; }
    .avatar-overlay { position: absolute; inset: 0; background: rgba(0,0,0,0.3); display: flex; align-items: center; justify-content: center; opacity: 0; transition: opacity 0.3s; }
    &:hover .avatar-overlay { opacity: 1; }
  }
  .profile-info h3 { font-size: 16px; font-weight: 600; margin-bottom: 4px; }
  .profile-info p { font-size: 13px; opacity: 0.85; }
}

.member-nav { padding: 8px 0; }
.nav-tab { display: flex; align-items: center; gap: 10px; padding: 14px 24px; color: $text-secondary; text-decoration: none; font-size: 15px; font-weight: 500; transition: $transition;
  &:hover { background: $bg-hover; color: $accent; }
  &.active { background: $accent-light; color: $accent; font-weight: 600; border-right: 3px solid $accent; }
}

.member-content { flex: 1; min-width: 0; }
.courses-panel h3, .attendance-panel h3, .payments-panel h3 { font-size: 20px; font-weight: 600; color: $text-primary; margin-bottom: 20px; }
.courses-list { display: flex; flex-direction: column; gap: 16px; }

.course-item { background: $bg-secondary; border-radius: $radius; padding: 20px; box-shadow: $shadow-light; }
.course-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.course-name { font-size: 16px; font-weight: 600; color: $text-primary; }
.course-status { font-size: 12px; padding: 3px 10px; border-radius: 10px;
  &.status-pending { background: #fff3e0; color: $warning; }
  &.status-booked { background: $accent-light; color: $accent; }
  &.status-done { background: #e8f5e9; color: $success; }
  &.status-cancelled { background: #fce4ec; color: $danger; }
}
.course-detail { display: flex; flex-wrap: wrap; gap: 16px; margin-bottom: 12px;
  p { display: flex; align-items: center; gap: 4px; font-size: 13px; color: $text-secondary; }
}
.course-hours { display: flex; align-items: center; gap: 12px; }
.hours-bar { flex: 1; height: 6px; border-radius: 3px; background: $bg-hover; overflow: hidden; }
.hours-fill { height: 100%; border-radius: 3px; background: linear-gradient(90deg, $accent, $accent-hover); transition: width 0.5s;
  &.full { background: linear-gradient(90deg, $success, #1e8449); }
}
.hours-text { font-size: 13px; color: $text-muted; white-space: nowrap; }

.attend-table, .pay-table { background: $bg-secondary; border-radius: $radius; }

@media (max-width: 768px) {
  .member-container { flex-direction: column; }
  .member-sidebar { width: 100%; }
}
</style>
