<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="hd">
          <b>我的维修任务</b>
          <el-radio-group v-model="tab" size="small" @change="load">
            <el-radio-button label="WAIT_ACCEPT">待接单</el-radio-button>
            <el-radio-button label="REPAIRING">维修中</el-radio-button>
            <el-radio-button label="">全部</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="工单号" width="160" />
        <el-table-column prop="faultLocation" label="位置" min-width="150" />
        <el-table-column prop="faultDesc" label="故障描述" min-width="200" show-overflow-tooltip />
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
        <el-table-column label="派单时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情 / AI 辅助</el-button>
            <el-button v-if="row.orderStatus === 'WAIT_ACCEPT'" link type="warning" @click="accept(row)">接单</el-button>
            <el-button v-if="row.orderStatus === 'REPAIRING'" link type="success" @click="openFinish(row)">完工</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无任务" />
    </el-card>

    <el-dialog v-model="detailVisible" title="工单详情" width="740px">
      <el-descriptions v-if="current" :column="2" border>
        <el-descriptions-item label="工单号">{{ current.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusLabel(current.orderStatus) }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ current.faultLocation }}（{{ current.locationType }}）</el-descriptions-item>
        <el-descriptions-item label="报修人">{{ current.userName }} {{ current.userPhone }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">{{ current.faultDesc }}</el-descriptions-item>
        <el-descriptions-item label="AI 摘要" :span="2">{{ current.aiSummary }}</el-descriptions-item>
        <el-descriptions-item label="AI 分类">{{ current.aiClassify }}</el-descriptions-item>
        <el-descriptions-item label="紧急等级">{{ levelLabel(current.aiLevel) }}</el-descriptions-item>
        <el-descriptions-item label="相似历史案例 / 处理建议" :span="2">{{ current.aiCase }}</el-descriptions-item>
        <el-descriptions-item label="维修结果" :span="2">{{ current.repairResult || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="finishVisible" title="提交维修结果" width="480px">
      <el-form label-width="90px">
        <el-form-item label="维修结果">
          <el-input v-model="finishForm.repairResult" type="textarea" :rows="4"
                    placeholder="如：更换冷凝水管，测试无渗漏" />
        </el-form-item>
        <el-form-item label="现场照片">
          <el-input v-model="finishForm.repairImgUrl" placeholder="可选：粘贴照片 URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="finishVisible = false">取消</el-button>
        <el-button type="primary" @click="doFinish">标记完成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { orderList, acceptOrder, finishOrder, orderDetail } from '../api'
import { statusLabel, statusType, levelLabel, levelType, fmtTime } from '../utils/format'

const user = JSON.parse(localStorage.getItem('campus_user') || '{}')
const list = ref([])
const loading = ref(false)
const tab = ref('WAIT_ACCEPT')
const detailVisible = ref(false)
const current = ref(null)
const finishVisible = ref(false)
const finishForm = reactive({ orderId: null, repairResult: '', repairImgUrl: '' })

async function load() {
  loading.value = true
  try {
    list.value = await orderList({ repairUserId: user.id, status: tab.value || undefined })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function showDetail(row) {
  orderDetail(row.id).then(d => { current.value = d; detailVisible.value = true })
}

async function accept(row) {
  try {
    await acceptOrder({ orderId: row.id, repairUserId: user.id })
    ElMessage.success('接单成功')
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function openFinish(row) {
  finishForm.orderId = row.id
  finishForm.repairResult = ''
  finishForm.repairImgUrl = ''
  finishVisible.value = true
}

async function doFinish() {
  if (!finishForm.repairResult.trim()) {
    ElMessage.warning('请填写维修结果')
    return
  }
  try {
    await finishOrder({ ...finishForm })
    ElMessage.success('已标记完成，系统已通知报修人')
    finishVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.hd { display: flex; align-items: center; justify-content: space-between; }
</style>
