<template>
  <div class="front-layout">
    <header class="front-header" :class="{ scrolled: isScrolled }">
      <div class="header-inner">
        <router-link to="/" class="logo-area">
          <svg class="rope-icon" viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="20" cy="12" r="4" fill="#3a8fd4"/>
            <path d="M12 16 C12 16 14 28 20 28 C26 28 28 16 28 16" stroke="#3a8fd4" stroke-width="2" fill="none" stroke-linecap="round"/>
            <line x1="10" y1="16" x2="10" y2="34" stroke="#3a8fd4" stroke-width="2" stroke-linecap="round"/>
            <line x1="30" y1="16" x2="30" y2="34" stroke="#3a8fd4" stroke-width="2" stroke-linecap="round"/>
            <path d="M10 16 C10 16 20 22 30 16" stroke="#3a8fd4" stroke-width="2" fill="none" stroke-linecap="round"/>
          </svg>
          <span class="logo-text">YD Stadium</span>
        </router-link>

        <nav class="main-nav">
          <router-link to="/" class="nav-link" :class="{ active: $route.path === '/' }">首页</router-link>
          <router-link to="/courses" class="nav-link" :class="{ active: $route.path === '/courses' }">课程中心</router-link>
          <router-link to="/coaches" class="nav-link" :class="{ active: $route.path === '/coaches' }">教练团队</router-link>
          <router-link to="/venues" class="nav-link" :class="{ active: $route.path === '/venues' }">场地展示</router-link>
          <router-link to="/events" class="nav-link" :class="{ active: $route.path === '/events' }">赛事活动</router-link>
          <router-link to="/notices" class="nav-link" :class="{ active: $route.path === '/notices' }">公告</router-link>
          <router-link to="/ranking" class="nav-link" :class="{ active: $route.path === '/ranking' }">排行榜</router-link>
          <router-link to="/products" class="nav-link" :class="{ active: $route.path === '/products' }">套餐价格</router-link>
          <router-link to="/trial" class="nav-link highlight" :class="{ active: $route.path === '/trial' }">免费体验</router-link>
        </nav>

        <div class="header-actions">
          <template v-if="store.isLoggedIn">
            <router-link to="/member/courses" class="member-btn">
              <el-icon><User /></el-icon>
              <span>{{ store.userInfo?.name || '会员中心' }}</span>
            </router-link>
            <router-link v-if="store.isAdmin || store.isCoach" to="/admin/dashboard" class="admin-link-btn">
              <el-icon><Setting /></el-icon>
              <span>后台管理</span>
            </router-link>
            <el-button text class="logout-btn" @click="handleLogout">退出</el-button>
          </template>
          <template v-else>
            <el-button class="login-btn" @click="$router.push('/login')">登录</el-button>
            <el-button class="register-btn" @click="$router.push('/register')">注册</el-button>
            <el-button type="primary" class="trial-btn-nav" @click="$router.push('/trial')">免费体验课</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="front-main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="front-footer">
      <div class="footer-inner">
        <div class="footer-grid">
          <div class="footer-brand">
            <div class="footer-logo">
              <svg class="rope-icon" viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="20" cy="12" r="4" fill="#ffffff"/>
                <path d="M12 16 C12 16 14 28 20 28 C26 28 28 16 28 16" stroke="#ffffff" stroke-width="2" fill="none" stroke-linecap="round"/>
                <line x1="10" y1="16" x2="10" y2="34" stroke="#ffffff" stroke-width="2" stroke-linecap="round"/>
                <line x1="30" y1="16" x2="30" y2="34" stroke="#ffffff" stroke-width="2" stroke-linecap="round"/>
                <path d="M10 16 C10 16 20 22 30 16" stroke="#ffffff" stroke-width="2" fill="none" stroke-linecap="round"/>
              </svg>
              <span>YD Stadium</span>
            </div>
            <p>专业跳绳运动馆，致力于为每一位学员提供最优质的运动训练体验。</p>
          </div>
          <div class="footer-links">
            <h4>快速导航</h4>
            <router-link to="/">首页</router-link>
            <router-link to="/courses">课程中心</router-link>
            <router-link to="/coaches">教练团队</router-link>
            <router-link to="/trial">免费体验</router-link>
          </div>
          <div class="footer-links">
            <h4>更多信息</h4>
            <router-link to="/venues">场地展示</router-link>
            <router-link to="/events">赛事活动</router-link>
            <router-link to="/about">关于我们</router-link>
          </div>
          <div class="footer-contact">
            <h4>联系我们</h4>
            <p><el-icon><Phone /></el-icon> 400-888-9999</p>
            <p><el-icon><Message /></el-icon> contact@ydstadium.com</p>
            <p><el-icon><Location /></el-icon> 北京市朝阳区体育中心</p>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; {{ new Date().getFullYear() }} YD Stadium 跳绳运动馆. All rights reserved.</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores'
import { ElMessageBox } from 'element-plus'
import { User, Phone, Message, Location, Setting } from '@element-plus/icons-vue'

const router = useRouter()
const store = useAppStore()
const isScrolled = ref(false)

const onScroll = () => {
  isScrolled.value = window.scrollY > 50
}

onMounted(() => {
  window.addEventListener('scroll', onScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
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

.front-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.front-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid transparent;
  transition: all 0.3s ease;

  &.scrolled {
    background: rgba(255, 255, 255, 0.98);
    border-bottom: 1px solid $border-color;
    box-shadow: 0 2px 20px rgba(0, 0, 0, 0.06);
  }
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 68px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  flex-shrink: 0;
}

.rope-icon {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: $accent;
  letter-spacing: 2px;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  padding: 8px 16px;
  font-size: 15px;
  color: $text-secondary;
  text-decoration: none;
  border-radius: $radius-sm;
  transition: $transition;
  font-weight: 500;

  &:hover {
    color: $accent;
    background: $accent-light;
  }

  &.active {
    color: $accent;
    font-weight: 600;
  }

  &.highlight {
    color: $warning;
    font-weight: 600;
  }

  &.highlight:hover {
    background: #fff3e0;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.login-btn {
  border-color: $accent;
  color: $accent;

  &:hover {
    background: $accent-light;
    border-color: $accent-hover;
    color: $accent-hover;
  }
}

.register-btn {
  border-color: $success;
  color: $success;

  &:hover {
    background: #e8f5e9;
    border-color: #1e8449;
    color: #1e8449;
  }
}

.trial-btn-nav {
  background: linear-gradient(135deg, $warning, #e67e22);
  border: none;

  &:hover {
    background: linear-gradient(135deg, #e67e22, $warning);
  }
}

.member-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 20px;
  background: $accent-light;
  color: $accent;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: $transition;

  &:hover {
    background: #d0e8f8;
  }
}

.admin-link-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 20px;
  background: linear-gradient(135deg, $accent, $accent-hover);
  color: #ffffff;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: $transition;

  &:hover {
    background: linear-gradient(135deg, $accent-hover, #1a6daa);
  }
}

.logout-btn {
  color: $text-muted;
  font-size: 13px;

  &:hover {
    color: $danger;
  }
}

.front-main {
  flex: 1;
  margin-top: 68px;
}

.front-footer {
  background: linear-gradient(135deg, #1a2a3a 0%, #0d1b2a 100%);
  color: #b0c0d0;
  padding: 60px 0 0;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.footer-grid {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1.5fr;
  gap: 40px;
}

.footer-brand {
  .footer-logo {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 16px;

    .rope-icon {
      width: 28px;
      height: 28px;
    }

    span {
      font-size: 18px;
      font-weight: 700;
      color: #ffffff;
      letter-spacing: 2px;
    }
  }

  p {
    font-size: 14px;
    line-height: 1.8;
    color: #8899aa;
  }
}

.footer-links {
  h4 {
    color: #ffffff;
    font-size: 16px;
    margin-bottom: 16px;
    font-weight: 600;
  }

  a {
    display: block;
    color: #8899aa;
    text-decoration: none;
    font-size: 14px;
    padding: 6px 0;
    transition: color 0.2s;

    &:hover {
      color: $accent;
    }
  }
}

.footer-contact {
  h4 {
    color: #ffffff;
    font-size: 16px;
    margin-bottom: 16px;
    font-weight: 600;
  }

  p {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #8899aa;
    margin-bottom: 10px;
  }
}

.footer-bottom {
  margin-top: 40px;
  padding: 20px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  text-align: center;

  p {
    font-size: 13px;
    color: #667788;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .main-nav {
    display: none;
  }

  .footer-grid {
    grid-template-columns: 1fr 1fr;
  }

  .header-inner {
    gap: 16px;
  }
}
</style>
