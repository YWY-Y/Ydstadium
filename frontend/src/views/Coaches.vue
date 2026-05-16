<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Guide /></el-icon>
        <span>教练管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增教练</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索教练姓名" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="70" />
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="gender" label="性别" min-width="80">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}</template>
        </el-table-column>
        <el-table-column prop="specialty" label="专长" min-width="120" />
        <el-table-column prop="level" label="等级" min-width="80" />
        <el-table-column prop="salary" label="薪资" min-width="100" />
        <el-table-column label="状态" min-width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getCoachStatusType(row.status)" size="small">{{ coachStatusMap[row.status] || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column label="操作" min-width="260">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleSetAccount(row)">设置账号</el-button>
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
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio :label="1">男</el-radio><el-radio :label="2">女</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="专长"><el-input v-model="form.specialty" /></el-form-item>
        <el-form-item label="等级"><el-input-number v-model="form.level" :min="1" :max="10" /></el-form-item>
        <el-form-item label="薪资"><el-input v-model="form.salary" type="number" /></el-form-item>
        <el-form-item label="登录密码"><el-input v-model="form.password" type="password" placeholder="设置后可作为教练账号登录" show-password /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">在职</el-radio><el-radio :label="0">离职</el-radio><el-radio :label="2">休假</el-radio></el-radio-group>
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
import { coachApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Guide, Plus, Search, Refresh } from '@element-plus/icons-vue'

const coachStatusMap: Record<number, string> = { 0: '离职', 1: '在职', 2: '休假' }
const getCoachStatusType = (status: number) => {
  return status === 1 ? 'success' : status === 2 ? 'warning' : 'danger'
}

const loading = ref(false)
const tableData = ref<any[]>([])
const searchName = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增教练')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', phone: '', gender: 1, specialty: '', level: 1, salary: '', status: 1, password: '' })

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchName.value) params.name = searchName.value
    const res: any = await coachApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchName.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, name: '', phone: '', gender: 1, specialty: '', level: 1, salary: '', status: 1, password: '' }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增教练'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑教练'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await coachApi.update(form); ElMessage.success('修改成功') }
    else { await coachApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该教练吗？', '提示', { type: 'warning' }); await coachApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
const handleSetAccount = async (row: any) => {
  try {
    const { value: password } = await ElMessageBox.prompt('为教练 ' + row.name + ' 设置登录密码（手机号 ' + (row.phone || '未设置') + ' 作为登录账号）', '设置教练账号', {
      inputType: 'password', inputPlaceholder: '请输入密码', confirmButtonText: '确定设置',
      inputValidator: (val) => val && val.length >= 4 ? true : '密码至少4位'
    })
    if (password) {
      await coachApi.setAccount(row.id, password)
      ElMessage.success('账号设置成功！可使用手机号 ' + row.phone + ' 登录')
    }
  } catch (e) {}
}
onMounted(() => loadData())
</script>
