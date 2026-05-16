<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">
        <svg class="title-icon" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg">
          <circle cx="16" cy="10" r="3" fill="white"/>
          <path d="M10 13 C10 13 12 24 16 24 C20 24 22 13 22 13" stroke="white" stroke-width="1.5" fill="none" stroke-linecap="round"/>
          <line x1="8" y1="13" x2="8" y2="28" stroke="white" stroke-width="1.5" stroke-linecap="round"/>
          <line x1="24" y1="13" x2="24" y2="28" stroke="white" stroke-width="1.5" stroke-linecap="round"/>
          <path d="M8 13 C8 13 16 17 24 13" stroke="white" stroke-width="1.5" fill="none" stroke-linecap="round"/>
        </svg>
        <span>仪表盘</span>
      </div>
    </div>

    <div class="stat-cards">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-label">{{ stat.label }}</div>
        <div class="stat-value">{{ stat.value }}</div>
        <el-icon class="stat-icon"><component :is="stat.icon" /></el-icon>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="dashboard-card wide">
        <div class="card-header">
          <span class="card-title">快捷入口</span>
          <div class="rope-line"></div>
        </div>
        <div class="quick-links">
          <router-link
            v-for="link in quickLinks"
            :key="link.path"
            :to="link.path"
            class="quick-link-item"
          >
            <el-icon class="link-icon"><component :is="link.icon" /></el-icon>
            <span class="link-label">{{ link.label }}</span>
            <svg class="link-arrow" viewBox="0 0 24 24" fill="none">
              <path d="M9 6 L15 12 L9 18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </router-link>
        </div>
      </div>

      <div class="dashboard-card">
        <div class="card-header">
          <span class="card-title">系统信息</span>
          <div class="rope-line"></div>
        </div>
        <div class="info-list">
          <div class="info-item">
            <span class="info-label">系统名称</span>
            <span class="info-value">YD Stadium</span>
          </div>
          <div class="info-item">
            <span class="info-label">系统版本</span>
            <span class="info-value">v1.0.0</span>
          </div>
          <div class="info-item">
            <span class="info-label">技术栈</span>
            <span class="info-value">Vue 3 + Element Plus</span>
          </div>
          <div class="info-item">
            <span class="info-label">后端服务</span>
            <span class="info-value" :class="{ online: backendOnline, offline: !backendOnline }">
              {{ backendOnline ? '在线' : '离线' }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { memberApi, coachApi, courseApi, venueApi, equipmentApi, bookingApi, competitionApi, paymentApi } from '@/api'
import {
  User, Guide, Reading, Location, Box, Calendar, Trophy, Wallet
} from '@element-plus/icons-vue'

const backendOnline = ref(false)

const stats = ref([
  { label: '会员总数', value: '-', icon: User },
  { label: '教练总数', value: '-', icon: Guide },
  { label: '课程总数', value: '-', icon: Reading },
  { label: '场馆总数', value: '-', icon: Location },
  { label: '器材总数', value: '-', icon: Box },
  { label: '预约总数', value: '-', icon: Calendar },
  { label: '比赛总数', value: '-', icon: Trophy },
  { label: '缴费总数', value: '-', icon: Wallet }
])

const quickLinks = [
  { path: '/admin/members', label: '会员管理', icon: User },
  { path: '/admin/coaches', label: '教练管理', icon: Guide },
  { path: '/admin/courses', label: '课程管理', icon: Reading },
  { path: '/admin/bookings', label: '预约管理', icon: Calendar },
  { path: '/admin/venues', label: '场馆管理', icon: Location },
  { path: '/admin/competitions', label: '比赛管理', icon: Trophy },
  { path: '/admin/equipment', label: '器材管理', icon: Box },
  { path: '/admin/payments', label: '缴费管理', icon: Wallet }
]

const loadStats = async () => {
  try {
    const apis = [
      { api: memberApi.getPage, index: 0 },
      { api: coachApi.getPage, index: 1 },
      { api: courseApi.getPage, index: 2 },
      { api: venueApi.getPage, index: 3 },
      { api: equipmentApi.getPage, index: 4 },
      { api: bookingApi.getPage, index: 5 },
      { api: competitionApi.getPage, index: 6 },
      { api: paymentApi.getPage, index: 7 }
    ]

    const results = await Promise.allSettled(
      apis.map(({ api }) => api({ current: 1, size: 1 }))
    )

    results.forEach((result, i) => {
      if (result.status === 'fulfilled') {
        const res: any = result.value
        const total = res.data?.total ?? res.total ?? 0
        stats.value[i].value = String(total)
        if (i === 0) backendOnline.value = true
      }
    })
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.dashboard-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.dashboard-card {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius;
  padding: 20px;

  &.wide {
    grid-column: 1;
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: $text-primary;
  letter-spacing: 0.5px;
}

.rope-line {
  width: 60px;
  height: 4px;
  background: repeating-linear-gradient(
    90deg,
    $text-primary 0px,
    $text-primary 4px,
    transparent 4px,
    transparent 8px
  );
  opacity: 0.2;
  border-radius: 2px;
}

.quick-links {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-link-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: $bg-secondary;
  border: 1px solid $border-color;
  border-radius: $radius;
  color: $text-secondary;
  text-decoration: none;
  transition: $transition;

  &:hover {
    background: $bg-hover;
    border-color: $border-light;
    color: $text-primary;

    .link-arrow {
      opacity: 1;
      transform: translateX(0);
    }
  }
}

.link-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.link-label {
  flex: 1;
  font-size: 14px;
  font-weight: 500;
}

.link-arrow {
  width: 16px;
  height: 16px;
  opacity: 0;
  transform: translateX(-8px);
  transition: $transition;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid $border-color;

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 13px;
  color: $text-muted;
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: $text-primary;

  &.online {
    color: $success;
  }

  &.offline {
    color: $danger;
  }
}
</style>
