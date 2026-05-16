<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Bell /></el-icon>
        <span>公告管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增公告</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchTitle" placeholder="搜索公告标题" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="noticeType" label="类型" width="100">
          <template #default="{ row }">{{ noticeTypeMap[row.noticeType] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '发布' : '草稿' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" fixed="right" width="160">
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.noticeType" style="width: 100%">
            <el-option :value="1" label="通知" /><el-option :value="2" label="公告" /><el-option :value="3" label="活动" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="5" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">发布</el-radio><el-radio :label="0">草稿</el-radio></el-radio-group>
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
import { noticeApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Plus, Search, Refresh } from '@element-plus/icons-vue'

const noticeTypeMap: Record<number, string> = { 1: '通知', 2: '公告', 3: '活动' }

const loading = ref(false)
const tableData = ref<any[]>([])
const searchTitle = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增公告')
const isEdit = ref(false)
const form = reactive<any>({ id: null, title: '', noticeType: 1, content: '', status: 1 })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchTitle.value) params.title = searchTitle.value
    const res: any = await noticeApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchTitle.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, title: '', noticeType: 1, content: '', status: 1 }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增公告'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑公告'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await noticeApi.update(form); ElMessage.success('修改成功') }
    else { await noticeApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该公告吗？', '提示', { type: 'warning' }); await noticeApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => loadData())
</script>
