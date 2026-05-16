<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Star /></el-icon>
        <span>体验课管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增体验预约</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索体验者姓名" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="体验者" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="courseName" label="课程" width="160" />
        <el-table-column prop="coachName" label="教练" width="100" />
        <el-table-column prop="venueName" label="场地" width="120" />
        <el-table-column prop="bookingDate" label="预约日期" width="120" />
        <el-table-column prop="timeSlot" label="时间段" width="140" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-button :type="statusBtnType(row.status)" size="small" @click="changeStatus(row)">{{ statusMap[row.status] || '-' }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" width="210">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleCancel(row)" v-if="row.status === 0">取消</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-wrap">
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size" :total="page.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名"><el-input v-model="form.name" placeholder="必填" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" placeholder="必填" /></el-form-item>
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
            <el-option v-for="t in timeOptions" :key="t" :value="t" :label="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="场地">
          <el-select v-model="form.venueId" style="width: 100%" placeholder="请选择场地" filterable :disabled="!form.bookingDate || !form.timeSlot">
            <el-option v-for="v in availableVenues" :key="v.id" :value="v.id" :label="v.name + ' (' + v.capacity + '人)'" />
          </el-select>
        </el-form-item>
        <el-form-item label="场地状态">
          <el-tag v-if="!form.bookingDate || !form.timeSlot" type="info">请先选择日期和时间段</el-tag>
          <el-tag v-else-if="checking" type="warning">检测中...</el-tag>
          <el-tag v-else-if="venStatus === 1" type="success">空闲</el-tag>
          <el-tag v-else-if="venStatus === 0" type="danger">已占用</el-tag>
          <el-tag v-else type="info">未选择</el-tag>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :disabled="venStatus === 0">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { trialApi, courseApi, venueApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, Plus, Search, Refresh } from '@element-plus/icons-vue'

const statusMap: Record<number, string> = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
const statusBtnType = (s: number) => s === 0 ? 'warning' : s === 1 ? 'primary' : s === 2 ? 'success' : 'info'

const timeOptions = [
  '09:00-10:00', '10:00-11:00', '11:00-12:00',
  '14:00-15:00', '15:00-16:00', '16:00-17:00', '17:00-18:00',
  '09:00-10:30', '10:30-12:00', '14:00-15:30', '15:30-17:00',
  '09:00-12:00', '14:00-17:00', '19:00-20:00', '19:00-21:00'
]

const loading = ref(false)
const tableData = ref<any[]>([])
const searchName = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增体验预约')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', phone: '', courseId: null, venueId: null, bookingDate: '', timeSlot: '', remark: '' })
const courseList = ref<any[]>([])
const availableVenues = ref<any[]>([])
const venStatus = ref<number | null>(null)
const checking = ref(false)

const disabledDate = (t: Date) => { const d = new Date(); d.setHours(0, 0, 0, 0); return t.getTime() < d.getTime() }

const loadCourses = async () => {
  try { const r: any = await courseApi.getPage({ current: 1, size: 100 }); courseList.value = r.data?.records ?? r.records ?? [] } catch (e) {}
}
const onCourseChange = () => { form.venueId = null; venStatus.value = null }
const onDateTimeChange = async () => {
  form.venueId = null; venStatus.value = null; availableVenues.value = []
  if (!form.bookingDate || !form.timeSlot) return
  checking.value = true
  try { const r: any = await trialApi.availableVenues({ date: form.bookingDate, timeSlot: form.timeSlot }); availableVenues.value = r.data ?? r.records ?? [] } catch (e) {} finally { checking.value = false }
}
watch(() => form.venueId, async (v) => {
  if (!v || !form.bookingDate || !form.timeSlot) { venStatus.value = null; return }
  checking.value = true
  try { const r: any = await trialApi.checkVenue({ venueId: v, date: form.bookingDate, timeSlot: form.timeSlot }); venStatus.value = r.data ?? null } catch (e) {} finally { checking.value = false }
})

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchName.value) params.name = searchName.value
    const r: any = await trialApi.getPage(params)
    tableData.value = r.data?.records ?? r.records ?? []
    page.total = r.data?.total ?? r.total ?? 0
  } catch (e) {} finally { loading.value = false }
}
const resetSearch = () => { searchName.value = ''; page.current = 1; loadData() }
const resetForm = () => {
  Object.assign(form, { id: null, name: '', phone: '', courseId: null, venueId: null, bookingDate: '', timeSlot: '', remark: '' })
  availableVenues.value = []; venStatus.value = null
}
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增体验预约'; dialogVisible.value = true }
const handleEdit = async (row: any) => {
  resetForm(); Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑体验预约'; dialogVisible.value = true
  if (row.bookingDate && row.timeSlot) { await onDateTimeChange(); if (row.venueId) venStatus.value = 1 }
}
const handleSubmit = async () => {
  if (!form.name) { ElMessage.warning('请输入姓名'); return }
  if (!form.phone) { ElMessage.warning('请输入手机号'); return }
  if (!form.courseId) { ElMessage.warning('请选择课程'); return }
  if (!form.bookingDate) { ElMessage.warning('请选择日期'); return }
  if (!form.timeSlot) { ElMessage.warning('请选择时间段'); return }
  if (!form.venueId) { ElMessage.warning('请选择场地'); return }
  if (venStatus.value === 0) { ElMessage.warning('场地已占用'); return }
  try {
    if (isEdit.value) { await trialApi.update(form); ElMessage.success('修改成功') }
    else { const r: any = await trialApi.book(form); if (r.code === 500) { ElMessage.error(r.message); return }; ElMessage.success('预约成功') }
    dialogVisible.value = false; loadData()
  } catch (e: any) {
    if (e?.response?.data?.message) ElMessage.error(e.response.data.message)
    else if (e?.message) ElMessage.error(e.message)
  }
}
const handleCancel = async (row: any) => {
  try { await ElMessageBox.confirm('确定取消该体验预约吗？', '提示', { type: 'warning' }); await trialApi.cancel(row.id); ElMessage.success('取消成功'); loadData() } catch (e) {}
}
const changeStatus = async (row: any) => {
  const next = row.status >= 2 ? 0 : row.status + 1
  try { await ElMessageBox.confirm(`改为「${statusMap[next]}」？`, '修改状态', { type: 'info' }); await trialApi.update({ ...row, status: next }); ElMessage.success('成功'); loadData() } catch (e) {}
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除吗？', '提示', { type: 'warning' }); await trialApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => { loadData(); loadCourses() })
</script>
