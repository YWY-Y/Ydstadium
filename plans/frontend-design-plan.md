# 跃动运动馆前端设计方案

## 🎨 视觉设计规范

### 🔵 蓝色主题配色方案
| 色值 | 用途 | 说明 |
|------|------|------|
| `#165DFF` | 主色 | 品牌主色调、按钮、重要操作 |
| `#4080FF` | 悬停色 | 鼠标悬停状态 |
| `#0E42D2` | 按下色 | 点击激活状态 |
| `#E8F3FF` | 浅色背景 | 选中状态、高亮背景 |
| `#F2F3F5` | 页面背景 | 页面默认背景色 |
| `#FFFFFF` | 卡片背景 | 容器、卡片背景 |
| `#1D2129` | 一级文本 | 标题、主要内容 |
| `#4E5969` | 二级文本 | 正文、描述文字 |
| `#86909C` | 辅助文本 | 提示、次要信息 |

### ✨ 设计风格
- **简约现代风**：大面积留白、清晰的视觉层级
- **运动感元素**：使用平滑曲线、渐变、轻微动效体现运动活力
- **跳绳主题装饰**：登录页加入跳绳线性插画、波浪背景元素
- **卡片式布局**：所有模块采用卡片容器，圆角 `8px`，柔和阴影
- **字体规范**：系统默认无衬线字体，行高 `1.5`，字重清晰分层

---

## 📁 前端项目架构

```
frontend/
├── public/
│   └── favicon.ico
├── src/
│   ├── api/                # 接口层
│   │   ├── request.ts      # Axios 封装
│   │   ├── member.ts
│   │   ├── venue.ts
│   │   ├── course.ts
│   │   ├── booking.ts
│   │   ├── payment.ts
│   │   ├── attendance.ts
│   │   ├── coach.ts
│   │   ├── equipment.ts
│   │   ├── competition.ts
│   │   ├── notice.ts
│   │   └── score.ts
│   ├── components/         # 公共组件
│   │   └── PageContainer.vue
│   ├── layouts/            # 布局组件
│   │   ├── LoginLayout.vue
│   │   └── AdminLayout.vue
│   ├── views/              # 业务页面
│   │   ├── login/
│   │   ├── dashboard/
│   │   ├── member/
│   │   ├── venue/
│   │   ├── course/
│   │   ├── booking/
│   │   ├── payment/
│   │   ├── attendance/
│   │   ├── coach/
│   │   ├── equipment/
│   │   ├── competition/
│   │   ├── notice/
│   │   └── score/
│   ├── router/
│   │   └── index.ts
│   ├── store/
│   │   └── user.ts
│   ├── styles/
│   │   ├── variables.scss
│   │   └── global.scss
│   ├── utils/
│   │   └── auth.ts
│   ├── App.vue
│   └── main.ts
├── .env.development
├── .env.production
├── vite.config.ts
├── tsconfig.json
└── package.json
```

---

## ⚙️ 技术配置清单

### package.json 依赖
```json
{
  "dependencies": {
    "vue": "^3.4.21",
    "vue-router": "^4.3.0",
    "pinia": "^2.1.7",
    "element-plus": "^2.6.3",
    "@element-plus/icons-vue": "^2.3.1",
    "axios": "^1.6.8"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.4",
    "sass": "^1.72.0",
    "typescript": "^5.4.3",
    "vite": "^5.2.7",
    "vue-tsc": "^2.0.7"
  }
}
```

### Vite 配置要点
- 配置端口 `5173`
- 配置代理转发 `/api` 到后端 `http://localhost:8000`
- 配置路径别名 `@` 指向 `src` 目录
- Element Plus 按需自动导入

---

## 🔐 认证流程设计

1.  登录页面输入账号密码，调用 `/api/login` 接口
2.  后端返回 `token`，保存到 `localStorage`
3.  Axios 请求拦截器自动在 Header 添加 `Authorization: Bearer ${token}`
4.  响应拦截器统一处理 `401` 未授权状态，自动跳转登录页
5.  路由守卫校验登录状态，未登录路由拦截

---

## 📄 页面开发顺序

✅ **第一阶段（基础框架）**
- 项目初始化与环境配置
- Element Plus 主题定制
- 请求封装与路由配置
- 登录页实现

✅ **第二阶段（后台布局）**
- 侧边栏导航菜单
- 顶部用户信息栏
- 面包屑导航
- 页容器通用组件

✅ **第三阶段（核心业务）**
1.  仪表盘首页
2.  会员管理模块
3.  场馆管理模块
4.  课程管理模块
5.  预约管理模块
6.  缴费管理模块

✅ **第四阶段（完善功能）**
- 其余业务模块
- 权限控制
- 异常页与加载状态
- 响应式适配

---

> 本方案符合现代化后台管理系统设计标准，蓝色主题适配运动场馆调性，架构清晰可扩展，后续可按此计划逐步实现代码开发。
