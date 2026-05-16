<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Box /></el-icon>
        <span>套餐产品</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增产品</el-button>
      </div>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="产品名称" width="160" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">{{ typeMap[row.type] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="totalHours" label="课时数" width="90" />
        <el-table-column label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="validityDays" label="有效期(天)" width="110" />
        <el-table-column prop="description" label="描述" min-width="120" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="上架"
              inactive-text="下架"
              inline-prompt
              size="small"
              @change="handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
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
        <el-option :value="10" label="10条/页" /><el-option :value="20" label="20条/页" /><el-option :value="50" label="50条/页" />
      </el-select>
      <el-button :disabled="page.current <= 1" @click="page.current--; loadData()">上一页</el-button>
      <span class="page-num">{{ page.current }}</span>
      <el-button :disabled="page.current * page.size >= page.total" @click="page.current++; loadData()">下一页</el-button>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="产品名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option value="card" label="次卡" />
            <el-option value="package" label="训练包" />
            <el-option value="private" label="私教" />
          </el-select>
        </el-form-item>
        <el-form-item label="课时数"><el-input-number v-model="form.totalHours" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="form.price" type="number" /></el-form-item>
        <el-form-item label="有效期(天)"><el-input-number v-model="form.validityDays" :min="1" style="width:100%" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">上架</el-radio><el-radio :label="0">下架</el-radio></el-radio-group>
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
import { productApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Box, Plus } from '@element-plus/icons-vue'

const typeMap: Record<string, string> = { card: '次卡', package: '训练包', private: '私教' }

const loading = ref(false)
const tableData = ref<any[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增产品')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', type: 'card', totalHours: 10, price: '', validityDays: 180, description: '', status: 1 })

const loadData = async () => {
  loading.value = true
  try {
    const res: any = await productApi.getPage({ page: page.current, pageSize: page.size })
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) {} finally { loading.value = false }
}
const resetForm = () => Object.assign(form, { id: null, name: '', type: 'card', totalHours: 10, price: '', validityDays: 180, description: '', status: 1 })
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增产品'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑产品'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await productApi.update(form) } else { await productApi.add(form) }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false; loadData()
  } catch (e: any) { ElMessage.error(e?.response?.data?.message || '操作失败') }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该产品吗？', '提示', { type: 'warning' }); await productApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
const handleToggleStatus = async (row: any) => {
  try {
    await productApi.update({ id: row.id, status: row.status })
    ElMessage.success(row.status === 1 ? '已上架' : '已下架')
  } catch (e: any) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('状态切换失败')
  }
}
onMounted(() => { loadData() })
</script>