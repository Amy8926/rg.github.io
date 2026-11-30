<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="hd">
          <b>我的工单</b>
          <el-select v-model="status" clearable placeholder="全部状态" style="width:150px" @change="load">
            <el-option v-for="(v,k) in ORDER_STATUS" :key="k" :label="v.label" :value="k" />
          </el-select>
        </div>
      </template>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="工单号" width="160" />
        <el-table-column prop="faultLocation" label="位置" min-width="150" />
        <el-table-column label="描述" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.faultDesc }}</template>
        </el-table-column>
        <el-table-column label="AI分类" width="90">
          <template #default="{ row }"><el-tag size="small">{{ row.aiClassify }}</el-tag></template>
        </el-table-column>
        <el-table-column label="紧急等级" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="levelType(row.aiLevel)">{{ levelLabel(row.aiLevel) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="statusType(row.orderStatus)">{{ statusLabel(row.orderStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="repairUserName" label="维修人员" width="130">
          <template #default="{ row }">{{ row.repairUserName || '-' }}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.orderStatus === 'WAIT_DISPATCH'" link type="danger" @click="cancel(row)">撤销</el-button>
            <el-button v-if="row.orderStatus === 'WAIT_EVALUATE'" link type="success" @click="openEval(row)">评价</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="还没有工单，去发起一条报修吧" />
    </el-card>

    <!-- 详情 -->
    <el-dialog v-model="detailVisible" title="工单详情" width="720px">
      <el-descriptions v-if="current" :column="2" border>
        <el-descriptions-item label="工单号">{{ current.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusLabel(current.orderStatus) }}</el-descriptions-item>
        <el-descriptions-item label="故障位置">{{ current.faultLocation }}（{{ current.locationType }}）</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ fmtTime(current.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">{{ current.faultDesc }}</el-descriptions-item>
        <el-descriptions-item label="AI 分类">{{ current.aiClassify }}</el-descriptions-item>
        <el-descriptions-item label="AI 紧急等级">{{ levelLabel(current.aiLevel) }}</el-descriptions-item>
        <el-descriptions-item label="AI 摘要" :span="2">{{ current.aiSummary }}</el-descriptions-item>
        <el-descriptions-item label="相似案例" :span="2">{{ current.aiCase }}</el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ current.repairUserName || '待派单' }}</el-descriptions-item>
        <el-descriptions-item label="完工时间">{{ fmtTime(current.finishTime) }}</el-descriptions-item>
        <el-descriptions-item label="维修结果" :span="2">{{ current.repairResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="我的评价" :span="2">
          <el-rate v-if="current.score" :model-value="current.score" disabled />
          <span v-if="current.commentContent">　{{ current.commentContent }}</span>
          <span v-if="!current.score">-</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 评价 -->
    <el-dialog v-model="evalVisible" title="工单评价" width="440px">
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="evalForm.score" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="evalForm.commentContent" type="textarea" :rows="3" placeholder="说说维修体验" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evalVisible = false">取消</el-button>
        <el-button type="primary" @click="doEvaluate">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderList, cancelOrder, evaluateOrder, orderDetail } from '../api'
import { ORDER_STATUS, statusLabel, statusType, levelLabel, levelType, fmtTime } from '../utils/format'

const user = JSON.parse(localStorage.getItem('campus_user') || '{}')
const list = ref([])
const loading = ref(false)
const status = ref('')
const detailVisible = ref(false)
const current = ref(null)
const evalVisible = ref(false)
const evalForm = reactive({ orderId: null, score: 5, commentContent: '' })

async function load() {
  loading.value = true
  try {
    list.value = await orderList({ userId: user.id, status: status.value || undefined })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function showDetail(row) {
  orderDetail(row.id).then(d => { current.value = d; detailVisible.value = true })
}

function openEval(row) {
  evalForm.orderId = row.id
  evalForm.score = 5
  evalForm.commentContent = ''
  evalVisible.value = true
}

async function doEvaluate() {
  try {
    await evaluateOrder({ ...evalForm })
    ElMessage.success('评价成功，工单已闭环')
    evalVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm('确定撤销该工单吗？', '提示', { type: 'warning' })
    await cancelOrder(row.id)
    ElMessage.success('已撤销')
    load()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(load)
</script>

<style scoped>
.hd { display: flex; align-items: center; justify-content: space-between; }
</style>
