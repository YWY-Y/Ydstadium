<template>
  <div class="about-page">
    <section class="page-hero">
      <div class="page-hero-bg"></div>
      <div class="page-hero-content">
        <h1>关于我们</h1>
        <p>YD Stadium 跳绳运动馆</p>
      </div>
    </section>

    <div class="about-container">
      <div class="about-section">
        <div class="about-text">
          <h2>品牌故事</h2>
          <p>
            YD Stadium 跳绳运动馆成立于2020年，是专注于跳绳运动的专业训练机构。
            我们汇聚了国内顶尖的跳绳教练团队，引入国际先进的训练理念，
            致力于为每一位学员提供科学、系统、快乐的跳绳训练体验。
          </p>
          <p>
            从基础动作训练到竞技技巧提升，从儿童兴趣培养到成人健身塑形，
            我们拥有完善的课程体系和训练方法，帮助学员在跳绳运动中找到自信与快乐。
          </p>
        </div>
        <div class="about-visual">
          <div class="visual-card">
            <img src="/images/about/facility.svg" class="about-visual-img" />
          </div>
        </div>
      </div>

      <div class="values-grid">
        <div class="value-card" v-for="item in values" :key="item.title">
          <div class="value-icon" :style="{ background: item.bg }">
            <el-icon :size="24"><component :is="item.icon" /></el-icon>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </div>

      <div class="contact-section">
        <h2>联系我们</h2>
        <div class="contact-grid">
          <div class="contact-card">
            <div class="contact-icon">
              <el-icon :size="28"><Phone /></el-icon>
            </div>
            <h4>电话咨询</h4>
            <p>400-888-9999</p>
          </div>
          <div class="contact-card">
            <div class="contact-icon">
              <el-icon :size="28"><Message /></el-icon>
            </div>
            <h4>电子邮箱</h4>
            <p>contact@ydstadium.com</p>
          </div>
          <div class="contact-card">
            <div class="contact-icon">
              <el-icon :size="28"><Location /></el-icon>
            </div>
            <h4>场馆地址</h4>
            <p>北京市朝阳区体育中心</p>
          </div>
          <div class="contact-card">
            <div class="contact-icon">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <h4>营业时间</h4>
            <p>周一至周日 08:00-21:00</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Phone, Message, Location, Clock, Star, Medal, Guide, Reading } from '@element-plus/icons-vue'

const values = [
  {
    icon: Star,
    title: '专业至上',
    desc: '国家级教练团队，科学的训练体系，确保每位学员获得最专业的指导',
    bg: 'linear-gradient(135deg, #3a8fd4, #2d7bc0)'
  },
  {
    icon: Medal,
    title: '追求卓越',
    desc: '培养学员参加各级比赛，从基础到竞技，不断突破自我',
    bg: 'linear-gradient(135deg, #f39c12, #d68910)'
  },
  {
    icon: Guide,
    title: '因材施教',
    desc: '根据学员年龄、水平、目标定制个性化训练方案',
    bg: 'linear-gradient(135deg, #27ae60, #1e8449)'
  },
  {
    icon: Reading,
    title: '快乐运动',
    desc: '寓教于乐，在运动中收获健康、自信和友谊',
    bg: 'linear-gradient(135deg, #e74c3c, #cb4335)'
  }
]
</script>

<style lang="scss" scoped>
@use '@/styles/variables' as *;

.about-page {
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

  h1 {
    font-size: 36px;
    font-weight: 700;
    margin-bottom: 12px;
  }

  p {
    font-size: 16px;
    color: #8899aa;
  }
}

.about-container {
  max-width: 1000px;
  margin: -20px auto 0;
  padding: 0 24px 60px;
  position: relative;
  z-index: 1;
}

.about-section {
  display: flex;
  gap: 60px;
  align-items: center;
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 48px;
  margin-bottom: 40px;
  box-shadow: $shadow-light;
}

.about-text {
  flex: 1;

  h2 {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 20px;
  }

  p {
    font-size: 15px;
    color: $text-secondary;
    line-height: 1.8;
    margin-bottom: 16px;
  }
}

.about-visual {
  flex-shrink: 0;
  width: 200px;

  .visual-card svg {
    width: 100%;
    height: auto;
  }
}

.values-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 60px;
}

.value-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 28px 20px;
  text-align: center;
  box-shadow: $shadow-light;
  transition: $transition;

  &:hover {
    transform: translateY(-4px);
    box-shadow: $shadow;
  }

  .value-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 14px;
    color: #ffffff;
  }

  h3 {
    font-size: 16px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 8px;
  }

  p {
    font-size: 13px;
    color: $text-secondary;
    line-height: 1.6;
  }
}

.contact-section {
  h2 {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;
    text-align: center;
    margin-bottom: 30px;
  }
}

.contact-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.contact-card {
  background: $bg-secondary;
  border-radius: $radius-lg;
  padding: 28px 16px;
  text-align: center;
  box-shadow: $shadow-light;

  .contact-icon {
    width: 56px;
    height: 56px;
    border-radius: 50%;
    background: $accent-light;
    color: $accent;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 12px;
  }

  h4 {
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 6px;
  }

  p {
    font-size: 14px;
    color: $text-secondary;
  }
}

@media (max-width: 768px) {
  .about-section {
    flex-direction: column;
    padding: 28px;
  }

  .about-visual {
    width: 150px;
  }

  .values-grid,
  .contact-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
