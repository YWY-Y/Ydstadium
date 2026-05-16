<template>
  <div class="trial-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>免费体验课预约</h1>
        <p>零门槛体验专业跳绳训练，感受运动的乐趣</p>
      </div>
    </section>

    <div class="trial-container">
      <div class="trial-form-card">
        <div class="form-header">
          <h3>填写预约信息</h3>
          <p>我们将尽快为您安排体验课程</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          class="trial-form"
        >
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入您的姓名" />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入您的手机号" />
          </el-form-item>

          <el-form-item label="体验课程" prop="courseId">
            <el-select v-model="form.courseId" placeholder="请选择体验课程" style="width: 100%">
              <el-option
                v-for="item in courses"
                :key="item.id"
                :label="item.name + ' (' + getTypeLabel(item.courseType) + ')'"
                :value="item.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="预约日期" prop="date">
            <el-date-picker
              v-model="form.date"
              type="date"
              placeholder="请选择日期"
              style="width: 100%"
              :disabled-date="disabledDate"
            />
          </el-form-item>

          <el-form-item label="时间段" prop="timeSlot">
            <el-select v-model="form.timeSlot" placeholder="请选择时间段" style="width: 100%">
              <el-option
                v-for="slot in timeSlots"
                :key="slot"
                :label="slot"
                :value="slot"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="选择场地" prop="venueId">
            <el-select
              v-model="form.venueId"
              placeholder="请选择场地"
              style="width: 100%"
              @change="checkVenueStatus"
            >
              <el-option
                v-for="v in venues"
                :key="v.id"
                :label="v.name + ' (' + v.capacity + '人容量)'"
                :value="v.id"
                :disabled="v.status === 0"
              >
                <span>{{ v.name }}</span>
                <span class="venue-status" :class="v.status === 1 ? 'available' : 'unavailable'">
                  {{ v.status === 1 ? '可用' : '维护中' }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button
              type="warning"
              size="large"
              class="submit-btn"
              :loading="submitting"
              @click="handleSubmit"
            >
              立即预约
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="trial-info">
        <div class="info-card">
          <h3>体验课流程</h3>
          <div class="step" v-for="(step, i) in steps" :key="i">
            <div class="step-num">{{ i + 1 }}</div>
            <div class="step-content">
              <h4>{{ step.title }}</h4>
              <p>{{ step.desc }}</p>
            </div>
          </div>
        </div>

        <div class="info-card note-card">
          <h3>预约须知</h3>
          <div class="note-item" v-for="item in notes" :key="item">
            <el-icon><Check /></el-icon>
            <span>{{ item }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { courseApi, venueApi, trialApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

const formRef = ref<FormInstance>()
const submitting = ref(false)
const courses = ref<any[]>([])
const venues = ref<any[]>([])

const form = reactive({
  name: '',
  phone: '',
  courseId: null as number | null,
  date: '' as string | Date,
  timeSlot: '',
  venueId: null as number | null
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  timeSlot: [{ required: true, message: '请选择时间段', trigger: 'change' }],
  venueId: [{ required: true, message: '请选择场地', trigger: 'change' }]
}

const timeSlots = [
  '08:00-09:30', '09:30-11:00', '11:00-12:30',
  '14:00-15:30', '15:30-17:00', '17:00-18:30',
  '19:00-20:30'
]

const steps = [
  { title: '在线预约', desc: '填写基本信息，选择体验时段' },
  { title: '确认通知', desc: '收到短信确认，通知上课时间地点' },
  { title: '到馆体验', desc: '按时到馆，专业教练指导体验' },
  { title: '效果评估', desc: '体验后教练给出训练建议' }
]

const notes = [
  '请提前10分钟到达场馆',
  '建议穿着宽松运动服装',
  '免费提供跳绳器材',
  '每人限预约一次免费体验',
  '如需取消请提前2小时告知'
]

const getTypeLabel = (type: number) => {
  const map: Record<number, string> = { 1: '基础', 2: '进阶', 3: '竞技', 4: '私教' }
  return map[type] || '课程'
}

const disabledDate = (date: Date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return date.getTime() < today.getTime()
}

const checkVenueStatus = () => {
  if (!form.date || !form.timeSlot || !form.venueId) return
  trialApi.checkVenue({
    venueId: form.venueId,
    date: form.date,
    timeSlot: form.timeSlot
  }).then((res: any) => {
    if (res === -1 || res?.status === -1) {
      ElMessage.warning('该场地当前不可用')
    } else if (res === 0 || res?.available === false) {
      ElMessage.warning('该时间段场地已满')
    } else {
      ElMessage.success('场地可用')
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const dateStr = form.date
    const bookingDate = typeof dateStr === 'string'
      ? dateStr
      : dateStr instanceof Date
        ? dateStr.toISOString().slice(0, 10)
        : String(dateStr)

    const res: any = await trialApi.book({
      name: form.name,
      phone: form.phone,
      courseId: form.courseId,
      venueId: form.venueId,
      bookingDate,
      timeSlot: form.timeSlot
    })

    if (res && res.code === 200) {
      ElMessage.success('预约成功！请留意短信通知')
      form.name = ''
      form.phone = ''
      form.courseId = null
      form.date = ''
      form.timeSlot = ''
      form.venueId = null
    } else {
      const msg = typeof res === 'string' ? res : (res?.message || res?.msg || '预约失败，请稍后重试')
      ElMessage.warning(msg)
    }
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.response?.data?.msg || '预约失败，请稍后重试'
    ElMessage.error(msg)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  try {
    const [cRes, vRes]: any = await Promise.all([
      courseApi.getPage({ page: 1, pageSize: 100 }),
      venueApi.getPage({ page: 1, pageSize: 100 })
    ])
    courses.value = cRes?.data?.records || cRes?.records || cRes?.data || []
    venues.value = vRes?.data?.records || vRes?.records || vRes?.data || []
  } catch (err) {
    console.error('获取数据失败:', err)
  }
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.trial-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-hero {
  position: relative;
  padding: 60px 24px;
  overflow: hidden;
}

.page-hero-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #f39c12 0%, #d68910 100%);
}

.page-hero-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
  color: #ffffff;

  h1 {
    font-size: 36px;
    font-weight: 700;
    margin-bottom: 12px;
  }

  p {
    font-size: 16px;
    opacity: 0.9;
  }
}

.trial-container {
  max-width: 1000px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  position: relative;
  z-index: 1;
}

.trial-form-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 32px;
  box-shadow: $shadow;
}

.form-header {
  border-bottom: 1px solid $border-color;
  margin-bottom: 24px;
  padding-bottom: 16px;

  h3 {
    font-size: 20px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 6px;
  }

  p {
    font-size: 14px;
    color: $text-muted;
  }
}

.trial-form {
  :deep(.el-select) { width: 100%; }
  :deep(.el-date-editor) { width: 100%; }
}

.submit-btn {
  width: 100%;
  background: linear-gradient(135deg, $warning, #e67e22);
  border: none;
  font-size: 16px;
  font-weight: 600;

  &:hover {
    background: linear-gradient(135deg, #e67e22, $warning);
  }
}

.venue-status {
  float: right;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 8px;

  &.available { background: #e8f5e9; color: $success; }
  &.unavailable { background: #fce4ec; color: $danger; }
}

.info-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 32px;
  box-shadow: $shadow-light;
  margin-bottom: 24px;

  h3 {
    font-size: 20px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 20px;
  }
}

.step {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;

  &:last-child { margin-bottom: 0; }
}

.step-num {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: $accent;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  flex-shrink: 0;
}

.step-content {
  h4 {
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 4px;
  }

  p {
    font-size: 13px;
    color: $text-secondary;
  }
}

.note-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: $text-secondary;
  margin-bottom: 12px;

  .el-icon {
    color: $success;
  }

  &:last-child { margin-bottom: 0; }
}

@media (max-width: 768px) {
  .trial-container {
    grid-template-columns: 1fr;
  }
}
</style>
