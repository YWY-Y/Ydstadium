<template>
  <div class="course-detail-page" v-loading="loading">
    <template v-if="course">
      <section class="course-hero">
        <div class="course-hero-bg">
          <img :src="`/images/course/course-${(course.id % 6) + 1}.jpg`" class="hero-bg-img" @error="e => (e.target as HTMLElement).style.display='none'" />
        </div>
        <div class="course-hero-content">
          <span class="course-hero-type">{{ getTypeLabel(course.courseType) }}</span>
          <h1>{{ course.name }}</h1>
          <p>{{ course.description || '专业跳绳训练课程' }}</p>
        </div>
      </section>

      <div class="course-detail-container">
        <div class="detail-main">
          <div class="detail-card">
            <h3><el-icon><Notebook /></el-icon> 课程介绍</h3>
            <p>{{ course.description || '本课程由专业教练团队精心设计，采用科学的训练方法，帮助学员系统掌握跳绳技巧，提升身体素质。' }}</p>
            <div class="course-numbers">
              <div class="num-item">
                <span class="num-val">{{ course.maxStudents }}</span>
                <span class="num-lbl">上限人数</span>
              </div>
              <div class="num-item">
                <span class="num-val">{{ course.duration || 60 }}</span>
                <span class="num-lbl">分钟/节</span>
              </div>
              <div class="num-item" v-if="course.price">
                <span class="num-val">¥{{ course.price }}</span>
                <span class="num-lbl">课程价格</span>
              </div>
            </div>
          </div>

          <div class="detail-card" v-if="schedules.length > 0">
            <h3><el-icon><Clock /></el-icon> 上课时间表</h3>
            <div class="schedule-grid">
              <div class="schedule-item" v-for="s in schedules" :key="s.id">
                <span class="s-day">{{ s.dayName }}</span>
                <span class="s-time">{{ s.startTime?.substring(0,5) }} - {{ s.endTime?.substring(0,5) }}</span>
                <span class="s-venue" v-if="s.venueName">@{{ s.venueName }}</span>
              </div>
            </div>
          </div>

          <div class="detail-card" v-if="course.coachId">
            <h3><el-icon><Guide /></el-icon> 执教教练</h3>
            <div class="coach-row">
              <div class="coach-row-avatar">
                <img :src="getCoachImage(course.coachId)" :alt="course.coachName" @error="e => (e.target as HTMLElement).style.display='none'" />
              </div>
              <div class="coach-row-info">
                <h4>{{ course.coachName || '教练' }}</h4>
                <p>{{ course.coachSpecialty || '专业跳绳教练' }}</p>
              </div>
              <el-button size="small" @click="$router.push('/coach/' + course.coachId)">查看教练</el-button>
            </div>
          </div>
        </div>

        <div class="detail-sidebar">
          <div class="sidebar-card">
            <h4>课程信息</h4>
            <div class="info-row"><span class="info-label">课程类型</span><span class="info-value">{{ getTypeLabel(course.courseType) }}</span></div>
            <div class="info-row"><span class="info-label">教练</span><span class="info-value">{{ course.coachName || '—' }}</span></div>
            <div class="info-row"><span class="info-label">人数上限</span><span class="info-value">{{ course.maxStudents }}人</span></div>
            <div class="info-row"><span class="info-label">课时长</span><span class="info-value">{{ course.duration || 60 }}分钟</span></div>
            <div class="info-row" v-if="course.price"><span class="info-label">价格</span><span class="info-value" style="color:#f39c12;font-weight:600">¥{{ course.price }}</span></div>
          </div>

          <div class="sidebar-cta">
            <el-button type="warning" size="large" class="trial-btn" @click="$router.push('/trial')">
              免费体验 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </template>

    <div class="empty-state" v-if="!loading && !course">
      <el-empty description="课程信息不存在" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { courseApi, scheduleApi } from '@/api'
import { Notebook, Guide, ArrowRight, Clock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const course = ref<any>(null)
const schedules = ref<any[]>([])

const getTypeLabel = (type: number) => {
  const map: Record<number, string> = { 1: '基础', 2: '进阶', 3: '竞技', 4: '私教' }
  return map[type] || '课程'
}

const getCoachImage = (id: number) => `/images/coach/coach-${id}.png`

const fetchCourseDetail = async () => {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    const res: any = await courseApi.getById(id)
    course.value = res?.data || res || null
    if (course.value?.id) {
      const sRes: any = await scheduleApi.getByCourse(course.value.id)
      schedules.value = sRes.data ?? []
    }
  } catch (err) {
    console.error('获取课程详情失败:', err)
    ElMessage.warning('获取课程详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCourseDetail()
})

watch(() => route.params.id, () => {
  fetchCourseDetail()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.course-detail-page { min-height: 100vh; background: #f5f7fa; }

.course-hero { position: relative; padding: 60px 24px; }
.course-hero-bg { position: absolute; inset: 0; background: #1a1a2e; overflow: hidden;
  .hero-bg-img { width: 100%; height: 100%; object-fit: cover; opacity: 0.55; }
  &::after { content: ''; position: absolute; inset: 0; background: rgba(0,0,0,0.3); }
}

.course-hero-content {
  position: relative; z-index: 1; max-width: 1000px; margin: 0 auto; text-align: center; color: #ffffff;
  .course-hero-type { font-size: 12px; padding: 3px 14px; border-radius: 10px; background: rgba(255,255,255,0.2); letter-spacing: 2px; }
  h1 { font-size: 36px; font-weight: 700; margin: 16px 0 12px; }
  p { font-size: 16px; opacity: 0.85; }
}

.course-detail-container {
  max-width: 1000px; margin: -20px auto 0; padding: 0 24px 60px; display: flex; gap: 30px; position: relative; z-index: 1;
}

.detail-main { flex: 1; min-width: 0; }

.detail-card {
  background: $bg-secondary; border-radius: $radius; padding: 24px; margin-bottom: 16px; box-shadow: $shadow-light;

  h3 { font-size: 18px; font-weight: 600; color: $text-primary; margin-bottom: 16px; display: flex; align-items: center; gap: 8px; }
  p { font-size: 15px; color: $text-secondary; line-height: 1.8; }
}

.course-numbers {
  display: flex; gap: 40px; margin-top: 20px; padding-top: 20px; border-top: 1px solid $border-color;
  .num-item { display: flex; flex-direction: column; gap: 4px; }
  .num-val { font-size: 24px; font-weight: 700; color: $accent; }
  .num-lbl { font-size: 13px; color: $text-muted; }
}

.coach-row {
  display: flex; align-items: center; gap: 16px;
  .coach-row-avatar {
    width: 52px; height: 52px; border-radius: 50%; overflow: hidden;
    img { width: 100%; height: 100%; object-fit: cover; object-position: top center; }
  }
  .coach-row-info { flex: 1; h4 { font-size: 15px; font-weight: 600; } p { font-size: 13px; color: $text-muted; } }
}

.detail-sidebar { width: 280px; flex-shrink: 0; }
.sidebar-card { background: $bg-secondary; border-radius: $radius; padding: 24px; box-shadow: $shadow-light; margin-bottom: 16px;
  h4 { font-size: 16px; font-weight: 600; color: $text-primary; margin-bottom: 16px; }
}
.info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid $border-color; font-size: 14px;
  &:last-child { border: none; }
  .info-label { color: $text-muted; }
  .info-value { color: $text-primary; font-weight: 500; }
}

.sidebar-cta .trial-btn { width: 100%; background: linear-gradient(135deg, $warning, #e67e22); border: none; font-size: 15px; font-weight: 600; }

.schedule-grid { display: flex; flex-wrap: wrap; gap: 10px; }
.schedule-item { display: flex; align-items: center; gap: 8px; padding: 8px 14px; background: $accent-light; border-radius: 8px; font-size: 14px;
  .s-day { font-weight: 600; color: $accent; }
  .s-time { color: $text-primary; }
  .s-venue { color: $text-muted; font-size: 12px; }
}
.empty-state { padding: 100px 0; }
</style>
