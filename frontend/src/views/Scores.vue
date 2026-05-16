<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Medal /></el-icon>
        <span>成绩管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增成绩</el-button>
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
        <el-table-column prop="competitionName" label="比赛" min-width="160" />
        <el-table-column prop="scoreType" label="成绩类型" min-width="120" />
        <el-table-column prop="scoreValue" label="成绩值" min-width="100" />
        <el-table-column prop="recordTime" label="记录时间" min-width="170" />
        <el-table-column label="操作" min-width="160">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="会员">
          <el-select v-model="form.memberId" style="width: 100%" placeholder="请选择会员" filterable>
            <el-option v-for="m in memberList" :key="m.id" :value="m.id" :label="m.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="比赛">
          <el-select v-model="form.competitionId" style="width: 100%" placeholder="请选择比赛(可选)" clearable filterable>
            <el-option v-for="c in competitionList" :key="c.id" :value="c.id" :label="c.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="成绩类型"><el-input v-model="form.scoreType" placeholder="如：速度跳、耐力跳" /></el-form-item>
        <el-form-item label="成绩值"><el-input-number v-model="form.scoreValue" :min="0" /></el-form-item>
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
import { scoreApi, memberApi, competitionApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Medal, Plus, Search, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref<any[]>([])
const searchMemberId = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增成绩')
const isEdit = ref(false)
const form = reactive<any>({ id: null, memberId: null, competitionId: null, scoreType: '', scoreValue: 0 })
const memberList = ref<any[]>([])
const competitionList = ref<any[]>([])

const loadMembers = async () => {
  try { const res: any = await memberApi.getPage({ current: 1, size: 100 }); memberList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}
const loadCompetitions = async () => {
  try { const res: any = await competitionApi.getPage({ current: 1, size: 100 }); competitionList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchMemberId.value) params.memberId = searchMemberId.value
    const res: any = await scoreApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchMemberId.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, memberId: null, competitionId: null, scoreType: '', scoreValue: 0 }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增成绩'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑成绩'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await scoreApi.update(form); ElMessage.success('修改成功') }
    else { await scoreApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' }); await scoreApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => { loadData(); loadMembers(); loadCompetitions() })
</script>
