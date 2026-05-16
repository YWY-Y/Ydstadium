<template>
  <div class="notices-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>公告动态</h1>
        <p>训练通知、赛事结果，一手掌握</p>
      </div>
    </section>

    <div class="notices-container">
      <div class="notices-list" v-loading="loading">
        <div class="notice-item" v-for="item in notices" :key="item.id" @click="showDetail(item)">
          <div class="notice-date-box">
            <span class="day">{{ formatDay(item.createTime) }}</span>
            <span class="month">{{ formatMonth(item.createTime) }}</span>
          </div>
          <div class="notice-body">
            <h3>{{ item.title }}</h3>
            <p>{{ (item.content || '').slice(0, 150) }}{{ (item.content || '').length > 150 ? '...' : '' }}</p>
          </div>
          <el-icon class="notice-arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && notices.length === 0">
        <el-empty description="暂无公告" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="currentNotice?.title" width="600px">
      <div class="notice-detail-content" v-if="currentNotice">
        <div class="notice-detail-date">发布于 {{ formatFullDate(currentNotice.createTime) }}</div>
        <div class="notice-detail-body">{{ currentNotice.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { noticeApi } from '@/api'
import { ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const notices = ref<any[]>([])
const dialogVisible = ref(false)
const currentNotice = ref<any>(null)

const formatDay = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return String(d.getDate()).padStart(2, '0')
}

const formatMonth = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return (d.getMonth() + 1) + '月'
}

const formatFullDate = (dateStr: string) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const showDetail = (item: any) => {
  currentNotice.value = item
  dialogVisible.value = true
}

const fetchNotices = async () => {
  loading.value = true
  try {
    const res: any = await noticeApi.getPage({ page: 1, pageSize: 50 })
    notices.value = (res?.data?.records || res?.records || res?.data || [])
  } catch (err) {
    console.error('获取公告失败:', err)
    ElMessage.warning('获取公告列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchNotices()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.notices-page {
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
  color: #ffffff;

  h1 { font-size: 36px; font-weight: 700; margin-bottom: 12px; }
  p { font-size: 16px; color: #8899aa; }
}

.notices-container {
  max-width: 900px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  position: relative;
  z-index: 1;
}

.notices-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 20px;
  background: $bg-secondary;
  border-radius: $radius;
  padding: 20px 24px;
  box-shadow: $shadow-light;
  cursor: pointer;
  transition: $transition;

  &:hover {
    transform: translateX(4px);
    box-shadow: $shadow;
  }
}

.notice-date-box {
  width: 56px;
  height: 56px;
  background: $accent-light;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .day { font-size: 20px; font-weight: 700; color: $accent; line-height: 1; }
  .month { font-size: 11px; color: $accent; margin-top: 2px; }
}

.notice-body {
  flex: 1;
  min-width: 0;

  h3 { font-size: 16px; font-weight: 600; color: $text-primary; margin-bottom: 6px; }
  p { font-size: 14px; color: $text-secondary; line-height: 1.6; }
}

.notice-arrow {
  font-size: 18px;
  color: $text-muted;
  flex-shrink: 0;
}

.notice-detail-content {
  .notice-detail-date { font-size: 13px; color: $text-muted; margin-bottom: 16px; }
  .notice-detail-body { font-size: 15px; color: $text-secondary; line-height: 1.8; white-space: pre-wrap; }
}

.empty-state {
  padding: 80px 0;
}
</style>
