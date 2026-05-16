<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Reading /></el-icon>
        <span>课程管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增课程</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索课程名称" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="课程名称" width="160" />
        <el-table-column prop="coachName" label="教练" width="100" />
        <el-table-column prop="courseType" label="课程类型" width="100">
          <template #default="{ row }">{{ courseTypeMap[row.courseType] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="maxStudents" label="最大人数" width="90" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="price" label="价格" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="120" show-overflow-tooltip />
        <el-table-column label="操作" fixed="right" width="230">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="handleSchedule(row)">排课</el-button>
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
      <el-form :model="form" label-width="100px">
        <el-form-item label="课程名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="教练">
          <el-select v-model="form.coachId" style="width: 100%" placeholder="请选择教练">
            <el-option v-for="c in coachList" :key="c.id" :value="c.id" :label="c.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程类型">
          <el-select v-model="form.courseType" style="width: 100%">
            <el-option :value="1" label="基础" /><el-option :value="2" label="进阶" /><el-option :value="3" label="竞技" /><el-option :value="4" label="一对一私教" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大人数"><el-input-number v-model="form.maxStudents" :min="1" /></el-form-item>
        <el-form-item label="时长(分钟)"><el-input-number v-model="form.duration" :min="1" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="form.price" type="number" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">启用</el-radio><el-radio :label="0">停用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="scheduleVisible" :title="'排课管理 - ' + scheduleCourseName" width="750px" destroy-on-close>
      <el-button type="primary" size="small" style="margin-bottom:12px" @click="handleScheduleAdd">新增排课</el-button>
      <el-table :data="scheduleList" stripe style="width: 100%">
        <el-table-column label="星期" width="100">
          <template #default="{ row }">{{ weekMap[row.dayOfWeek] || '-' }}</template>
        </el-table-column>
        <el-table-column label="开始时间" width="120">
          <template #default="{ row }">{{ row.startTime?.substring(0,5) }}</template>
        </el-table-column>
        <el-table-column label="结束时间" width="120">
          <template #default="{ row }">{{ row.endTime?.substring(0,5) }}</template>
        </el-table-column>
        <el-table-column prop="venueName" label="场地" width="100" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleScheduleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleScheduleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="scheduleList.length === 0" description="暂无排课记录" style="padding:20px" />
    </el-dialog>

    <el-dialog v-model="scheduleFormVisible" :title="scheduleFormTitle" width="500px" destroy-on-close>
      <el-form :model="scheduleForm" label-width="100px">
        <el-form-item label="星期">
          <el-select v-model="scheduleForm.dayOfWeek" style="width:100%">
            <el-option v-for="(name, idx) in weekList" :key="idx" :value="idx" :label="name" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-select v-model="scheduleForm.startTime" start="08:00" step="00:30" end="22:00" style="width:100%" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-select v-model="scheduleForm.endTime" start="08:00" step="00:30" end="22:00" style="width:100%" placeholder="选择结束时间" />
        </el-form-item>
        <el-form-item label="场地">
          <el-select v-model="scheduleForm.venueId" style="width:100%" clearable placeholder="请选择场地">
            <el-option v-for="v in venueList" :key="v.id" :value="v.id" :label="v.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="scheduleForm.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">停用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleFormVisible = false">取消</el-button>
        <el-button type="primary" @click="handleScheduleFormSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { courseApi, coachApi, scheduleApi, venueApi } from '@/api'
import { useAppStore } from '@/stores'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, Plus, Search, Refresh } from '@element-plus/icons-vue'

const courseTypeMap: Record<number, string> = { 1: '基础', 2: '进阶', 3: '竞技', 4: '私教' }
const store = useAppStore()

const loading = ref(false)
const tableData = ref<any[]>([])
const searchName = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增课程')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', coachId: null, courseType: 1, maxStudents: 10, duration: 60, price: '', description: '', status: 1 })
const coachList = ref<any[]>([])

const scheduleVisible = ref(false)
const scheduleCourseId = ref<number | null>(null)
const scheduleCourseName = ref('')
const scheduleList = ref<any[]>([])
const scheduleFormVisible = ref(false)
const scheduleFormTitle = ref('新增排课')
const scheduleIsEdit = ref(false)
const scheduleForm = reactive<any>({ id: null, courseId: null, dayOfWeek: 1, startTime: '', endTime: '', venueId: null, status: 1 })
const venueList = ref<any[]>([])
const weekMap: Record<number, string> = { 1: '周一', 2: '周二', 3: '周三', 4: '周四', 5: '周五', 6: '周六', 7: '周日' }
const weekList = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']

const loadCoaches = async () => {
  try {
    const res: any = await coachApi.getPage({ page: 1, pageSize: 100 })
    coachList.value = res.data?.records ?? res.records ?? []
  } catch (e) { console.error(e) }
}

const loadVenues = async () => {
  try {
    const res: any = await venueApi.getPage({ page: 1, pageSize: 100 })
    venueList.value = res.data?.records ?? res.records ?? []
  } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchName.value) params.name = searchName.value
    if (store.isCoach && store.coachId) params.coachId = store.coachId
    const res: any = await courseApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchName.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, name: '', coachId: null, courseType: 1, maxStudents: 10, duration: 60, price: '', description: '', status: 1 }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增课程'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑课程'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await courseApi.update(form); ElMessage.success('修改成功') }
    else { await courseApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该课程吗？', '提示', { type: 'warning' }); await courseApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}

const handleSchedule = async (row: any) => {
  scheduleCourseId.value = row.id
  scheduleCourseName.value = row.name
  scheduleVisible.value = true
  await loadSchedules()
}

const loadSchedules = async () => {
  try {
    const res: any = await scheduleApi.getByCourse(scheduleCourseId.value!)
    scheduleList.value = res.data ?? []
  } catch (e) { scheduleList.value = [] }
}

const handleScheduleAdd = () => {
  scheduleIsEdit.value = false
  scheduleFormTitle.value = '新增排课'
  Object.assign(scheduleForm, { id: null, courseId: scheduleCourseId.value, dayOfWeek: 1, startTime: '', endTime: '', venueId: null, status: 1 })
  scheduleFormVisible.value = true
}

const handleScheduleEdit = (row: any) => {
  scheduleIsEdit.value = true
  scheduleFormTitle.value = '编辑排课'
  Object.assign(scheduleForm, { ...row, startTime: row.startTime?.substring(0, 5), endTime: row.endTime?.substring(0, 5) })
  scheduleFormVisible.value = true
}

const handleScheduleFormSubmit = async () => {
  if (!scheduleForm.dayOfWeek) { ElMessage.warning('请选择星期'); return }
  if (!scheduleForm.startTime) { ElMessage.warning('请选择开始时间'); return }
  if (!scheduleForm.endTime) { ElMessage.warning('请选择结束时间'); return }
  try {
    const data = { ...scheduleForm, courseId: scheduleCourseId.value }
    if (scheduleIsEdit.value) { await scheduleApi.update(data) }
    else { await scheduleApi.add(data) }
    ElMessage.success(scheduleIsEdit.value ? '修改成功' : '新增成功')
    scheduleFormVisible.value = false
    loadSchedules()
  } catch (e: any) { ElMessage.error(e?.response?.data?.message || '操作失败') }
}

const handleScheduleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定删除该排课吗？', '提示', { type: 'warning' })
    await scheduleApi.delete(row.id)
    ElMessage.success('删除成功')
    loadSchedules()
  } catch (e) {}
}

onMounted(() => { loadData(); loadCoaches(); loadVenues() })
</script>
