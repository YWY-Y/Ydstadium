<template>
  <div class="coach-detail-page" v-loading="loading">
    <template v-if="coach">
      <section class="coach-hero">
        <div class="coach-hero-bg">
          <img :src="`/images/coach/coach-${(coach.id % 4) + 1}.png`" class="hero-bg-img" @error="e => (e.target as HTMLElement).style.display='none'" />
        </div>
        <div class="coach-hero-content">
          <div class="coach-hero-avatar">
            <img :src="getCoachImage(coach.id)" :alt="coach.name" class="coach-hero-img" @error="e => (e.target as HTMLElement).style.display='none'" />
          </div>
          <div class="coach-hero-info">
            <span class="coach-tag">{{ getLevelText(coach.level) }}教练</span>
            <h1>{{ coach.name }}</h1>
            <p class="coach-specialty">{{ coach.specialty || '跳绳教练' }}</p>
          </div>
        </div>
      </section>

      <div class="coach-detail-container">
        <div class="detail-main">
          <div class="detail-card">
            <h3>个人简介</h3>
            <p>{{ coach.description || '资深跳绳教练，拥有丰富的教学经验和专业的训练方法，致力于帮助每一位学员在跳绳运动中找到自信与快乐。' }}</p>
          </div>

          <div class="detail-card" v-if="coach.awards">
            <h3><el-icon><Medal /></el-icon> 获奖荣誉</h3>
            <div class="awards-list">
              <span class="award-item" v-for="(a, idx) in splitAwards(coach.awards)" :key="idx">
                <el-icon><Trophy /></el-icon> {{ a }}
              </span>
            </div>
          </div>

          <div class="detail-card" v-if="coachSummary && coachSummary.length">
            <h3><el-icon><Reading /></el-icon> 执教课程</h3>
            <div class="coach-courses-list">
              <div class="coach-course-item" v-for="cs in coachSummary" :key="cs.courseId">
                <div class="cc-name">{{ cs.courseName }}</div>
                <div class="cc-info">
                  <span><el-icon><User /></el-icon> {{ cs.totalBookings || 0 }}人已报</span>
                  <el-tag size="small" type="primary">{{ getTypeLabel(cs.courseType) }}</el-tag>
                </div>
                <el-button size="small" type="primary" class="cc-btn" @click="$router.push('/course/' + cs.courseId)">查看课程</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-sidebar">
          <div class="sidebar-card">
            <h4>基本信息</h4>
            <div class="info-row">
              <span class="info-label">等级</span>
              <span class="info-value">{{ getLevelText(coach.level) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">专长</span>
              <span class="info-value">{{ coach.specialty || '—' }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">状态</span>
              <span class="info-value" :class="coach.status === 1 ? 'text-success' : 'text-danger'">
                {{ coach.status === 1 ? '在职' : '离职' }}
              </span>
            </div>
          </div>

          <div class="sidebar-cta">
            <el-button type="warning" size="large" class="trial-btn" @click="$router.push('/trial')">
              预约体验课 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </template>

    <div class="empty-state" v-if="!loading && !coach">
      <el-empty description="教练信息不存在" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { coachApi, coachSummaryApi } from '@/api'
import { Medal, Trophy, Reading, User, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const coach = ref<any>(null)
const coachSummary = ref<any[]>([])

const getCoachImage = (id: number) => `/images/coach/coach-${id}.png`

const getLevelText = (level: number) => {
  const map: Record<number, string> = { 1: '初级', 2: '中级', 3: '高级' }
  return map[level] || '初级'
}

const getTypeLabel = (type: number) => {
  const map: Record<number, string> = { 1: '基础', 2: '进阶', 3: '竞技', 4: '私教' }
  return map[type] || '课程'
}

const splitAwards = (awards: string) => {
  return awards.split('|').map(s => s.trim()).filter(Boolean)
}

const fetchCoachDetail = async () => {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    const res: any = await coachApi.getById(id)
    coach.value = res?.data || res || null

    // Fetch coach summary
    try {
      const summaryRes: any = await coachSummaryApi.getSummary(id)
      coachSummary.value = summaryRes?.data || summaryRes || []
    } catch (e) {}
  } catch (err) {
    console.error('获取教练详情失败:', err)
    ElMessage.warning('获取教练详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCoachDetail()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.coach-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.coach-hero {
  position: relative;
  padding: 60px 24px;
}

.coach-hero-bg { position: absolute; inset: 0; background: #1a1a2e; overflow: hidden;
  .hero-bg-img { width: 100%; height: 100%; object-fit: cover; opacity: 0.55; }
  &::after { content: ''; position: absolute; inset: 0; background: rgba(0,0,0,0.3); }
}

.coach-hero-content {
  position: relative;
  z-index: 1;
  max-width: 1000px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 30px;
  color: #ffffff;
}

.coach-hero-avatar {
  width: 120px; height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid rgba(255, 255, 255, 0.3);

  .coach-hero-img { width: 100%; height: 100%; object-fit: cover; object-position: top center; }
}

.coach-hero-info {
  .coach-tag {
    font-size: 12px;
    padding: 3px 12px;
    border-radius: 10px;
    background: rgba(255, 255, 255, 0.2);
    margin-bottom: 8px;
    display: inline-block;
  }

  h1 { font-size: 32px; font-weight: 700; margin: 8px 0 6px; }
  .coach-specialty { font-size: 16px; opacity: 0.85; }
}

.coach-detail-container {
  max-width: 1000px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  display: flex;
  gap: 30px;
  position: relative;
  z-index: 1;
}

.detail-main {
  flex: 1;
  min-width: 0;
}

.detail-card {
  background: $bg-secondary;
  border-radius: $radius;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: $shadow-light;

  h3 {
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  p { font-size: 15px; color: $text-secondary; line-height: 1.8; }
}

.awards-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.award-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: $text-secondary;
  padding: 8px 12px;
  background: #fff8e1;
  border-radius: 6px;
  color: #f39c12;
  font-weight: 500;
}

.coach-courses-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coach-course-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  background: $bg-hover;
  border-radius: 6px;

  .cc-name { font-size: 15px; font-weight: 600; color: $text-primary; flex: 1; }
  .cc-info {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 13px;
    color: $text-muted;
    span { display: flex; align-items: center; gap: 4px; }
  }
  .cc-btn { flex-shrink: 0; }
}

.detail-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.sidebar-card {
  background: $bg-secondary;
  border-radius: $radius;
  padding: 24px;
  box-shadow: $shadow-light;
  margin-bottom: 16px;

  h4 { font-size: 16px; font-weight: 600; color: $text-primary; margin-bottom: 16px; }
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid $border-color;
  font-size: 14px;

  &:last-child { border: none; }

  .info-label { color: $text-muted; }
  .info-value { color: $text-primary; font-weight: 500; }
  .text-success { color: $success; }
  .text-danger { color: $danger; }
}

.sidebar-cta .trial-btn {
  width: 100%;
  background: linear-gradient(135deg, $warning, #e67e22);
  border: none;
  font-size: 15px;
  font-weight: 600;
}

.empty-state { padding: 100px 0; }
</style>
