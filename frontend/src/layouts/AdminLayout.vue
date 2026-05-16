<template>
  <div class="admin-layout">
    <aside class="sidebar" :class="{ collapsed: store.sidebarCollapsed }">
      <div class="sidebar-header">
        <div class="logo-area">
          <svg class="rope-icon" viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="20" cy="12" r="4" fill="#3a8fd4"/>
            <path d="M12 16 C12 16 14 28 20 28 C26 28 28 16 28 16" stroke="#3a8fd4" stroke-width="2" fill="none" stroke-linecap="round"/>
            <line x1="10" y1="16" x2="10" y2="34" stroke="#3a8fd4" stroke-width="2" stroke-linecap="round"/>
            <line x1="30" y1="16" x2="30" y2="34" stroke="#3a8fd4" stroke-width="2" stroke-linecap="round"/>
            <path d="M10 16 C10 16 20 22 30 16" stroke="#3a8fd4" stroke-width="2" fill="none" stroke-linecap="round"/>
          </svg>
          <span class="logo-text" v-show="!store.sidebarCollapsed">YD Stadium</span>
        </div>
      </div>

      <div class="rope-divider">
        <svg width="100%" height="6" viewBox="0 0 200 6" preserveAspectRatio="none">
          <path d="M0 3 Q25 0 50 3 Q75 6 100 3 Q125 0 150 3 Q175 6 200 3" stroke="rgba(58,143,212,0.2)" stroke-width="1.5" fill="none"/>
        </svg>
      </div>

      <nav class="sidebar-nav">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: currentRoute === item.path }"
        >
          <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
          <span class="nav-label" v-show="!store.sidebarCollapsed">{{ item.label }}</span>
          <div class="nav-active-bar" v-if="currentRoute === item.path"></div>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="rope-divider">
          <svg width="100%" height="6" viewBox="0 0 200 6" preserveAspectRatio="none">
            <path d="M0 3 Q25 0 50 3 Q75 6 100 3 Q125 0 150 3 Q175 6 200 3" stroke="rgba(58,143,212,0.2)" stroke-width="1.5" fill="none"/>
          </svg>
        </div>
        <div class="footer-info" v-show="!store.sidebarCollapsed">
          <span class="footer-text">运动场馆管理系统 v1.0</span>
        </div>
      </div>
    </aside>

    <div class="main-area">
      <header class="top-bar">
        <div class="top-left">
          <el-icon class="collapse-btn" @click="store.toggleSidebar">
            <Fold v-if="!store.sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
          <div class="breadcrumb-area">
            <span class="current-page">{{ currentPageTitle }}</span>
          </div>
        </div>
        <div class="top-right">
          <router-link to="/" class="front-link-btn" title="返回前台首页">
            <el-icon><HomeFilled /></el-icon>
            <span>前台首页</span>
          </router-link>
          <span class="user-name">{{ store.userInfo?.name || '用户' }}</span>
          <span class="role-tag" :class="store.role">{{ store.isAdmin ? '管理员' : store.isCoach ? '教练' : '普通用户' }}</span>
          <el-button text class="logout-btn" @click="handleLogout"><el-icon><SwitchButton /></el-icon> 退出</el-button>
        </div>
      </header>

      <main class="content-area">
        <div class="watermark"></div>
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores'
import { ElMessageBox } from 'element-plus'
import {
  Fold, Expand, DataBoard, User, Guide, Reading, Calendar,
  Location, Trophy, Box, Wallet, Clock, Bell, Medal, Star, SwitchButton, HomeFilled, Collection
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const store = useAppStore()

const currentRoute = computed(() => route.path)

const currentPageTitle = computed(() => {
  const item = allMenuItems.find(m => m.path === route.path)
  return item ? item.label : '仪表盘'
})

const allMenuItems = [
  { path: '/admin/dashboard', label: '仪表盘', icon: DataBoard },
  { path: '/admin/members', label: '会员管理', icon: User, adminOnly: true },
  { path: '/admin/coaches', label: '教练管理', icon: Guide, adminOnly: true },
  { path: '/admin/courses', label: '课程管理', icon: Reading },
  { path: '/admin/bookings', label: '预约管理', icon: Calendar },
  { path: '/admin/venues', label: '场馆管理', icon: Location, adminOnly: true },
  { path: '/admin/competitions', label: '比赛管理', icon: Trophy, adminOnly: true },
  { path: '/admin/equipment', label: '器材管理', icon: Box, adminOnly: true },
  { path: '/admin/payments', label: '缴费管理', icon: Wallet, adminOnly: true },
  { path: '/admin/attendance', label: '考勤管理', icon: Clock },
  { path: '/admin/notices', label: '公告管理', icon: Bell, adminOnly: true },
  { path: '/admin/scores', label: '成绩管理', icon: Medal },
  { path: '/admin/coach-summary', label: '教练课程汇总', icon: Guide },
  { path: '/admin/trial', label: '体验课管理', icon: Star },
  { path: '/admin/products', label: '套餐产品', icon: Collection, adminOnly: true }
]

const menuItems = computed(() => {
  if (store.isAdmin) return allMenuItems
  if (store.isCoach) return allMenuItems.filter(m => !m.adminOnly)
  return allMenuItems.filter(m => !m.admin)
})

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    store.logout()
    router.push('/')
  } catch (e) {}
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.admin-layout {
  display: flex;
  height: 100vh;
  width: 100vw;
  background: $bg-primary;
}

.sidebar {
  width: 220px;
  min-width: 220px;
  height: 100vh;
  background: $bg-secondary;
  border-right: 1px solid $border-color;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease, min-width 0.3s ease;
  overflow: hidden;

  &.collapsed {
    width: 64px;
    min-width: 64px;
  }
}

.sidebar-header {
  padding: 20px 16px;
  flex-shrink: 0;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rope-icon {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: $accent;
  letter-spacing: 2px;
  white-space: nowrap;
  text-transform: uppercase;
}

.rope-divider {
  padding: 0 16px;
  flex-shrink: 0;
}

.sidebar-nav {
  flex: 1;
  padding: 8px 0;
  overflow-y: auto;
  overflow-x: hidden;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  margin: 2px 8px;
  border-radius: $radius-sm;
  color: $text-secondary;
  text-decoration: none;
  transition: $transition;
  position: relative;
  white-space: nowrap;

  &:hover {
    background: $bg-hover;
    color: $accent;
  }

  &.active {
    background: $accent-light;
    color: $accent;

    .nav-icon {
      color: $accent;
    }
  }
}

.nav-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.nav-label {
  font-size: 14px;
  font-weight: 500;
}

.nav-active-bar {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 20px;
  background: $accent;
  border-radius: 0 2px 2px 0;
}

.sidebar-footer {
  flex-shrink: 0;
  padding: 12px 0;
}

.footer-info {
  padding: 8px 20px;
}

.footer-text {
  font-size: 11px;
  color: $text-muted;
  letter-spacing: 0.5px;
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-bar {
  height: 56px;
  min-height: 56px;
  background: $bg-secondary;
  border-bottom: 1px solid $border-color;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.top-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  color: $text-secondary;
  cursor: pointer;
  transition: $transition;

  &:hover {
    color: $accent;
  }
}

.breadcrumb-area {
  display: flex;
  align-items: center;
}

.current-page {
  font-size: 16px;
  font-weight: 600;
  color: $text-primary;
  letter-spacing: 1px;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 14px;
  color: $text-primary;
  font-weight: 500;
}

.front-link-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 14px;
  border-radius: 16px;
  background: $accent-light;
  color: $accent;
  text-decoration: none;
  font-size: 13px;
  font-weight: 500;
  transition: $transition;
  margin-right: 8px;

  &:hover {
    background: #d0e8f8;
    color: $accent-hover;
  }
}

.role-tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 500;

  &.admin {
    background: $accent-light;
    color: $accent;
  }
  &.coach {
    background: #e8f5e9;
    color: #27ae60;
  }
  &.user {
    background: $bg-hover;
    color: $text-secondary;
  }
}

.logout-btn {
  color: $text-secondary;
  font-size: 13px;
  padding: 4px 8px;
  &:hover { color: $danger; }
}

.content-area {
  flex: 1;
  overflow: hidden;
  background: $bg-primary;
  position: relative;
  display: flex;
  flex-direction: column;
}

.watermark {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  opacity: 0.03;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='200' height='200' viewBox='0 0 200 200'%3E%3Ccircle cx='100' cy='60' r='16' fill='%233a8fd4'/%3E%3Cpath d='M68 80 C68 80 78 130 100 130 C122 130 132 80 132 80' stroke='%233a8fd4' stroke-width='6' fill='none' stroke-linecap='round'/%3E%3Cline x1='58' y1='80' x2='58' y2='150' stroke='%233a8fd4' stroke-width='6' stroke-linecap='round'/%3E%3Cline x1='142' y1='80' x2='142' y2='150' stroke='%233a8fd4' stroke-width='6' stroke-linecap='round'/%3E%3Cpath d='M58 80 C58 80 100 105 142 80' stroke='%233a8fd4' stroke-width='6' fill='none' stroke-linecap='round'/%3E%3Ctext x='100' y='180' text-anchor='middle' font-size='16' font-weight='bold' fill='%233a8fd4' font-family='Arial'%3EYD STADIUM%3C/text%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 240px 240px;
}
</style>
