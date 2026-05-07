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
        <el-table-column prop="bookingDate" label="预约日期" width="120" />
        <el-table-column prop="timeSlot" label="时间段" width="120" />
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
      <el-pagination v-model:current-page="page.current" v-model:page-size="page.size" :total="page.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="会员">
          <el-select v-model="form.memberId" style="width: 100%" placeholder="请选择会员" filterable>
            <el-option v-for="m in memberList" :key="m.id" :value="m.id" :label="m.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="form.courseId" style="width: 100%" placeholder="请选择课程" filterable>
            <el-option v-for="c in courseList" :key="c.id" :value="c.id" :label="c.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期"><el-input v-model="form.bookingDate" placeholder="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="时间段"><el-input v-model="form.timeSlot" placeholder="如: 09:00-10:00" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { bookingApi, memberApi, courseApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Plus, Search, Refresh } from '@element-plus/icons-vue'

const bookingStatusMap: Record<number, string> = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
const statusBtnType = (s: number) => s === 0 ? 'warning' : s === 1 ? 'primary' : s === 2 ? 'success' : 'info'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchMemberId = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增预约')
const isEdit = ref(false)
const form = reactive<any>({ id: null, memberId: null, courseId: null, bookingDate: '', timeSlot: '', remark: '' })
const memberList = ref<any[]>([])
const courseList = ref<any[]>([])

const loadMembers = async () => {
  try { const res: any = await memberApi.getPage({ current: 1, size: 100 }); memberList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}
const loadCourses = async () => {
  try { const res: any = await courseApi.getPage({ current: 1, size: 100 }); courseList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: page.current, size: page.size }
    if (searchMemberId.value) params.memberId = searchMemberId.value
    const res: any = await bookingApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchMemberId.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, memberId: null, courseId: null, bookingDate: '', timeSlot: '', remark: '' }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增预约'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑预约'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await bookingApi.update(form); ElMessage.success('修改成功') }
    else { await bookingApi.book(form); ElMessage.success('预约成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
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
