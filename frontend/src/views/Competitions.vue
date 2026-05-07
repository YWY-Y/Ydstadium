<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Trophy /></el-icon>
        <span>比赛管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增比赛</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索比赛名称" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="name" label="比赛名称" min-width="180" />
        <el-table-column prop="venueName" label="场地" min-width="120" />
        <el-table-column prop="startTime" label="开始时间" min-width="170" />
        <el-table-column prop="endTime" label="结束时间" min-width="170" />
        <el-table-column prop="maxParticipants" label="最大人数" min-width="90" />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-button :type="getCompStatusType(row.status)" size="small" @click="toggleCompStatus(row)">{{ compStatusMap[row.status] || '-' }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="120" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="比赛名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="场地">
          <el-select v-model="form.venueId" style="width: 100%" placeholder="请选择场地" filterable>
            <el-option v-for="v in venueList" :key="v.id" :value="v.id" :label="v.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间"><el-input v-model="form.startTime" placeholder="YYYY-MM-DD HH:mm:ss" /></el-form-item>
        <el-form-item label="结束时间"><el-input v-model="form.endTime" placeholder="YYYY-MM-DD HH:mm:ss" /></el-form-item>
        <el-form-item label="最大人数"><el-input-number v-model="form.maxParticipants" :min="1" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="0">未开始</el-radio><el-radio :label="1">进行中</el-radio><el-radio :label="2">已结束</el-radio></el-radio-group>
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
import { competitionApi, venueApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Trophy, Plus, Search, Refresh } from '@element-plus/icons-vue'

const compStatusMap: Record<number, string> = { 0: '未开始', 1: '进行中', 2: '已结束' }

const getCompStatusType = (status: number) => {
  return status === 0 ? 'info' : status === 1 ? 'primary' : 'success'
}

const toggleCompStatus = async (row: any) => {
  let nextStatus = row.status + 1
  if (nextStatus > 2) nextStatus = 0
  const label = compStatusMap[nextStatus]
  try {
    await ElMessageBox.confirm(`确定将状态改为「${label}」吗？`, '修改状态', { type: 'info' })
    await competitionApi.update({ ...row, status: nextStatus })
    ElMessage.success('状态修改成功')
    loadData()
  } catch (e) {}
}

const loading = ref(false)
const tableData = ref<any[]>([])
const searchName = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增比赛')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', venueId: null, startTime: '', endTime: '', maxParticipants: 50, description: '', status: 0 })
const venueList = ref<any[]>([])

const loadVenues = async () => {
  try { const res: any = await venueApi.getPage({ current: 1, size: 100 }); venueList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: page.current, size: page.size }
    if (searchName.value) params.name = searchName.value
    const res: any = await competitionApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchName.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, name: '', venueId: null, startTime: '', endTime: '', maxParticipants: 50, description: '', status: 0 }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增比赛'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑比赛'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await competitionApi.update(form); ElMessage.success('修改成功') }
    else { await competitionApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该比赛吗？', '提示', { type: 'warning' }); await competitionApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => { loadData(); loadVenues() })
</script>
