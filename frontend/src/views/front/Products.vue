<template>
  <div class="products-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>套餐产品</h1>
        <p>选择最适合您的训练方案</p>
      </div>
    </section>

    <div class="products-container">
      <div class="type-tabs">
        <button
          class="type-tab"
          :class="{ active: activeType === 'all' }"
          @click="activeType = 'all'"
        >全部</button>
        <button
          class="type-tab"
          :class="{ active: activeType === 'card' }"
          @click="activeType = 'card'"
        >次卡</button>
        <button
          class="type-tab"
          :class="{ active: activeType === 'package' }"
          @click="activeType = 'package'"
        >训练包</button>
        <button
          class="type-tab"
          :class="{ active: activeType === 'private' }"
          @click="activeType = 'private'"
        >私教课</button>
      </div>

      <div class="products-grid" v-loading="loading">
        <div
          class="product-card"
          v-for="item in filteredProducts"
          :key="item.id"
          :class="{ featured: item.type === 'package' }"
        >
          <div class="product-badge" v-if="item.type === 'package'">
            <el-icon><Star /></el-icon> 热门推荐
          </div>
          <div class="product-header">
            <h3>{{ item.name }}</h3>
            <p class="product-desc">{{ item.description || '优质训练方案' }}</p>
          </div>
          <div class="product-price">
            <span class="price-symbol">¥</span>
            <span class="price-num">{{ item.price }}</span>
          </div>
          <div class="product-features">
            <div class="feature-row">
              <el-icon><Timer /></el-icon>
              <span>总课时：<strong>{{ item.totalHours }}节</strong></span>
            </div>
            <div class="feature-row">
              <el-icon><Calendar /></el-icon>
              <span>有效期：<strong>{{ item.validityDays }}天</strong></span>
            </div>
            <div class="feature-row">
              <el-icon><Box /></el-icon>
              <span>类型：<strong>{{ getTypeLabel(item.type) }}</strong></span>
            </div>
          </div>
          <div class="product-action">
            <el-button
              :type="item.type === 'package' ? 'primary' : 'default'"
              size="large"
              class="buy-btn"
              @click="$router.push('/trial')"
            >
              {{ item.type === 'private' ? '立即咨询' : '立即购买' }}
            </el-button>
          </div>
        </div>
      </div>

      <div class="empty-state" v-if="!loading && filteredProducts.length === 0">
        <el-empty description="暂无可用套餐" />
      </div>
    </div>

    <section class="faq-section">
      <div class="section-header">
        <h2>常见问题</h2>
        <p>关于套餐产品的更多信息</p>
      </div>
      <div class="faq-grid">
        <div class="faq-item">
          <h4><el-icon><QuestionFilled /></el-icon> 如何购买套餐？</h4>
          <p>您可以通过联系客服或到店咨询购买，也可在线预约后到店办理。</p>
        </div>
        <div class="faq-item">
          <h4><el-icon><QuestionFilled /></el-icon> 套餐可以退款吗？</h4>
          <p>未使用的套餐可在有效期内申请退款，已消课时部分按比例计算。</p>
        </div>
        <div class="faq-item">
          <h4><el-icon><QuestionFilled /></el-icon> 次卡和训练包有什么区别？</h4>
          <p>次卡按次数计算，适合灵活安排；训练包有固定训练计划，适合系统提升。</p>
        </div>
        <div class="faq-item">
          <h4><el-icon><QuestionFilled /></el-icon> 私教课如何预约？</h4>
          <p>私教课为一对一指导，购买后可联系教练协调时间进行排课。</p>
        </div>
      </div>
    </section>

    <section class="cta-section">
      <div class="cta-banner">
        <h2>还没找到合适的课程？</h2>
        <p>先来体验一节免费课，感受专业跳绳训练的魅力！</p>
        <el-button type="warning" size="large" @click="$router.push('/trial')">
          免费预约体验 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { productApi } from '@/api'
import { Star, Timer, Calendar, Box, QuestionFilled, ArrowRight } from '@element-plus/icons-vue'

const loading = ref(false)
const products = ref<any[]>([])
const activeType = ref('all')

const filteredProducts = computed(() => {
  if (activeType.value === 'all') return products.value
  return products.value.filter(p => p.type === activeType.value)
})

const getTypeLabel = (type: string) => {
  const map: Record<string, string> = { card: '次卡', package: '训练包', private: '私教课' }
  return map[type] || type
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const res: any = await productApi.getList()
    products.value = res?.data || res || []
  } catch (err) {
    console.error('获取套餐产品失败:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.products-page {
  min-height: 100vh;
}

.page-hero {
  position: relative;
  padding: 80px 24px 60px;
  text-align: center;
  overflow: hidden;
}

.page-hero-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #0d1b2a 0%, #1a2a3a 100%);
  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: radial-gradient(ellipse at center, rgba(58, 143, 212, 0.1) 0%, transparent 70%);
  }
}

.page-hero-content {
  position: relative;
  z-index: 1;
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

.products-container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 24px 60px;
}

.type-tabs {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 40px;
  margin-top: -20px;
  position: relative;
  z-index: 2;
}

.type-tab {
  padding: 10px 28px;
  border: 1px solid $border-color;
  border-radius: 24px;
  background: $bg-secondary;
  color: $text-secondary;
  font-size: 15px;
  cursor: pointer;
  transition: $transition;
  font-weight: 500;

  &:hover {
    border-color: $accent;
    color: $accent;
  }

  &.active {
    background: linear-gradient(135deg, $accent, $accent-hover);
    border-color: transparent;
    color: #ffffff;
  }
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
}

.product-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 32px 28px;
  box-shadow: $shadow-light;
  border: 1px solid $border-color;
  transition: $transition;
  position: relative;
  display: flex;
  flex-direction: column;

  &:hover {
    transform: translateY(-4px);
    box-shadow: $shadow;
  }

  &.featured {
    border-color: $accent;
    box-shadow: 0 4px 20px rgba(58, 143, 212, 0.12);
  }
}

.product-badge {
  position: absolute;
  top: -12px;
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(135deg, $warning, #e67e22);
  color: #ffffff;
  padding: 4px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

.product-header {
  text-align: center;
  margin-bottom: 20px;
  h3 {
    font-size: 20px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8px;
  }
  .product-desc {
    font-size: 14px;
    color: $text-muted;
  }
}

.product-price {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid $border-color;
}

.price-symbol {
  font-size: 20px;
  color: $accent;
  font-weight: 600;
}

.price-num {
  font-size: 42px;
  font-weight: 800;
  color: $accent;
  line-height: 1;
}

.product-features {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
  flex: 1;
}

.feature-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: $text-secondary;
  .el-icon {
    color: $success;
    font-size: 16px;
  }
  strong {
    color: $text-primary;
  }
}

.product-action {
  text-align: center;
}

.buy-btn {
  width: 100%;
  border-radius: $radius;
  font-size: 15px;
  font-weight: 600;

  .featured & {
    background: linear-gradient(135deg, $accent, $accent-hover);
    border: none;
    &:hover {
      background: linear-gradient(135deg, $accent-hover, #2570b0);
    }
  }
}

.empty-state {
  padding: 60px 0;
  text-align: center;
}

.faq-section {
  background: $bg-primary;
  padding: 80px 24px;
}

.section-header {
  text-align: center;
  margin-bottom: 48px;
  h2 {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 12px;
  }
  p {
    font-size: 16px;
    color: $text-muted;
  }
}

.faq-grid {
  max-width: 900px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.faq-item {
  background: $bg-secondary;
  border-radius: $radius;
  padding: 24px;
  border-left: 3px solid $accent;
  h4 {
    font-size: 16px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 8px;
    display: flex;
    align-items: center;
    gap: 8px;
    .el-icon { color: $accent; }
  }
  p {
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.7;
  }
}

.cta-section {
  padding: 80px 24px;
  max-width: 900px;
  margin: 0 auto;
}

.cta-banner {
  background: linear-gradient(135deg, #f39c12 0%, #e67e22 100%);
  border-radius: $radius-lg;
  padding: 48px;
  text-align: center;
  color: #ffffff;
  h2 {
    font-size: 28px;
    font-weight: 700;
    margin-bottom: 12px;
  }
  p {
    font-size: 16px;
    opacity: 0.9;
    margin-bottom: 24px;
  }
  .el-button {
    background: #ffffff;
    color: #f39c12;
    border: none;
    font-size: 16px;
    font-weight: 600;
    &:hover {
      background: #fef9e7;
      color: #e67e22;
    }
  }
}

@media (max-width: 768px) {
  .products-grid {
    grid-template-columns: 1fr;
  }
  .faq-grid {
    grid-template-columns: 1fr;
  }
  .type-tabs {
    flex-wrap: wrap;
  }
}
</style>