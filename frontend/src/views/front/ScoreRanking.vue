<template>
  <div class="ranking-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1><el-icon><Medal /></el-icon> 成绩排行榜</h1>
        <p>拼搏争先，创造佳绩</p>
      </div>
    </section>

    <div class="ranking-container">
      <div class="type-filter">
        <el-radio-group v-model="activeType" @change="fetchScores" size="large">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button v-for="t in types" :key="t" :label="t">{{ t }}</el-radio-button>
        </el-radio-group>
      </div>

      <div class="podium" v-if="scores.length >= 3">
        <div class="podium-item second">
          <div class="podium-avatar">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <span class="podium-name">{{ scores[1]?.memberName || '—' }}</span>
          <span class="podium-score">{{ scores[1]?.score || 0 }}分</span>
          <div class="podium-bar silver">🥈</div>
        </div>
        <div class="podium-item first">
          <div class="podium-avatar gold">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <span class="podium-name">{{ scores[0]?.memberName || '—' }}</span>
          <span class="podium-score">{{ scores[0]?.score || 0 }}分</span>
          <div class="podium-bar gold-bar">🥇</div>
        </div>
        <div class="podium-item third">
          <div class="podium-avatar">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <span class="podium-name">{{ scores[2]?.memberName || '—' }}</span>
          <span class="podium-score">{{ scores[2]?.score || 0 }}分</span>
          <div class="podium-bar bronze">🥉</div>
        </div>
      </div>

      <div class="rank-list" v-loading="loading">
        <div class="rank-item" v-for="(item, idx) in scores" :key="item.id">
          <div class="rank-num" :class="getRankClass(idx)">{{ idx + 1 }}</div>
          <div class="rank-info">
            <span class="rank-name">{{ item.memberName || '匿名学员' }}</span>
            <span class="rank-course">{{ item.courseName || '—' }}</span>
          </div>
          <div class="rank-score">
            <span class="score-val">{{ item.score || 0 }}</span>
            <span class="score-unit">分</span>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && scores.length === 0">
        <el-empty description="暂无成绩记录" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { scoreApi } from '@/api'
import { Medal, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const scores = ref<any[]>([])
const activeType = ref('')
const types = ref<string[]>([])

const getRankClass = (idx: number) => {
  if (idx === 0) return 'rank-1'
  if (idx === 1) return 'rank-2'
  if (idx === 2) return 'rank-3'
  return ''
}

const fetchTypes = async () => {
  try {
    const res: any = await scoreApi.getTypes()
    types.value = res?.data || res || []
  } catch (err) { /* ignore */ }
}

const fetchScores = async () => {
  loading.value = true
  try {
    const params: any = { page: 1, pageSize: 50 }
    if (activeType.value) params.scoreType = activeType.value
    const res: any = await scoreApi.getPage(params)
    scores.value = res?.data?.records || res?.records || res?.data || []
  } catch (err) {
    console.error('获取成绩排行榜失败:', err)
    ElMessage.warning('获取排行榜失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchTypes()
  fetchScores()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.ranking-page { min-height: 100vh; background: #f5f7fa; }

.page-hero { position: relative; padding: 60px 24px; overflow: hidden; }
.page-hero-bg { position: absolute; inset: 0; background: linear-gradient(135deg, #1a2a3a 0%, #0d1b2a 100%); }
.page-hero-content { position: relative; z-index: 1; max-width: 1200px; margin: 0 auto; text-align: center;
  h1 { font-size: 36px; font-weight: 700; color: #ffffff; margin-bottom: 12px; display: flex; align-items: center; justify-content: center; gap: 10px; }
  p { font-size: 16px; color: #8899aa; }
}

.ranking-container { max-width: 700px; margin: -20px auto 0; padding: 0 24px 60px; position: relative; z-index: 1; }

.type-filter {
  display: flex;
  justify-content: center;
  margin-bottom: 28px;

  :deep(.el-radio-group) {
    background: #fff;
    border-radius: 12px;
    padding: 6px;
    box-shadow: 0 4px 16px rgba(#f39c12, 0.15);

    .el-radio-button {
      --el-radio-button-checked-bg-color: linear-gradient(135deg, #f39c12, #e67e22);
      --el-radio-button-border-color: transparent;
    }

    .el-radio-button__inner {
      border: none;
      border-radius: 8px;
      padding: 10px 22px;
      font-size: 14px;
      font-weight: 500;
      color: #666;
      background: transparent;
      transition: all 0.3s;
      margin: 0 2px;

      &:hover {
        color: #f39c12;
        background: rgba(#f39c12, 0.06);
      }
    }

    .el-radio-button__original-radio:checked + .el-radio-button__inner {
      background: linear-gradient(135deg, #f39c12, #e67e22);
      color: #fff;
      font-weight: 600;
      box-shadow: 0 2px 8px rgba(#f39c12, 0.35);
    }
  }
}

.podium { display: flex; align-items: flex-end; justify-content: center; gap: 20px; margin-bottom: 30px; }

.podium-item { text-align: center; width: 150px; }
.podium-item.first .podium-avatar { width: 72px; height: 72px; }
.podium-avatar {
  width: 56px; height: 56px; border-radius: 50%; background: #e8eef5;
  display: flex; align-items: center; justify-content: center; margin: 0 auto 10px;
  &.gold { background: linear-gradient(135deg, #ffd700, #ffaa00); color: #fff; }
}
.podium-name { font-size: 14px; font-weight: 600; display: block; }
.podium-score { font-size: 20px; font-weight: 700; color: $accent; display: block; margin-top: 4px; }
.podium-bar { padding: 20px 0; font-size: 28px; border-radius: 8px 8px 0 0; margin-top: 8px;
  &.silver { background: #e0e0e0; padding: 50px 0; }
  &.gold-bar { background: linear-gradient(180deg, #ffd700, #ffaa00); padding: 70px 0; }
  &.bronze { background: #cd7f32; padding: 35px 0; }
}

.rank-list { background: $bg-secondary; border-radius: $radius-lg; overflow: hidden; box-shadow: $shadow; }
.rank-item { display: flex; align-items: center; gap: 16px; padding: 16px 24px; border-bottom: 1px solid $border-color;
  &:last-child { border: none; }
  &:hover { background: $bg-hover; }
}
.rank-num { width: 32px; height: 32px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 600; background: #e0e0e0; color: #666;
  &.rank-1 { background: #ffd700; color: #fff; }
  &.rank-2 { background: #c0c0c0; color: #fff; }
  &.rank-3 { background: #cd7f32; color: #fff; }
}
.rank-info { flex: 1; display: flex; flex-direction: column;
  .rank-name { font-size: 15px; font-weight: 600; }
  .rank-course { font-size: 12px; color: $text-muted; }
}
.rank-score { text-align: right;
  .score-val { font-size: 22px; font-weight: 700; color: $accent; }
  .score-unit { font-size: 12px; color: $text-muted; margin-left: 2px; }
}
.empty-state { padding: 60px 0; }
</style>
