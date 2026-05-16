<template>
  <div class="events-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>赛事活动</h1>
        <p>精彩赛事，展现自我</p>
      </div>
    </section>

    <div class="events-container">
      <div class="events-grid" v-loading="loading">
        <div class="event-card" v-for="item in events" :key="item.id" @click="$router.push('/event/' + item.id)">
          <div class="event-img">
            <span class="event-status-tag" :class="'status-' + item.status">{{ compStatusMap[item.status] || '-' }}</span>
            <img :src="getEventImage(item.id)" :alt="item.name" class="event-img-el" @error="onEventImgError" />
          </div>
          <div class="event-body">
            <h3>{{ item.name }}</h3>
            <p class="event-desc">{{ item.description || '精彩赛事，敬请期待' }}</p>
            <div class="event-meta">
              <span><el-icon><Calendar /></el-icon> {{ formatDate(item.startTime) }}</span>
              <span><el-icon><Location /></el-icon> {{ item.venueName || 'YD Stadium' }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && events.length === 0">
        <el-empty description="暂无赛事信息">
          <p class="empty-tip">敬请期待更多精彩赛事！</p>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { competitionApi } from '@/api'
import { Trophy, Calendar, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const compStatusMap: Record<number, string> = { 0: '未开始', 1: '进行中', 2: '已结束' }

const loading = ref(false)
const events = ref<any[]>([])

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return d.toLocaleDateString('zh-CN')
}

const onEventImgError = (e: Event) => {
  const img = e.target as HTMLImageElement
  img.src = '/images/event/event-1.jpg'
}

const getEventImage = (id: number) => {
  return `/images/event/event-${(id % 3) + 1}.jpg`
}

const fetchEvents = async () => {
  loading.value = true
  try {
    const res: any = await competitionApi.getPage({ page: 1, pageSize: 100 })
    events.value = res?.data?.records || res?.records || res?.data || []
  } catch (err) {
    console.error('获取赛事列表失败:', err)
    ElMessage.warning('获取赛事列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchEvents()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.events-page {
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

.events-container {
  max-width: 1200px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  position: relative;
  z-index: 1;
}

.events-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.event-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  overflow: hidden;
  box-shadow: $shadow-light;
  transition: $transition;

  &:hover {
    transform: translateY(-4px);
    box-shadow: $shadow;
  }
}

.event-img {
  height: 160px;
  background: linear-gradient(135deg, #6c1d5c, #a8398f);
  position: relative;
  overflow: hidden;

  .event-img-el {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.event-status-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 2px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
  z-index: 2;

  &.status-0 { background: #909399; }
  &.status-1 { background: #e6a23c; }
  &.status-2 { background: #67c23a; }
}

.event-body {
  padding: 20px;

  h3 {
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 8px;
  }
}

.event-desc {
  font-size: 14px;
  color: $text-secondary;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.event-meta {
  display: flex;
  gap: 16px;

  span {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: $text-muted;
  }
}

.empty-state {
  padding: 80px 0;
  text-align: center;
}

.empty-tip {
  margin-top: 12px;
  color: $text-muted;
  font-size: 14px;
}

@media (max-width: 768px) {
  .events-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
