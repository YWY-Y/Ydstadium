<template>
  <div class="home-page">
    <section class="hero-section">
      <div class="hero-bg">
        <div class="hero-overlay"></div>
        <div class="hero-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
          <div class="shape shape-3"></div>
        </div>
      </div>
      <div class="hero-content">
        <div class="hero-text">
          <h1>
            <span class="hero-subtitle">专业跳绳运动馆</span>
            <span class="hero-title">跳出<span class="accent">健康</span><br/>跳出<span class="accent">未来</span></span>
          </h1>
          <p class="hero-desc">YD Stadium 致力于为每一位学员提供最专业的跳绳训练体验，<br/>从基础到竞技，从儿童到成人，我们陪伴您每一步成长。</p>
          <div class="hero-actions">
            <el-button type="primary" size="large" class="hero-btn-primary" @click="$router.push('/trial')">
              免费体验课 <el-icon><ArrowRight /></el-icon>
            </el-button>
            <el-button size="large" class="hero-btn-secondary" @click="$router.push('/courses')">
              了解课程
            </el-button>
          </div>
          <div class="hero-stats">
            <div class="stat-item">
              <span class="stat-num">{{ stats.memberCount }}</span>
              <span class="stat-label">在训学员</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ stats.coachCount }}</span>
              <span class="stat-label">专业教练</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ stats.venueCount }}</span>
              <span class="stat-label">专业场地</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ stats.courseCount }}</span>
              <span class="stat-label">精品课程</span>
            </div>
          </div>
        </div>
        <div class="hero-visual">
          <div class="visual-card">
            <svg viewBox="0 0 300 400" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect x="20" y="40" width="260" height="340" rx="20" fill="rgba(58,143,212,0.08)"/>
              <circle cx="150" cy="130" r="40" fill="#3a8fd4" opacity="0.9"/>
              <path d="M110 180 C110 180 120 240 150 240 C180 240 190 180 190 180" stroke="#3a8fd4" stroke-width="4" fill="none" stroke-linecap="round" opacity="0.9"/>
              <line x1="100" y1="180" x2="100" y2="320" stroke="#3a8fd4" stroke-width="4" stroke-linecap="round" opacity="0.9"/>
              <line x1="200" y1="180" x2="200" y2="320" stroke="#3a8fd4" stroke-width="4" stroke-linecap="round" opacity="0.9"/>
              <path d="M100 180 C100 180 150 210 200 180" stroke="#3a8fd4" stroke-width="4" fill="none" stroke-linecap="round" opacity="0.9"/>
            </svg>
          </div>
        </div>
      </div>
    </section>

    <section class="features-section">
      <div class="section-header">
        <h2>为什么选择我们</h2>
        <p>专业、科学、快乐的训练体系</p>
      </div>
      <div class="features-grid">
        <div class="feature-card" v-for="item in features" :key="item.title">
          <div class="feature-icon" :style="{ background: item.bg }">
            <el-icon :size="28"><component :is="item.icon" /></el-icon>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </div>
    </section>

    <section class="courses-section" v-if="realCourses.length">
      <div class="section-header">
        <h2>热门课程</h2>
        <p>科学分级，满足不同需求</p>
      </div>
      <div class="courses-grid">
        <div class="course-card" v-for="item in displayCourses" :key="item.id" @click="$router.push('/course/' + item.id)">
          <div class="course-img" :style="{ background: getGradient(item.courseType) }">
            <img :src="`/images/course/course-${(item.id % 6) + 1}.jpg`" class="course-real-img" @error="e => (e.target as HTMLElement).style.display='none'" />
            <div class="course-icon-placeholder">
              <el-icon :size="40"><component :is="getIcon(item.courseType)" /></el-icon>
            </div>
          </div>
          <div class="course-info">
            <span class="course-type">{{ getTypeLabel(item.courseType) }}</span>
            <h3>{{ item.name }}</h3>
            <p>{{ item.description || '专业跳绳训练课程' }}</p>
            <div class="course-meta">
              <span><el-icon><User /></el-icon> {{ item.maxStudents }}人/班</span>
              <span v-if="item.coachName"><el-icon><Guide /></el-icon> {{ item.coachName }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="notice-news" v-if="notices.length">
      <div class="section-header">
        <h2>最新动态</h2>
        <p>训练通知、赛事结果，一手掌握</p>
      </div>
      <div class="notice-grid">
        <div class="notice-card" v-for="item in notices" :key="item.id" @click="$router.push('/notices')">
          <div class="notice-date">{{ formatNoticeDate(item.createTime) }}</div>
          <h4>{{ item.title }}</h4>
          <p>{{ (item.content || '').slice(0, 80) }}{{ (item.content || '').length > 80 ? '...' : '' }}</p>
        </div>
      </div>
    </section>

    <section class="coaches-section">
      <div class="section-header">
        <h2>教练团队</h2>
        <p>经验丰富的专业教练</p>
      </div>
      <div class="coaches-grid-home" v-if="realCoaches.length">
        <div class="coach-card-mini" v-for="item in realCoaches.slice(0, 4)" :key="item.id" @click="$router.push('/coach/' + item.id)">
          <div class="coach-mini-avatar">
            <img :src="getCoachImage(item.id)" :alt="item.name" class="coach-mini-img" @error="e => (e.target as HTMLElement).style.display='none'" />
          </div>
          <div class="coach-mini-info">
            <h4>{{ item.name }}</h4>
            <span>{{ item.specialty || '跳绳教练' }}</span>
          </div>
        </div>
      </div>
      <div class="coaches-preview">
        <el-button type="primary" @click="$router.push('/coaches')">查看全部教练 <el-icon><ArrowRight /></el-icon></el-button>
      </div>
    </section>

    <section class="trial-section">
      <div class="trial-banner">
        <div class="trial-content">
          <h2>还在犹豫？来试一节免费体验课吧！</h2>
          <p>零门槛体验专业跳绳训练，感受运动的乐趣</p>
          <div class="trial-features">
            <span><el-icon><Check /></el-icon> 专业教练指导</span>
            <span><el-icon><Check /></el-icon> 全程免费体验</span>
            <span><el-icon><Check /></el-icon> 适合所有年龄段</span>
          </div>
          <el-button type="warning" size="large" class="trial-cta" @click="$router.push('/trial')">
            立即预约免费体验 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="trial-visual">
          <svg viewBox="0 0 200 200" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="100" cy="100" r="90" fill="rgba(255,255,255,0.15)"/>
            <circle cx="100" cy="100" r="70" fill="rgba(255,255,255,0.1)"/>
            <circle cx="100" cy="60" r="14" fill="#ffffff"/>
            <path d="M82 80 C82 80 88 105 100 105 C112 105 118 80 118 80" stroke="#ffffff" stroke-width="3" fill="none" stroke-linecap="round"/>
            <line x1="78" y1="80" x2="78" y2="140" stroke="#ffffff" stroke-width="3" stroke-linecap="round"/>
            <line x1="122" y1="80" x2="122" y2="140" stroke="#ffffff" stroke-width="3" stroke-linecap="round"/>
            <path d="M78 80 C78 80 100 95 122 80" stroke="#ffffff" stroke-width="3" fill="none" stroke-linecap="round"/>
          </svg>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { courseApi, coachApi, noticeApi, memberApi, venueApi } from '@/api'
import { ArrowRight, Check, User, Guide, Reading, Notebook, Trophy, Star } from '@element-plus/icons-vue'

const realCourses = ref<any[]>([])
const realCoaches = ref<any[]>([])
const notices = ref<any[]>([])

const stats = reactive({
  memberCount: '0',
  coachCount: '0',
  venueCount: '0',
  courseCount: '0'
})

const displayCourses = computed(() => realCourses.value.slice(0, 4))

const getCoachImage = (id: number) => `/images/coach/coach-${id}.png`

const getTypeLabel = (type: number) => {
  const map: Record<number, string> = { 1: '基础', 2: '进阶', 3: '竞技', 4: '私教' }
  return map[type] || '课程'
}

const getGradient = (type: number) => {
  const map: Record<number, string> = {
    1: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    2: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    3: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    4: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  }
  return map[type] || 'linear-gradient(135deg, #a8d8ea 0%, #aa96da 100%)'
}

const getIcon = (type: number) => {
  const map: Record<number, any> = { 1: Reading, 2: Notebook, 3: Trophy, 4: Star }
  return map[type] || Reading
}

const formatNoticeDate = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getMonth() + 1}月${d.getDate()}日`
}

const features = [
  {
    icon: 'Star',
    title: '专业教学体系',
    desc: '科学的课程分级，从基础到竞技逐步提升',
    bg: 'linear-gradient(135deg, #3a8fd4, #2d7bc0)'
  },
  {
    icon: 'Guide',
    title: '资深教练团队',
    desc: '国家级跳绳裁判员、高级教练亲自指导',
    bg: 'linear-gradient(135deg, #27ae60, #1e8449)'
  },
  {
    icon: 'Medal',
    title: '竞赛级训练',
    desc: '培养学员参加全国及国际跳绳比赛',
    bg: 'linear-gradient(135deg, #f39c12, #d68910)'
  },
  {
    icon: 'Location',
    title: '优质场地环境',
    desc: '宽敞明亮的训练场地，国际标准器材配置',
    bg: 'linear-gradient(135deg, #e74c3c, #cb4335)'
  }
]

const fetchHomeData = async () => {
  try {
    const [cRes, coRes, nRes, mRes, vRes]: any = await Promise.all([
      courseApi.getPage({ page: 1, pageSize: 100 }),
      coachApi.getPage({ page: 1, pageSize: 100 }),
      noticeApi.getPage({ page: 1, pageSize: 3 }),
      memberApi.getPage({ page: 1, pageSize: 1 }),
      venueApi.getPage({ page: 1, pageSize: 1 })
    ])

    realCourses.value = (cRes?.data?.records || cRes?.records || cRes?.data || []).filter((c: any) => c.status === 1)
    realCoaches.value = (coRes?.data?.records || coRes?.records || coRes?.data || []).filter((c: any) => c.status === 1)
    notices.value = (nRes?.data?.records || nRes?.records || nRes?.data || [])

    const memberTotal = mRes?.data?.total || mRes?.total || 0
    const venueTotal = vRes?.data?.total || vRes?.total || 0
    stats.memberCount = String(memberTotal)
    stats.coachCount = String(realCoaches.value.length)
    stats.venueCount = String(venueTotal)
    stats.courseCount = String(realCourses.value.length)
  } catch (err) {
    console.error('获取首页数据失败:', err)
  }
}

onMounted(() => {
  fetchHomeData()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.home-page {
  overflow-x: hidden;
}

.hero-section {
  position: relative;
  min-height: 600px;
  display: flex;
  align-items: center;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #0d1b2a 0%, #1a2a3a 30%, #152535 100%);
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: radial-gradient(ellipse at 30% 50%, rgba(58, 143, 212, 0.15) 0%, transparent 60%);
}

.hero-shapes {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(58, 143, 212, 0.06);

  &.shape-1 { width: 600px; height: 600px; top: -200px; right: -100px; }
  &.shape-2 { width: 300px; height: 300px; bottom: -50px; left: 10%; }
  &.shape-3 { width: 200px; height: 200px; top: 20%; right: 40%; }
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px 24px;
  display: flex;
  align-items: center;
  gap: 80px;
  width: 100%;
}

.hero-text { flex: 1; }

.hero-subtitle {
  display: block;
  font-size: 16px;
  color: $accent;
  letter-spacing: 4px;
  margin-bottom: 16px;
}

.hero-title {
  display: block;
  font-size: 56px;
  font-weight: 800;
  color: #ffffff;
  line-height: 1.2;
  margin-bottom: 24px;
  letter-spacing: 2px;

  .accent { color: $accent; }
}

.hero-desc {
  font-size: 16px;
  color: #8899aa;
  line-height: 1.8;
  margin-bottom: 32px;
}

.hero-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 40px;
}

.hero-btn-primary {
  background: linear-gradient(135deg, $accent, $accent-hover);
  border: none;
  padding: 12px 28px;
  font-size: 16px;
  border-radius: $radius;
  height: auto;
  &:hover { background: linear-gradient(135deg, $accent-hover, #2570b0); }
}

.hero-btn-secondary {
  border-color: rgba(255, 255, 255, 0.3);
  color: #ffffff;
  padding: 12px 28px;
  font-size: 16px;
  border-radius: $radius;
  height: auto;
  background: rgba(255, 255, 255, 0.05);
  &:hover { border-color: rgba(255, 255, 255, 0.5); background: rgba(255, 255, 255, 0.1); color: #ffffff; }
}

.hero-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
  color: $accent;
}

.stat-label {
  font-size: 13px;
  color: #667788;
}

.hero-visual {
  flex-shrink: 0;
  width: 300px;
  svg { width: 100%; height: auto; }
}

.features-section,
.courses-section,
.coaches-section,
.notice-news {
  padding: 80px 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.section-header {
  text-align: center;
  margin-bottom: 48px;

  h2 { font-size: 32px; font-weight: 700; color: $text-primary; margin-bottom: 12px; }
  p { font-size: 16px; color: $text-muted; }
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.feature-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 32px 24px;
  text-align: center;
  box-shadow: $shadow-light;
  transition: $transition;

  &:hover { transform: translateY(-4px); box-shadow: $shadow; }

  .feature-icon {
    width: 56px; height: 56px; border-radius: 12px;
    display: flex; align-items: center; justify-content: center;
    margin: 0 auto 16px; color: #ffffff;
  }

  h3 { font-size: 18px; font-weight: 600; color: $text-primary; margin-bottom: 8px; }
  p { font-size: 14px; color: $text-secondary; line-height: 1.6; }
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.course-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  overflow: hidden;
  box-shadow: $shadow-light;
  transition: $transition;
  cursor: pointer;

  &:hover { transform: translateY(-4px); box-shadow: $shadow; }
}

.course-img {
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  .course-real-img {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    opacity: 0.6;
  }
  .course-icon-placeholder { color: rgba(255, 255, 255, 0.75); position: relative; z-index: 1; }
}

.course-info { padding: 20px; }

.course-type {
  font-size: 12px;
  color: $accent;
  font-weight: 600;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.course-info h3 { font-size: 18px; font-weight: 600; color: $text-primary; margin: 8px 0; }
.course-info p { font-size: 14px; color: $text-secondary; line-height: 1.6; margin-bottom: 12px; }

.course-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: $text-muted;
  span { display: flex; align-items: center; gap: 4px; }
}

.notice-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.notice-card {
  background: $bg-secondary;
  border-radius: $radius;
  padding: 24px;
  box-shadow: $shadow-light;
  cursor: pointer;
  transition: $transition;
  border-left: 3px solid $accent;

  &:hover { transform: translateY(-2px); box-shadow: $shadow; }

  .notice-date { font-size: 12px; color: $accent; margin-bottom: 8px; font-weight: 600; }
  h4 { font-size: 16px; font-weight: 600; color: $text-primary; margin-bottom: 8px; }
  p { font-size: 13px; color: $text-secondary; line-height: 1.6; }
}

.coaches-grid-home {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.coach-card-mini {
  background: $bg-secondary;
  border-radius: $radius;
  padding: 24px 16px;
  text-align: center;
  box-shadow: $shadow-light;
  cursor: pointer;
  transition: $transition;

  &:hover { transform: translateY(-3px); box-shadow: $shadow; }
}

.coach-mini-avatar {
  width: 72px; height: 72px;
  border-radius: 50%;
  overflow: hidden;
  margin: 0 auto 12px;
  background: linear-gradient(135deg, #e8eef5, #d8e0e8);

  .coach-mini-img { width: 100%; height: 100%; object-fit: cover; object-position: top center; }
}

.coach-mini-info {
  h4 { font-size: 15px; font-weight: 600; color: $text-primary; margin-bottom: 4px; }
  span { font-size: 12px; color: $accent; }
}

.coaches-preview {
  text-align: center;
}

.trial-section {
  padding: 80px 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.trial-banner {
  background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
  border-radius: $radius-lg;
  padding: 48px;
  display: flex;
  align-items: center;
  gap: 40px;
  overflow: hidden;
}

.trial-content {
  flex: 1;
  color: #ffffff;
  h2 { font-size: 28px; font-weight: 700; margin-bottom: 12px; }
  p { font-size: 16px; opacity: 0.9; margin-bottom: 20px; }
}

.trial-features {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
  span { display: flex; align-items: center; gap: 6px; font-size: 14px; opacity: 0.85; }
}

.trial-cta {
  background: #ffffff;
  color: #f39c12;
  border: none;
  font-size: 16px;
  font-weight: 600;
  padding: 14px 32px;
  border-radius: $radius;
  height: auto;
  &:hover { background: #fef9e7; color: #e67e22; }
}

.trial-visual {
  flex-shrink: 0;
  width: 160px;
  svg { width: 100%; height: auto; }
}

@media (max-width: 768px) {
  .hero-title { font-size: 36px; }
  .hero-content { flex-direction: column; }
  .hero-visual { width: 200px; }
  .hero-stats { gap: 20px; }
  .features-grid, .courses-grid { grid-template-columns: repeat(2, 1fr); }
  .coaches-grid-home { grid-template-columns: repeat(2, 1fr); }
  .notice-grid { grid-template-columns: repeat(1, 1fr); }
  .stat-num { font-size: 22px; }
}
</style>
