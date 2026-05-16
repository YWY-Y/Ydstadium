<template>
  <div class="venue-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>场地展示</h1>
        <p>宽敞明亮的专业训练环境</p>
      </div>
    </section>

    <div class="venue-container">
      <div class="venue-grid" v-loading="loading">
        <div class="venue-card" v-for="item in venues" :key="item.id">
          <div class="venue-img">
            <img :src="getVenueImage(item.id)" :alt="item.name" class="venue-img-el" @error="onImgError" />
            <div class="venue-status-badge" :class="item.status === 1 ? 'open' : 'closed'">
              {{ item.status === 1 ? '开放中' : '维护中' }}
            </div>
          </div>
          <div class="venue-body">
            <h3>{{ item.name }}</h3>
            <p class="venue-location"><el-icon><Location /></el-icon> 面积: {{ item.area }}m²</p>
            <div class="venue-info">
              <span><el-icon><User /></el-icon> 容量: {{ item.capacity }}人</span>
              <span><el-icon><Clock /></el-icon> 08:00 - 21:00</span>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && venues.length === 0">
        <el-empty description="暂无场地信息" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { venueApi } from '@/api'
import { Location, User, Clock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const venues = ref<any[]>([])

const onImgError = (e: Event) => {
  const img = e.target as HTMLImageElement
  img.src = '/images/venue/venue-1.jpg'
}

const getVenueImage = (id: number) => {
  return `/images/venue/venue-${(id % 6) + 1}.jpg`
}

const fetchVenues = async () => {
  loading.value = true
  try {
    const res: any = await venueApi.getPage({ page: 1, pageSize: 100 })
    venues.value = res?.data?.records || res?.records || res?.data || []
  } catch (err) {
    console.error('获取场地列表失败:', err)
    ElMessage.warning('获取场地列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchVenues()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.venue-page {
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

.venue-container {
  max-width: 1200px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  position: relative;
  z-index: 1;
}

.venue-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.venue-card {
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

.venue-img {
  height: 160px;
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  position: relative;
  overflow: hidden;

  .venue-img-el {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.venue-status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 10px;
  font-weight: 600;

  &.open {
    background: rgba(39, 174, 96, 0.9);
    color: #ffffff;
  }

  &.closed {
    background: rgba(231, 76, 60, 0.9);
    color: #ffffff;
  }
}

.venue-body {
  padding: 20px;

  h3 {
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 8px;
  }
}

.venue-location {
  font-size: 13px;
  color: $text-muted;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.venue-info {
  display: flex;
  gap: 16px;

  span {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: $text-secondary;
  }
}

.empty-state {
  padding: 80px 0;
}

@media (max-width: 768px) {
  .venue-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
