<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title rope-decoration">
        <el-icon class="title-icon"><Wallet /></el-icon>
        <span>缴费管理</span>
      </div>
      <div class="page-actions">
        <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增缴费</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input v-model="searchMemberId" placeholder="会员ID" clearable style="width: 140px" @keyup.enter="loadData" />
      <el-select v-model="searchPaymentType" placeholder="缴费类型" clearable style="width: 140px">
        <el-option :value="1" label="充值" /><el-option :value="2" label="消费" /><el-option :value="3" label="退款" />
      </el-select>
      <el-button @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
      <el-button @click="resetSearch"><el-icon><Refresh /></el-icon> 重置</el-button>
    </div>

    <div class="data-table">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="orderNo" label="订单编号" width="180" />
        <el-table-column prop="amount" label="金额" width="90" />
        <el-table-column prop="paymentType" label="类型" width="80">
          <template #default="{ row }">{{ paymentTypeMap[row.paymentType] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="payMethod" label="支付方式" width="90">
          <template #default="{ row }">{{ payMethodMap[row.payMethod] || '-' }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form :model="form" label-width="90px">
        <el-form-item label="会员">
          <el-select v-model="form.memberId" style="width: 100%" placeholder="请选择会员" filterable>
            <el-option v-for="m in memberList" :key="m.id" :value="m.id" :label="m.name" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额"><el-input v-model="form.amount" type="number" /></el-form-item>
        <el-form-item label="缴费类型">
          <el-select v-model="form.paymentType" style="width: 100%">
            <el-option :value="1" label="充值" /><el-option :value="2" label="消费" /><el-option :value="3" label="退款" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="form.payMethod" style="width: 100%">
            <el-option :value="1" label="微信" /><el-option :value="2" label="支付宝" /><el-option :value="3" label="现金" /><el-option :value="4" label="银行卡" />
          </el-select>
        </el-form-item>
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
import { paymentApi, memberApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Wallet, Plus, Search, Refresh } from '@element-plus/icons-vue'

const paymentTypeMap: Record<number, string> = { 1: '充值', 2: '消费', 3: '退款' }
const payMethodMap: Record<number, string> = { 1: '微信', 2: '支付宝', 3: '现金', 4: '银行卡' }

const loading = ref(false)
const tableData = ref<any[]>([])
const searchMemberId = ref('')
const searchPaymentType = ref<number | ''>('')
const page = reactive({ current: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增缴费')
const isEdit = ref(false)
const form = reactive<any>({ id: null, memberId: null, amount: '', paymentType: 1, payMethod: 1, remark: '' })
const memberList = ref<any[]>([])

const loadMembers = async () => {
  try { const res: any = await memberApi.getPage({ current: 1, size: 100 }); memberList.value = res.data?.records ?? res.records ?? [] } catch (e) { console.error(e) }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { page: page.current, pageSize: page.size }
    if (searchMemberId.value) params.memberId = searchMemberId.value
    if (searchPaymentType.value !== '') params.paymentType = searchPaymentType.value
    const res: any = await paymentApi.getPage(params)
    tableData.value = res.data?.records ?? res.records ?? []
    page.total = res.data?.total ?? res.total ?? 0
  } catch (e) { console.error(e) } finally { loading.value = false }
}

const resetSearch = () => { searchMemberId.value = ''; searchPaymentType.value = ''; page.current = 1; loadData() }
const resetForm = () => { Object.assign(form, { id: null, memberId: null, amount: '', paymentType: 1, payMethod: 1, remark: '' }) }
const handleAdd = () => { resetForm(); isEdit.value = false; dialogTitle.value = '新增缴费'; dialogVisible.value = true }
const handleEdit = (row: any) => { Object.assign(form, { ...row }); isEdit.value = true; dialogTitle.value = '编辑缴费'; dialogVisible.value = true }
const handleSubmit = async () => {
  try {
    if (!form.memberId) { ElMessage.warning('请选择会员'); return }
    if (!form.amount) { ElMessage.warning('请输入金额'); return }
    if (isEdit.value) {
      await paymentApi.update(form); ElMessage.success('修改成功')
    } else {
      form.orderNo = 'PAY' + Date.now()
      await paymentApi.add(form); ElMessage.success('新增成功')
    }
    dialogVisible.value = false; loadData()
  } catch (e) { console.error(e) }
}
const handleDelete = async (row: any) => {
  try { await ElMessageBox.confirm('确定删除该记录吗？', '提示', { type: 'warning' }); await paymentApi.delete(row.id); ElMessage.success('删除成功'); loadData() } catch (e) {}
}
onMounted(() => { loadData(); loadMembers() })
</script>
