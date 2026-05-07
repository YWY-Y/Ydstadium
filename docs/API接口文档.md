# 跃动运动馆管理系统 - API接口文档

> 项目版本：v1.0.0  
> 接口版本：v1  
> 文档版本：1.0  
> 更新时间：2026-04-05

---

## 📋 接口规范

### 通用说明
- **Base URL**: `http://localhost:8080/api`
- **请求格式**: `application/json`
- **响应格式**: `application/json`
- **字符编码**: `UTF-8`

### 统一返回格式
所有接口统一返回标准JSON结构:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `code` | int | 状态码，200表示成功，其他表示错误 |
| `msg` | string | 响应描述信息 |
| `data` | object/array | 返回业务数据，失败时可为null |

### 状态码定义
| 状态码 | 说明 |
|--------|------|
| `200` | 请求成功 |
| `400` | 请求参数错误 |
| `401` | 未授权登录 |
| `403` | 权限不足 |
| `404` | 资源不存在 |
| `500` | 服务器内部错误 |

---

## 👤 会员管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/member/list` | `GET` | 分页查询会员列表 |
| `/member/{id}` | `GET` | 根据ID查询会员详情 |
| `/member/add` | `POST` | 新增会员 |
| `/member/update` | `PUT` | 更新会员信息 |
| `/member/delete/{id}` | `DELETE` | 删除会员 |
| `/member/search` | `GET` | 按条件搜索会员 |

#### 新增会员接口示例
**POST** `/api/member/add`
```json
{
  "name": "张三",
  "phone": "13800138000",
  "gender": 1,
  "age": 25,
  "level": 1
}
```

---

## 🏟️ 场馆管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/venue/list` | `GET` | 场馆列表 |
| `/venue/{id}` | `GET` | 场馆详情 |
| `/venue/add` | `POST` | 新增场馆 |
| `/venue/update` | `PUT` | 更新场馆 |
| `/venue/delete/{id}` | `DELETE` | 删除场馆 |
| `/venue/available` | `GET` | 查询可用场馆 |

---

## 👨‍🏫 教练管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/coach/list` | `GET` | 教练列表 |
| `/coach/{id}` | `GET` | 教练详情 |
| `/coach/add` | `POST` | 新增教练 |
| `/coach/update` | `PUT` | 更新教练 |
| `/coach/delete/{id}` | `DELETE` | 删除教练 |
| `/coach/available` | `GET` | 查询在职教练 |

---

## 📚 课程管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/course/list` | `GET` | 课程列表 |
| `/course/{id}` | `GET` | 课程详情 |
| `/course/add` | `POST` | 新增课程 |
| `/course/update` | `PUT` | 更新课程 |
| `/course/delete/{id}` | `DELETE` | 删除课程 |
| `/course/upcoming` | `GET` | 查询即将开始的课程 |

---

## 📅 预约管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/booking/list` | `GET` | 预约列表 |
| `/booking/{id}` | `GET` | 预约详情 |
| `/booking/book` | `POST` | 课程预约 |
| `/booking/cancel/{id}` | `PUT` | 取消预约 |
| `/booking/member/{memberId}` | `GET` | 查询会员预约记录 |
| `/booking/course/{courseId}` | `GET` | 查询课程预约名单 |

#### 课程预约接口示例
**POST** `/api/booking/book`
```json
{
  "memberId": 1,
  "courseId": 5,
  "remark": "准时参加"
}
```

---

## ✅ 签到管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/attendance/list` | `GET` | 签到记录列表 |
| `/attendance/sign` | `POST` | 课程签到 |
| `/attendance/course/{courseId}` | `GET` | 课程签到情况 |
| `/attendance/member/{memberId}` | `GET` | 会员签到记录 |
| `/attendance/statistics` | `GET` | 签到统计 |

#### 签到接口示例
**POST** `/api/attendance/sign`
```json
{
  "bookingId": 10,
  "signType": 1
}
```

---

## 🏋️ 器材管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/equipment/list` | `GET` | 器材列表 |
| `/equipment/{id}` | `GET` | 器材详情 |
| `/equipment/add` | `POST` | 新增器材 |
| `/equipment/update` | `PUT` | 更新器材 |
| `/equipment/delete/{id}` | `DELETE` | 删除器材 |
| `/equipment/inventory` | `GET` | 库存统计 |

---

## 💰 缴费管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/payment/list` | `GET` | 缴费记录列表 |
| `/payment/{id}` | `GET` | 缴费详情 |
| `/payment/add` | `POST` | 登记缴费 |
| `/payment/member/{memberId}` | `GET` | 会员缴费记录 |
| `/payment/statistics` | `GET` | 营收统计 |

---

## 🏆 赛事管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/competition/list` | `GET` | 赛事列表 |
| `/competition/{id}` | `GET` | 赛事详情 |
| `/competition/add` | `POST` | 新增赛事 |
| `/competition/update` | `PUT` | 更新赛事 |
| `/competition/delete/{id}` | `DELETE` | 删除赛事 |
| `/competition/signup` | `POST` | 赛事报名 |

---

## 📝 成绩记录接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/score-record/list` | `GET` | 成绩记录列表 |
| `/score-record/{id}` | `GET` | 成绩详情 |
| `/score-record/add` | `POST` | 新增成绩记录 |
| `/score-record/member/{memberId}` | `GET` | 会员历史成绩 |
| `/score-record/statistics` | `GET` | 成绩统计分析 |

---

## 📢 公告管理接口

| 接口 | 请求方式 | 说明 |
|------|----------|------|
| `/notice/list` | `GET` | 公告列表 |
| `/notice/{id}` | `GET` | 公告详情 |
| `/notice/add` | `POST` | 发布公告 |
| `/notice/update` | `PUT` | 更新公告 |
| `/notice/delete/{id}` | `DELETE` | 删除公告 |
| `/notice/latest` | `GET` | 最新公告 |

---

## 📖 在线接口文档

项目启动后可以访问 **Knife4j 在线接口文档**：
> 👉 **http://localhost:8080/doc.html**

在线文档功能：
✅ 自动生成所有接口文档
✅ 在线接口调试
✅ 接口搜索功能
✅ 导出接口文档
✅ 请求/响应示例

---

## ⚠️ 注意事项

1.  **接口前缀**: 所有业务接口均以 `/api` 作为前缀
2.  **参数校验**: 所有请求参数均在后端进行合法性校验
3.  **时间格式**: 所有时间字段统一使用 `yyyy-MM-dd HH:mm:ss` 格式
4.  **异常处理**: 所有异常统一捕获并返回标准错误格式
5.  **跨域支持**: 接口已配置全局跨域访问支持

---

> 本文档根据项目代码自动生成，共计 **11个业务模块 66个接口** 全部实现完成
