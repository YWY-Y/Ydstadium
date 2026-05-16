<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Box /></el-icon>
        <span>器材管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增器材</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索器材名称" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="name" label="器材名称" min-width="160" />
        <el-table-column prop="type" label="类型" min-width="100">
          <template #default="{ row }">{{ equipTypeMap[row.type] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" min-width="80" />
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column prop="updateTime" label="更新时间" min-width="170" />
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
        <el-form-item label="器材名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option :value="1" label="跳绳" />
            <el-option :value="2" label="球类" />
            <el-option :value="3" label="健身器材" />
            <el-option :value="4" label="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量"><el-input-number v-model="form.quantity" :min="0" /></el-form-item>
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
import { equipmentApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Box, Plus, Search, Refresh } from '@element-plus/icons-vue'

const equipTypeMap: Record<number, string> = { 1: '跳绳', 2: '球类', 3: '健身器材', 4: '其他' }

const loading = ref(false)
const tableData = ref<any[]>([])
const searchName = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增器材')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', type: 1, quantity: 1, status: 1 })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchName.value) params.name = searchName.value
    const res: any = await equipmentApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchName.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, name: '', type: 1, quantity: 1, status: 1 }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增器材'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑器材'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await equipmentApi.update(form); ElMessage.success('修改成功') }
    else { await equipmentApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该器材吗？', '提示', { type: 'warning' }); await equipmentApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => loadData())
</script>
