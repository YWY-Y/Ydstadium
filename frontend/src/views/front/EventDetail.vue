<template>
  <div class="event-detail-page" v-loading="loading">
    <template v-if="event">
      <section class="event-hero">
        <div class="event-hero-bg">
          <img :src="`/images/event/event-${(event.id % 3) + 1}.jpg`" class="hero-bg-img" @error="e => (e.target as HTMLElement).style.display='none'" />
        </div>
        <div class="event-hero-content">
          <h1>{{ event.name }}</h1>
          <p>{{ event.description || '精彩赛事，敬请期待' }}</p>
        </div>
      </section>

      <div class="event-detail-container">
        <div class="detail-main">
          <div class="detail-card">
            <h3><el-icon><Notebook /></el-icon> 赛事介绍</h3>
            <p>{{ event.description || 'YD Stadium 定期举办各类跳绳赛事，为学员提供展示和竞技的平台。欢迎各位学员踊跃参加！' }}</p>
          </div>

          <div class="detail-card">
            <h3><el-icon><Location /></el-icon> 赛事信息</h3>
            <div class="event-info-grid">
              <div class="event-info-item">
                <span class="e-label">开始时间</span>
                <span class="e-value">{{ formatDate(event.startTime) }}</span>
              </div>
              <div class="event-info-item">
                <span class="e-label">结束时间</span>
                <span class="e-value">{{ formatDate(event.endTime) }}</span>
              </div>
              <div class="event-info-item">
                <span class="e-label">场地</span>
                <span class="e-value">{{ event.venueName || '—' }}</span>
              </div>
              <div class="event-info-item">
                <span class="e-label">上限人数</span>
                <span class="e-value">{{ event.maxParticipants }}人</span>
              </div>
              <div class="event-info-item">
                <span class="e-label">状态</span>
                <span class="e-value" :class="event.status === 1 ? 'text-success' : 'text-danger'">
                  {{ event.status === 1 ? '进行中' : '已结束' }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-sidebar">
          <div class="sidebar-card">
            <h4>赛事概览</h4>
            <div class="info-row"><span class="info-label">比赛时间</span><span class="info-value">{{ formatDate(event.startTime) }}</span></div>
            <div class="info-row"><span class="info-label">场地</span><span class="info-value">{{ event.venueName || '—' }}</span></div>
            <div class="info-row"><span class="info-label">人数限额</span><span class="info-value">{{ event.maxParticipants }}人</span></div>
            <div class="info-row"><span class="info-label">状态</span>
              <span class="info-value" :class="event.status === 1 ? 'text-success' : 'text-danger'">
                {{ event.status === 1 ? '进行中' : '已结束' }}
              </span>
            </div>
          </div>

          <div class="sidebar-cta">
            <template v-if="!store.isLoggedIn">
              <el-button type="primary" size="large" class="reg-btn" @click="$router.push('/login')">登录后报名</el-button>
            </template>
            <template v-else>
              <el-button type="primary" size="large" class="reg-btn" :loading="registering" @click="handleRegister">
                我要报名 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </template>
          </div>
        </div>
      </div>
    </template>

    <div class="empty-state" v-if="!loading && !event">
      <el-empty description="赛事信息不存在" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { competitionApi, competitionRegApi } from '@/api'
import { useAppStore } from '@/stores'
import { Notebook, Location, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const store = useAppStore()
const loading = ref(false)
const event = ref<any>(null)
const registering = ref(false)

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const fetchEventDetail = async () => {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    const res: any = await competitionApi.getById(id)
    event.value = res?.data || res || null
  } catch (err) {
    console.error('获取赛事详情失败:', err)
    ElMessage.warning('获取赛事详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchEventDetail()
})

const handleRegister = async () => {
  if (!store.isLoggedIn) { ElMessage.warning('请先登录'); $router.push('/login'); return }
  registering.value = true
  try {
    await competitionRegApi.register({ competitionId: event.value.id, memberId: store.userInfo.id })
    ElMessage.success('报名成功！')
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.message || '报名失败，请稍后重试')
  } finally { registering.value = false }
}
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.event-detail-page { min-height: 100vh; background: #f5f7fa; }

.event-hero { position: relative; padding: 60px 24px; }
.event-hero-bg { position: absolute; inset: 0; background: #1a1a2e; overflow: hidden;
  .hero-bg-img { width: 100%; height: 100%; object-fit: cover; opacity: 0.55; }
  &::after { content: ''; position: absolute; inset: 0; background: rgba(0,0,0,0.3); }
}
.event-hero-content { position: relative; z-index: 1; max-width: 1000px; margin: 0 auto; text-align: center; color: #fff;
  h1 { font-size: 36px; font-weight: 700; margin-bottom: 12px; }
  p { font-size: 16px; opacity: 0.85; }
}

.event-detail-container { max-width: 1000px; margin: -20px auto 0; padding: 0 24px 60px; display: flex; gap: 30px; position: relative; z-index: 1; }
.detail-main { flex: 1; min-width: 0; }

.detail-card { background: $bg-secondary; border-radius: $radius; padding: 24px; margin-bottom: 16px; box-shadow: $shadow-light;
  h3 { font-size: 18px; font-weight: 600; color: $text-primary; margin-bottom: 16px; display: flex; align-items: center; gap: 8px; }
  p { font-size: 15px; color: $text-secondary; line-height: 1.8; }
}

.event-info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.event-info-item { padding: 14px; background: $bg-hover; border-radius: 6px;
  .e-label { display: block; font-size: 12px; color: $text-muted; margin-bottom: 6px; }
  .e-value { font-size: 15px; font-weight: 600; color: $text-primary; }
  .text-success { color: $success; }
  .text-danger { color: $danger; }
}

.detail-sidebar { width: 280px; flex-shrink: 0; }
.sidebar-card { background: $bg-secondary; border-radius: $radius; padding: 24px; box-shadow: $shadow-light; margin-bottom: 16px;
  h4 { font-size: 16px; font-weight: 600; color: $text-primary; margin-bottom: 16px; }
}
.info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid $border-color; font-size: 14px;
  &:last-child { border: none; }
  .info-label { color: $text-muted; }
  .info-value { color: $text-primary; font-weight: 500; }
  .text-success { color: $success; }
  .text-danger { color: $danger; }
}
.sidebar-cta {
  display: flex; flex-direction: column; gap: 10px;
  .trial-btn { width: 100%; background: linear-gradient(135deg, $warning, #e67e22); border: none; font-size: 15px; font-weight: 600; }
  .reg-btn { width: 100%; background: linear-gradient(135deg, $accent, $accent-hover); border: none; font-size: 15px; font-weight: 600; }
}
.empty-state { padding: 100px 0; }
</style>
