<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">
        <el-icon class="title-icon"><Guide /></el-icon>
        教练课程汇总
      </div>
    </div>

    <div class="search-bar" style="margin-bottom: 24px;">
      <el-select v-model="selectedCoachId" placeholder="请选择教练" style="width: 300px;" @change="loadSummary">
        <el-option v-for="coach in coaches" :key="coach.id" :label="coach.name" :value="coach.id" />
      </el-select>
      <el-button type="primary" @click="loadSummary" :loading="loading"><el-icon><Search /></el-icon> 一键查询</el-button>
    </div>

    <div v-if="summary" class="summary-content">
      <div class="stat-cards">
        <div class="stat-card">
          <div class="stat-label">教练姓名</div>
          <div class="stat-value">{{ summary.coachName }}</div>
          <el-icon class="stat-icon"><User /></el-icon>
        </div>
        <div class="stat-card">
          <div class="stat-label">联系电话</div>
          <div class="stat-value">{{ summary.phone }}</div>
          <el-icon class="stat-icon"><Phone /></el-icon>
        </div>
        <div class="stat-card">
          <div class="stat-label">总课程数</div>
          <div class="stat-value">{{ summary.totalCourses }}</div>
          <el-icon class="stat-icon"><Reading /></el-icon>
        </div>
        <div class="stat-card">
          <div class="stat-label">总预约人次</div>
          <div class="stat-value">{{ totalBookings }}</div>
          <el-icon class="stat-icon"><Calendar /></el-icon>
        </div>
      </div>

      <div class="courses-section">
        <h3 class="section-title">课程详情</h3>
        <el-collapse v-model="activeCourses" accordion>
          <el-collapse-item v-for="course in summary.courses" :key="course.courseId" :name="course.courseId">
            <template #title>
              <div class="course-header">
                <span class="course-name">{{ course.courseName }}</span>
                <el-tag :type="courseTypeMap[course.courseType]?.type || 'info'">{{ courseTypeMap[course.courseType]?.label || '-' }}</el-tag>
                <span class="booking-count">预约人数: {{ course.totalBookings }}</span>
              </div>
            </template>
            <div class="members-list">
              <h4 class="members-title">参与会员</h4>
              <el-table :data="course.members" stripe style="width: 100%">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="姓名" width="150" />
                <el-table-column prop="phone" label="手机号" />
              </el-table>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>

    <el-empty v-else-if="!loading && selectedCoachId" description="暂无数据" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { coachSummaryApi } from '@/api'
import { Guide, User, Phone, Reading, Calendar, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const coaches = ref<any[]>([])
const selectedCoachId = ref<number | null>(null)
const summary = ref<any>(null)
const activeCourses = ref<any[]>([])

const courseTypeMap: Record<number, { label: string; type: string }> = {
  1: { label: '基础', type: 'success' },
  2: { label: '进阶', type: 'warning' },
  3: { label: '竞技', type: 'danger' }
}

const totalBookings = computed(() => {
  if (!summary.value?.courses) return 0
  return summary.value.courses.reduce((sum: number, c: any) => sum + c.totalBookings, 0)
})

const loadCoaches = async () => {
  try {
    const res = await coachSummaryApi.getCoaches()
    coaches.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const loadSummary = async () => {
  if (!selectedCoachId.value) {
    ElMessage.warning('请先选择教练')
    return
  }
  loading.value = true
  summary.value = null
  try {
    const res = await coachSummaryApi.getSummary(selectedCoachId.value)
    summary.value = res.data
    if (summary.value?.courses?.length > 0) {
      activeCourses.value = [summary.value.courses[0].courseId]
    }
    ElMessage.success('查询成功')
  } catch (e) {
    console.error(e)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCoaches()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.summary-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.courses-section {
  margin-top: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 3px solid $accent;
}

.course-header {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.course-name {
  font-size: 15px;
  font-weight: 600;
  color: $text-primary;
}

.booking-count {
  font-size: 13px;
  color: $text-secondary;
  margin-left: auto;
}

.members-list {
  padding: 8px 0;
}

.members-title {
  font-size: 14px;
  font-weight: 600;
  color: $text-secondary;
  margin: 0 0 12px 0;
}

:deep(.el-collapse) {
  border: 1px solid $border-color;
  border-radius: $radius;
}

:deep(.el-collapse-item__header) {
  background: $bg-card;
  padding: 0 16px;
  height: 52px;
}

:deep(.el-collapse-item__wrap) {
  background: $bg-card;
}

:deep(.el-collapse-item__content) {
  padding: 16px;
}
</style>
