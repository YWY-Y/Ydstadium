<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><User /></el-icon>
        <span>会员管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增会员</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchName" placeholder="搜索会员姓名" clearable style="width: 240px" @keyup.enter="loadData" />
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="gender" label="性别" width="70">
          <template #default="{ row }">{{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '-' }}</template>
        </el-table-column>
        <el-table-column prop="birthday" label="生日" width="120" />
        <el-table-column prop="createTime" label="创建时间" min-width="170" />
        <el-table-column label="操作" min-width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="showMemberCourses(row)">已报课程</el-button>
            <el-button link type="primary" size="small" @click="showEnroll(row)">报课</el-button>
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
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birthday" type="date" placeholder="选择生日" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="mcDialogVisible" title="已报课程" width="900px" destroy-on-close>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center;width:100%">
          <span>已报课程 - {{ mcMemberName }}</span>
          <el-button type="primary" size="small" @click="mcEnrollVisible = true; mcEnrollForm = { courseId: null, totalHours: 10, expireTime: '' }">新增报课</el-button>
        </div>
      </template>
      <div v-if="mcTableData.length === 0" style="text-align:center;padding:40px;color:#999">该会员暂无已报课程，请点击「报课」添加</div>
      <el-table v-else :data="mcTableData" stripe style="width: 100%">
        <el-table-column prop="courseName" label="课程名称" min-width="120" />
        <el-table-column prop="coachName" label="教练" width="80" />
        <el-table-column label="剩余课时 / 总课时" width="160">
          <template #default="{ row }">
            <template v-if="row._editing">
              <el-input-number v-model="row._editTotal" :min="0" size="small" style="width:60px" />
              <span style="margin:0 4px">/</span>
              <el-input-number v-model="row._editUsed" :min="0" size="small" style="width:60px" />
            </template>
            <span v-else>
              <el-tag :type="row.remainingHours > 0 ? 'success' : 'danger'" size="small">
                {{ row.remainingHours }} / {{ row.totalHours }}
              </el-tag>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="enrollTime" label="报课时间" width="160" />
        <el-table-column prop="expireTime" label="有效期" width="120" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <template v-if="row._editing">
              <el-button link type="primary" size="small" @click="mcSaveHours(row)">保存</el-button>
              <el-button link type="info" size="small" @click="mcCancelHours(row)">取消</el-button>
            </template>
            <template v-else>
              <el-button link type="warning" size="small" @click="mcConsume(row)">消课</el-button>
              <el-button link type="primary" size="small" @click="mcStartEdit(row)">课时</el-button>
              <el-button link type="danger" size="small" @click="mcDelete(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="mcEnrollVisible" title="报课" width="500px" destroy-on-close>
      <el-form :model="mcEnrollForm" label-width="90px">
        <el-form-item label="会员">{{ mcMemberName }}</el-form-item>
        <el-form-item label="选择课程">
          <el-select v-model="mcEnrollForm.courseId" style="width:100%" placeholder="请选择课程" filterable>
            <el-option v-for="c in courseList" :key="c.id" :value="c.id" :label="c.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="总课时">
          <el-input-number v-model="mcEnrollForm.totalHours" :min="1" :max="999" style="width:100%" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker v-model="mcEnrollForm.expireTime" type="date" placeholder="选择有效截止日期" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="mcEnrollVisible = false">取消</el-button>
        <el-button type="primary" @click="mcEnrollSubmit">确认报课</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="enrollVisible" title="会员报课" width="550px" destroy-on-close>
      <el-form :model="enrollForm" label-width="90px">
        <el-form-item label="会员">{{ enrollMemberName }}</el-form-item>
        <el-form-item label="课程">
          <el-select v-model="enrollForm.courseId" style="width: 100%" placeholder="请选择课程" filterable @change="onEnrollCourseChange">
            <el-option v-for="c in courseList" :key="c.id" :value="c.id" :label="c.name + ' (' + ['','基础','进阶','竞技','私教'][c.courseType] + ')'" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="enrollForm.bookingDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" :disabled-date="disabledDate" @change="onEnrollDateTimeChange" />
        </el-form-item>
        <el-form-item label="时间段">
          <el-select v-model="enrollForm.timeSlot" style="width: 100%" placeholder="请选择" filterable allow-create @change="onEnrollDateTimeChange">
            <el-option v-for="t in timeOptions" :key="t" :value="t" :label="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="场地">
          <el-select v-model="enrollForm.venueId" style="width: 100%" placeholder="请选择场地" :disabled="!enrollForm.bookingDate || !enrollForm.timeSlot">
            <el-option v-for="v in availVenues" :key="v.id" :value="v.id" :label="v.name + ' (' + v.capacity + '人)'" />
          </el-select>
        </el-form-item>
        <el-form-item label="场地状态">
          <el-tag v-if="!enrollForm.bookingDate || !enrollForm.timeSlot" type="info">请先选择日期和时间</el-tag>
          <el-tag v-else-if="checking" type="warning">检测中...</el-tag>
          <el-tag v-else-if="enrollVenStatus === 1" type="success">可用</el-tag>
          <el-tag v-else-if="enrollVenStatus === 0" type="danger">已满</el-tag>
          <el-tag v-else type="info">未选择</el-tag>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="enrollForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="enrollVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEnrollSubmit" :disabled="enrollVenStatus === 0">确认报课</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { memberApi, courseApi, bookingApi, memberCourseApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Plus, Search, Refresh } from '@element-plus/icons-vue'

const timeOptions = [
  '09:00-10:00', '10:00-11:00', '11:00-12:00',
  '14:00-15:00', '15:00-16:00', '16:00-17:00', '17:00-18:00',
  '10:30-12:00', '14:00-15:30', '15:30-17:00',
  '09:00-12:00', '14:00-17:00', '19:00-20:00', '19:00-21:00'
]

const loading = ref(false)
const tableData = ref<any[]>([])
const searchName = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增会员')
const isEdit = ref(false)
const form = reactive<any>({ id: null, name: '', phone: '', gender: 1, birthday: '' })
const enrollVisible = ref(false)
const courseList = ref<any[]>([])
const enrollMemberId = ref<number | null>(null)
const enrollMemberName = ref('')
const availVenues = ref<any[]>([])
const enrollVenStatus = ref<number | null>(null)
const checking = ref(false)
const enrollForm = reactive<any>({ courseId: null, bookingDate: '', timeSlot: '', venueId: null, remark: '' })

const disabledDate = (t: Date) => { const d = new Date(); d.setHours(0, 0, 0, 0); return t.getTime() < d.getTime() }

const loadCourses = async () => {
  try { const r: any = await courseApi.getPage({ page: 1, pageSize: 100 }); courseList.value = r.data?.records ?? r.records ?? [] } catch (e) {}
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchName.value) params.name = searchName.value
    const res: any = await memberApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) {} finally { loading.value = false }
}

const resetSearch = () => { searchName.value = ''; page.current = 1; loadData() }
const resetForm = () => Object.assign(form, { id: null, name: '', phone: '', gender: 1, birthday: '' })
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增会员'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑会员'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (isEdit.value) { await memberApi.update(form); ElMessage.success('修改成功') }
    else { await memberApi.add(form); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}

const showEnroll = (row: any) => {
  enrollMemberId.value = row.id
  enrollMemberName.value = row.name
  Object.assign(enrollForm, { courseId: null, bookingDate: '', timeSlot: '', venueId: null, remark: '' })
  availVenues.value = []; enrollVenStatus.value = null; enrollVisible.value = true
}
const onEnrollCourseChange = () => { enrollForm.venueId = null; enrollVenStatus.value = null }
const onEnrollDateTimeChange = async () => {
  enrollForm.venueId = null; enrollVenStatus.value = null; availVenues.value = []
  if (!enrollForm.bookingDate || !enrollForm.timeSlot) return
  checking.value = true
  try { const r: any = await bookingApi.availableVenues({ date: enrollForm.bookingDate, timeSlot: enrollForm.timeSlot }); availVenues.value = r.data ?? r.records ?? [] } catch (e) {} finally { checking.value = false }
}
watch(() => enrollForm.venueId, async (v) => {
  if (!v || !enrollForm.bookingDate || !enrollForm.timeSlot) { enrollVenStatus.value = null; return }
  checking.value = true
  try { const r: any = await bookingApi.checkVenue({ venueId: v, date: enrollForm.bookingDate, timeSlot: enrollForm.timeSlot }); enrollVenStatus.value = r.data ?? null } catch (e) {} finally { checking.value = false }
})
const handleEnrollSubmit = async () => {
  if (!enrollForm.courseId) { ElMessage.warning('请选择课程'); return }
  if (!enrollForm.bookingDate) { ElMessage.warning('请选择日期'); return }
  if (!enrollForm.timeSlot) { ElMessage.warning('请选择时间段'); return }
  if (!enrollForm.venueId) { ElMessage.warning('请选择场地'); return }
  if (enrollVenStatus.value === 0) { ElMessage.warning('场地已满'); return }
  try {
    const res: any = await bookingApi.book({ memberId: enrollMemberId.value, ...enrollForm })
    if (res.code === 500) { ElMessage.error(res.message); return }
    ElMessage.success('报课成功'); enrollVisible.value = false; loadData()
  } catch (e: any) {
    if (e?.response?.data?.message) ElMessage.error(e.response.data.message)
    else if (e?.message) ElMessage.error(e.message)
  }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该会员吗？', '提示', { type: 'warning' }); await memberApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}

const mcDialogVisible = ref(false)
const mcTableData = ref<any[]>([])
const mcMemberId = ref<number | null>(null)
const mcMemberName = ref('')
const mcEnrollVisible = ref(false)
const mcEnrollForm = reactive<any>({ courseId: null, totalHours: 10, expireTime: '' })

const showMemberCourses = async (row: any) => {
  mcMemberId.value = row.id
  mcMemberName.value = row.name
  mcDialogVisible.value = true
  await loadMemberCourses()
}

const loadMemberCourses = async () => {
  try {
    const res: any = await memberCourseApi.getMemberCourses(mcMemberId.value!)
    mcTableData.value = (res.data ?? []).map((c: any) => ({
      ...c,
      _editing: false,
      _editTotal: c.totalHours,
      _editUsed: c.usedHours
    }))
  } catch (e) { mcTableData.value = [] }
}

const mcConsume = async (row: any) => {
  if (row.remainingHours <= 0) { ElMessage.warning('课时已用完'); return }
  try {
    await ElMessageBox.confirm('确定消课1课时吗？', '消课确认', { type: 'warning' })
    await memberCourseApi.consumeHour(row.memberCourseId)
    ElMessage.success('消课成功')
    row.usedHours = (row.usedHours || 0) + 1
    row.remainingHours = row.totalHours - row.usedHours
  } catch (e: any) { if (e?.message && e.message !== 'cancel') ElMessage.error(e.message) }
}

const mcStartEdit = (row: any) => {
  row._editing = true
  row._editTotal = row.totalHours
  row._editUsed = row.usedHours
}

const mcCancelHours = (row: any) => {
  row._editing = false
  row._editTotal = row.totalHours
  row._editUsed = row.usedHours
}

const mcSaveHours = async (row: any) => {
  try {
    await memberCourseApi.updateHours(row.memberCourseId, { totalHours: row._editTotal, usedHours: row._editUsed })
    ElMessage.success('课时修改成功')
    row.totalHours = row._editTotal
    row.usedHours = row._editUsed
    row.remainingHours = row.totalHours - row.usedHours
    row._editing = false
  } catch (e: any) { ElMessage.error(e?.response?.data?.message || '修改失败') }
}

const mcDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定删除该课程记录吗？', '删除确认', { type: 'warning' })
    await memberCourseApi.delete(row.memberCourseId)
    ElMessage.success('删除成功')
    mcTableData.value = mcTableData.value.filter((c: any) => c.memberCourseId !== row.memberCourseId)
  } catch (e: any) { if (e?.message && e.message !== 'cancel') ElMessage.error(e.message) }
}

const mcEnrollSubmit = async () => {
  if (!mcEnrollForm.courseId) { ElMessage.warning('请选择课程'); return }
  if (!mcEnrollForm.totalHours || mcEnrollForm.totalHours < 1) { ElMessage.warning('课时数至少为1'); return }
  try {
    await memberCourseApi.enroll({ memberId: mcMemberId.value, courseId: mcEnrollForm.courseId, totalHours: mcEnrollForm.totalHours, expireTime: mcEnrollForm.expireTime || null })
    ElMessage.success('报课成功')
    mcEnrollVisible.value = false
    loadMemberCourses()
  } catch (e: any) { ElMessage.error(e?.response?.data?.message || '报课失败') }
}

watch(mcDialogVisible, (v) => {
  if (!v) { mcTableData.value = [] }
})

onMounted(() => { loadData(); loadCourses() })
</script>
