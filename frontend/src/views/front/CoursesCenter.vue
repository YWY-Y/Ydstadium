<template>
  <div class="courses-center">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>课程中心</h1>
        <p>科学分级课程体系，满足不同阶段学员需求</p>
      </div>
    </section>

    <div class="courses-container">
      <div class="filter-bar">
        <div class="filter-tabs">
          <button
            v-for="tab in typeTabs"
            :key="tab.value"
            :class="{ active: filterType === tab.value }"
            @click="filterType = tab.value"
          >
            {{ tab.label }}
          </button>
        </div>
        <div class="filter-search">
          <el-input
            v-model="keyword"
            placeholder="搜索课程..."
            clearable
            :prefix-icon="Search"
            class="search-input"
          />
        </div>
      </div>

      <div class="courses-grid" v-loading="loading">
        <div
          class="course-card"
          v-for="item in filteredCourses"
          :key="item.id"
          @click="$router.push('/course/' + item.id)"
        >
          <div class="course-card-img" :style="{ background: getGradient(item.courseType) }">
            <img :src="getCourseImage(item.id)" class="course-img-el" @error="e => (e.target as HTMLImageElement).src='/images/course/course-default.svg'" />
          </div>
          <div class="course-card-body">
            <div class="course-tags">
              <span class="type-tag" :class="'type-' + item.courseType">{{ getTypeLabel(item.courseType) }}</span>
            </div>
            <h3>{{ item.name }}</h3>
            <p class="course-desc">{{ item.description || '专业跳绳训练课程，科学的教学体系' }}</p>
            <div class="course-info-row">
              <div class="info-item">
                <el-icon><Guide /></el-icon>
                <span>{{ item.coachName || '待定教练' }}</span>
              </div>
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>{{ item.maxStudents }}人/班</span>
              </div>
            </div>
            <div class="course-actions">
              <el-button type="primary" class="trial-btn" @click.stop="$router.push('/trial')">
                免费体验
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && filteredCourses.length === 0">
        <el-empty description="暂无匹配课程" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { courseApi } from '@/api'
import { Search, Guide, User, Reading, Notebook, Trophy, Star } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const courses = ref<any[]>([])
const filterType = ref('')
const keyword = ref('')

const typeTabs = [
  { value: '', label: '全部' },
  { value: '1', label: '基础课程' },
  { value: '2', label: '进阶课程' },
  { value: '3', label: '竞技课程' },
  { value: '4', label: '一对一私教' }
]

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
  const map: Record<number, any> = {
    1: Reading,
    2: Notebook,
    3: Trophy,
    4: Star
  }
  return map[type] || Reading
}

const getCourseImage = (id: number) => {
  return `/images/course/course-${(id % 6) + 1}.jpg`
}

const filteredCourses = computed(() => {
  let list = courses.value
  if (filterType.value) {
    list = list.filter(c => c.courseType == parseInt(filterType.value))
  }
  if (keyword.value) {
    const kw = keyword.value.toLowerCase()
    list = list.filter(c =>
      c.name.toLowerCase().includes(kw) ||
      (c.coachName && c.coachName.toLowerCase().includes(kw)) ||
      (c.description && c.description.toLowerCase().includes(kw))
    )
  }
  return list
})

const fetchCourses = async () => {
  loading.value = true
  try {
    const res: any = await courseApi.getPage({ page: 1, pageSize: 100 })
    courses.value = res?.data?.records || res?.records || res?.data || []
  } catch (err) {
    console.error('获取课程列表失败:', err)
    ElMessage.warning('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCourses()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.courses-center {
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

.courses-container {
  max-width: 1200px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  position: relative;
  z-index: 1;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
  background: $bg-secondary;
  padding: 16px 24px;
  border-radius: $radius-lg;
  box-shadow: $shadow-light;
}

.filter-tabs {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;

  button {
    padding: 8px 20px;
    border: none;
    border-radius: $radius;
    background: transparent;
    color: $text-secondary;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: $transition;

    &:hover {
      background: $accent-light;
      color: $accent;
    }

    &.active {
      background: $accent;
      color: #ffffff;
    }
  }
}

.filter-search {
  width: 240px;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.course-card {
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

.course-card-img {
  height: 140px;
  position: relative;
  overflow: hidden;

  .course-img-el {
    width: 100%;
    height: 100%;
    object-fit: cover;
    opacity: 0.7;
  }
}

.course-card-body {
  padding: 20px;
}

.course-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.type-tag {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 10px;
  font-weight: 600;
  letter-spacing: 1px;

  &.type-1 { background: #e8e0f8; color: #764ba2; }
  &.type-2 { background: #fce4ec; color: #e91e63; }
  &.type-3 { background: #e0f7fa; color: #00acc1; }
  &.type-4 { background: #fff8e1; color: #ff8f00; }
}

.course-card-body h3 {
  font-size: 18px;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 8px;
}

.course-desc {
  font-size: 14px;
  color: $text-secondary;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.course-info-row {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: $text-muted;
}

.course-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.trial-btn {
  background: linear-gradient(135deg, $warning, #e67e22);
  border: none;

  &:hover {
    background: linear-gradient(135deg, #e67e22, $warning);
  }
}

.empty-state {
  padding: 80px 0;
}

@media (max-width: 768px) {
  .courses-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .filter-bar {
    flex-direction: column;
  }

  .filter-search {
    width: 100%;
  }
}
</style>
