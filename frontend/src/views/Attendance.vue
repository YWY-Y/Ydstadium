<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Clock /></el-icon>
        <span>考勤管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleSign"><el-icon><Plus /></el-icon> 签到</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchMemberId" placeholder="搜索会员ID" clearable style="width: 200px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="memberName" label="会员" min-width="100" />
        <el-table-column prop="bookingInfo" label="预约信息" min-width="200" />
        <el-table-column prop="checkInTime" label="签到时间" min-width="170" />
        <el-table-column prop="checkOutTime" label="签退时间" min-width="170" />
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column label="操作" min-width="160">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="预约">
          <el-select v-model="form.bookingId" style="width: 100%" placeholder="请选择预约" filterable>
            <el-option v-for="b in bookingList" :key="b.id" :value="b.id" :label="`${b.memberName} - ${b.bookingDate} ${b.timeSlot}`" />
          </el-select>
        </el-form-item>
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
import { attendanceApi, memberApi, bookingApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, Plus, Search, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchMemberId = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('签到')
const isEdit = ref(false)
const form = reactive<any>({ id: null, memberId: null, bookingId: null })
const memberList = ref<any[]>([])
const bookingList = ref<any[]>([])

const loadMembers = async () => {
  try { const res: any = await memberApi.getPage({ current: 1, size: 100 }); memberList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}
const loadBookings = async () => {
  try { const res: any = await bookingApi.getPage({ current: 1, size: 100 }); bookingList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: page.current, size: page.size }
    if (searchMemberId.value) params.memberId = searchMemberId.value
    const res: any = await attendanceApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchMemberId.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, memberId: null, bookingId: null }) }
const handleSign = () => { resetForm(); isEdit.value = false; dialogTitle.value = '签到'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑考勤'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await attendanceApi.update(form); ElMessage.success('修改成功') }
    else { await attendanceApi.sign(form); ElMessage.success('签到成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' }); await attendanceApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => { loadData(); loadMembers(); loadBookings() })
</script>
