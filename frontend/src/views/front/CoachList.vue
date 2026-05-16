<template>
  <div class="coach-list-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>教练团队</h1>
        <p>国家级教练，专业指导每一位学员</p>
      </div>
    </section>

    <div class="coach-container">
      <div class="coaches-grid" v-loading="loading">
        <div class="coach-card" v-for="item in coaches" :key="item.id" @click="$router.push('/coach/' + item.id)">
          <div class="coach-avatar">
            <img
              :src="getCoachImage(item.id)"
              :alt="item.name"
              class="coach-img"
              @error="handleImgError"
            />
          </div>
          <div class="coach-info">
            <h3>{{ item.name }}</h3>
            <p class="coach-title">{{ item.specialty || '跳绳教练' }}</p>
            <p class="coach-desc">{{ item.description || '资深跳绳教练，丰富的教学经验' }}</p>
            <div class="coach-stats">
              <div class="stat">
                <span class="stat-label">等级</span>
                <span class="stat-value">{{ getLevelText(item.level) }}</span>
              </div>
            </div>
            <div class="coach-awards" v-if="item.awards">
              <span class="award-tag" v-for="(award, idx) in splitAwards(item.awards)" :key="idx">
                <el-icon><Medal /></el-icon> {{ award }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && coaches.length === 0">
        <el-empty description="暂无教练信息" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { coachApi } from '@/api'
import { User, Medal } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const getCoachImage = (id: number) => {
  return `/images/coach/coach-${id}.png`
}

const handleImgError = (e: Event) => {
  const target = e.target as HTMLImageElement
  target.style.display = 'none'
}

const loading = ref(false)
const getLevelText = (level: number) => {
  const map: Record<number, string> = { 1: '初级', 2: '中级', 3: '高级' }
  return map[level] || '初级'
}

const splitAwards = (awards: string) => {
  return awards.split('|').map(s => s.trim()).filter(Boolean)
}

const coaches = ref<any[]>([])

const fetchCoaches = async () => {
  loading.value = true
  try {
    const res: any = await coachApi.getPage({ page: 1, pageSize: 100 })
    coaches.value = res?.data?.records || res?.records || res?.data || []
  } catch (err) {
    console.error('获取教练列表失败:', err)
    ElMessage.warning('获取教练列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCoaches()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.coach-list-page {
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
  background: linear-gradient(135deg, #1a2a3a 0%, #0d1b2a 100%);
}

.page-hero-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;

  h1 {
    font-size: 36px;
    font-weight: 700;
    color: #ffffff;
    margin-bottom: 12px;
  }

  p {
    font-size: 16px;
    color: #8899aa;
  }
}

.coach-container {
  max-width: 1200px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  position: relative;
  z-index: 1;
}

.coaches-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.coach-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  overflow: hidden;
  box-shadow: $shadow-light;
  transition: $transition;
  cursor: pointer;

  &:hover {
    transform: translateY(-4px);
    box-shadow: $shadow;
  }
}

.coach-avatar {
  height: 200px;
  overflow: hidden;
  position: relative;
  background: linear-gradient(135deg, #e8eef5 0%, #d8e0e8 100%);

  .coach-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: top center;
    transition: transform 0.4s ease;
  }

  &:hover .coach-img {
    transform: scale(1.05);
  }
}

.coach-info {
  padding: 24px;
}

.coach-info h3 {
  font-size: 20px;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 6px;
}

.coach-title {
  font-size: 14px;
  color: $accent;
  font-weight: 500;
  margin-bottom: 10px;
  letter-spacing: 1px;
}

.coach-desc {
  font-size: 14px;
  color: $text-secondary;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.coach-stats {
  display: flex;
  gap: 24px;
  padding-top: 16px;
  border-top: 1px solid $border-color;
  margin-bottom: 12px;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 12px;
  color: $text-muted;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: $text-primary;
}

.coach-awards {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.award-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 12px;
  background: #fff8e1;
  color: #f39c12;
  font-weight: 500;
  white-space: nowrap;

  .el-icon {
    font-size: 13px;
  }
}

.empty-state {
  padding: 80px 0;
}

@media (max-width: 768px) {
  .coaches-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
