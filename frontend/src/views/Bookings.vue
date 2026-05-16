<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Calendar /></el-icon>
        <span>预约管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增预约</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchMemberId" placeholder="搜索会员ID" clearable style="width: 200px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="courseName" label="课程" width="160" />
        <el-table-column prop="coachName" label="教练" width="100" />
        <el-table-column prop="venueName" label="场地" width="120" />
        <el-table-column prop="bookingDate" label="预约日期" width="120" />
        <el-table-column prop="timeSlot" label="时间段" width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-button :type="statusBtnType(row.status)" size="small" @click="changeStatus(row)">{{ bookingStatusMap[row.status] || '-' }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleCancel(row)" v-if="row.status === 0">取消</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <span class="page-total">共 {{ page.total }} 条</span>
      <el-select v-model="page.size" style="width: 110px" @change="page.current = 1; loadData()">
        <el-option :value="10" label="10条/页" />
        <el-option :value="20" label="20条/页" />
        <el-option :value="50" label="50条/页" />
      </el-select>
      <el-button :disabled="page.current <= 1" @click="page.current--; loadData()">上一页</el-button>
      <span class="page-num">{{ page.current }}</span>
      <el-button :disabled="page.current * page.size >= page.total" @click="page.current++; loadData()">下一页</el-button>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="会员">
          <el-select v-model="form.memberId" style="width: 100%" placeholder="请选择会员" filterable>
            <el-option v-for="m in memberList" :key="m.id" :value="m.id" :label="m.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="form.courseId" style="width: 100%" placeholder="请选择课程" filterable @change="onCourseChange">
            <el-option v-for="c in courseList" :key="c.id" :value="c.id" :label="c.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker v-model="form.bookingDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" :disabled-date="disabledDate" @change="onDateTimeChange" />
        </el-form-item>
        <el-form-item label="时间段">
          <el-select v-model="form.timeSlot" style="width: 100%" placeholder="请选择时间段" filterable allow-create @change="onDateTimeChange">
            <el-option v-for="t in timeSlotOptions" :key="t" :value="t" :label="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="场地">
          <el-select v-model="form.venueId" style="width: 100%" placeholder="请选择场地" filterable :disabled="!form.bookingDate || !form.timeSlot">
            <el-option v-for="v in availableVenues" :key="v.id" :value="v.id" :label="v.name + ' (容纳' + v.capacity + '人)'">
              <span>{{ v.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">{{ v.capacity }}人</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="场地状态">
          <el-tag v-if="!form.bookingDate || !form.timeSlot" type="info">请先选择日期和时间段</el-tag>
          <el-tag v-else-if="checkingVenue" type="warning">检测中...</el-tag>
          <el-tag v-else-if="selectedVenueStatus === 1" type="success">当前场地空闲</el-tag>
          <el-tag v-else-if="selectedVenueStatus === 0" type="danger">当前场地已被占用</el-tag>
          <el-tag v-else type="info">未选择场地</el-tag>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="可选备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :disabled="selectedVenueStatus === 0">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { bookingApi, memberApi, courseApi, venueApi } from '@/api'
import { useAppStore } from '@/stores'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Plus, Search, Refresh } from '@element-plus/icons-vue'

const store = useAppStore()

const bookingStatusMap: Record<number, string> = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
const statusBtnType = (s: number) => s === 0 ? 'warning' : s === 1 ? 'primary' : s === 2 ? 'success' : 'info'

const timeSlotOptions = [
  '09:00-10:00', '10:00-11:00', '11:00-12:00',
  '14:00-15:00', '15:00-16:00', '16:00-17:00', '17:00-18:00',
  '09:00-10:30', '10:30-12:00', '14:00-15:30', '15:30-17:00',
  '09:00-12:00', '14:00-17:00', '19:00-20:00', '19:00-21:00'
]

const loading = ref(false)
const tableData = ref<any[]>([])
const searchMemberId = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增预约')
const isEdit = ref(false)
const form = reactive<any>({ id: null, memberId: null, courseId: null, venueId: null, bookingDate: '', timeSlot: '', remark: '' })
const memberList = ref<any[]>([])
const courseList = ref<any[]>([])
const availableVenues = ref<any[]>([])
const selectedVenueStatus = ref<number | null>(null)
const checkingVenue = ref(false)

const disabledDate = (time: Date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return time.getTime() < today.getTime()
}

const loadMembers = async () => {
  try { const res: any = await memberApi.getPage({ current: 1, size: 100 }); memberList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}
const loadCourses = async () => {
  try { const res: any = await courseApi.getPage({ current: 1, size: 100 }); courseList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}

const onCourseChange = () => {
  form.venueId = null
  selectedVenueStatus.value = null
}

const onDateTimeChange = async () => {
  form.venueId = null
  selectedVenueStatus.value = null
  availableVenues.value = []

  if (!form.bookingDate || !form.timeSlot) return

  checkingVenue.value = true
  try {
    const res: any = await bookingApi.availableVenues({ date: form.bookingDate, timeSlot: form.timeSlot })
    availableVenues.value = res.data ?? res.records ?? []
  } catch (e) { console.error(e) } finally { checkingVenue.value = false }
}

watch(() => form.venueId, async (newVal) => {
  if (!newVal || !form.bookingDate || !form.timeSlot) {
    selectedVenueStatus.value = null
    return
  }
  checkingVenue.value = true
  try {
    const res: any = await bookingApi.checkVenue({ venueId: newVal, date: form.bookingDate, timeSlot: form.timeSlot })
    selectedVenueStatus.value = res.data ?? res.records ?? null
  } catch (e) { console.error(e) } finally { checkingVenue.value = false }
})

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchMemberId.value) params.memberId = searchMemberId.value
    if (store.isCoach && store.coachId) params.coachId = store.coachId
    const res: any = await bookingApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchMemberId.value = ''; page.current = 1; loadData() }
const resetForm = () => {
  Object.assign(form, { id: null, memberId: null, courseId: null, venueId: null, bookingDate: '', timeSlot: '', remark: '' })
  availableVenues.value = []
  selectedVenueStatus.value = null
}
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增预约'; dialogVisible.value = true }
const handleEdit = async (row: any) => {
  resetForm()
  Object.assign(form, { ...row })
  isEdit.value = true
  dialogTitle.value = '编辑预约'
  dialogVisible.value = true
  if (row.bookingDate && row.timeSlot) {
    await onDateTimeChange()
    if (row.venueId) {
      selectedVenueStatus.value = 1
    }
  }
}
const handleSubmit = async () => {
  if (!form.memberId) { ElMessage.warning('请选择会员'); return }
  if (!form.courseId) { ElMessage.warning('请选择课程'); return }
  if (!form.bookingDate) { ElMessage.warning('请选择预约日期'); return }
  if (!form.timeSlot) { ElMessage.warning('请选择时间段'); return }
  if (!form.venueId) { ElMessage.warning('请选择场地'); return }
  if (selectedVenueStatus.value === 0) { ElMessage.warning('当前场地已被占用，请更换场地'); return }

  try {
    if (isEdit.value) { await bookingApi.update(form); ElMessage.success('修改成功') }
    else {
      const res: any = await bookingApi.book(form)
      if (res.code === 500) { ElMessage.error(res.message); return }
      ElMessage.success('预约成功')
    }
    dialogVisible.value = false; loadData()
  } catch (e: any) {
    if (e?.response?.data?.message) ElMessage.error(e.response.data.message)
    else if (e?.message) ElMessage.error(e.message)
  }
}
const handleCancel = async (row: any) => {
  try { await ElMessageBox.confirm('确定取消该预约吗？', '提示', { type: 'warning' }); await bookingApi.cancel(row.id); ElMessage.success('取消成功'); loadData() } catch (e) {}
}
const changeStatus = async (row: any) => {
  const nextStatus = row.status >= 2 ? 0 : row.status + 1
  const statusLabel = bookingStatusMap[nextStatus]
  try {
    await ElMessageBox.confirm(`确定将状态改为「${statusLabel}」吗？`, '修改状态', { type: 'info' })
    await bookingApi.update({ ...row, status: nextStatus })
    ElMessage.success('状态修改成功')
    loadData()
  } catch (e) {}
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该预约吗？', '提示', { type: 'warning' }); await bookingApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => { loadData(); loadMembers(); loadCourses() })
</script>
