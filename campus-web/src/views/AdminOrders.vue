<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="hd">
          <div>
            <b>全部工单调度</b>
            <span class="hint">AI 已自动分类定级，管理员可直接参考派单</span>
          </div>
          <div class="filters">
            <el-select v-model="filters.status" clearable placeholder="全部状态" style="width:130px" @change="load">
              <el-option v-for="(v,k) in ORDER_STATUS" :key="k" :label="v.label" :value="k" />
            </el-select>
            <el-select v-model="filters.classify" clearable placeholder="故障类型" style="width:120px" @change="load">
              <el-option v-for="c in ['水电','网络','设备','保洁','其他']" :key="c" :label="c" :value="c" />
            </el-select>
            <el-input v-model="filters.keyword" placeholder="搜索位置/描述" clearable style="width:180px" />
          </div>
        </div>
      </template>

      <el-table :data="filtered" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="工单号" width="160" />
        <el-table-column prop="userName" label="报修人" width="100" />
        <el-table-column prop="faultLocation" label="位置" min-width="150" />
        <el-table-column prop="faultDesc" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="AI分类" width="90">
          <template #default="{ row }"><el-tag size="small">{{ row.aiClassify }}</el-tag></template>
        </el-table-column>
        <el-table-column label="紧急" width="90">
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
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.orderStatus === 'WAIT_DISPATCH' || row.orderStatus === 'WAIT_ACCEPT'"
                       link type="warning" @click="openDispatch(row)">
              {{ row.orderStatus === 'WAIT_DISPATCH' ? '派单' : '转派' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dispatchVisible" title="派单" width="480px">
      <el-descriptions :column="1" border style="margin-bottom:16px">
        <el-descriptions-item label="工单号">{{ target.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="AI 分类 / 等级">
          {{ target.aiClassify }} / {{ levelLabel(target.aiLevel) }}
        </el-descriptions-item>
        <el-descriptions-item label="故障位置">{{ target.faultLocation }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="90px">
        <el-form-item label="维修人员">
          <el-select v-model="selectedRepair" placeholder="请选择维修人员" style="width:100%">
            <el-option v-for="r in repairs" :key="r.id" :label="`${r.realName}（${r.dept || ''}）`" :value="r" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dispatchVisible = false">取消</el-button>
        <el-button type="primary" @click="doDispatch">确认派单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="工单详情" width="740px">
      <el-descriptions v-if="current" :column="2" border>
        <el-descriptions-item label="工单号">{{ current.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusLabel(current.orderStatus) }}</el-descriptions-item>
        <el-descriptions-item label="报修人">{{ current.userName }} {{ current.userPhone }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ current.faultLocation }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">{{ current.faultDesc }}</el-descriptions-item>
        <el-descriptions-item label="AI 分类">{{ current.aiClassify }}</el-descriptions-item>
        <el-descriptions-item label="AI 紧急等级">{{ levelLabel(current.aiLevel) }}</el-descriptions-item>
        <el-descriptions-item label="AI 摘要" :span="2">{{ current.aiSummary }}</el-descriptions-item>
        <el-descriptions-item label="推荐相似案例" :span="2">{{ current.aiCase }}</el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ current.repairUserName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完工时间">{{ fmtTime(current.finishTime) }}</el-descriptions-item>
        <el-descriptions-item label="维修结果" :span="2">{{ current.repairResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户评价" :span="2">
          <el-rate v-if="current.score" :model-value="current.score" disabled />
          <span v-if="current.commentContent">　{{ current.commentContent }}</span>
          <span v-if="!current.score">-</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { orderAll, dispatchOrder, repairUsers, orderDetail } from '../api'
import { ORDER_STATUS, statusLabel, statusType, levelLabel, levelType, fmtTime } from '../utils/format'

const list = ref([])
const repairs = ref([])
const loading = ref(false)
const filters = reactive({ status: '', classify: '', keyword: '' })

const dispatchVisible = ref(false)
const detailVisible = ref(false)
const target = ref({})
const current = ref(null)
const selectedRepair = ref(null)

const filtered = computed(() => list.value.filter(o =>
  (!filters.classify || o.aiClassify === filters.classify) &&
  (!filters.keyword || (o.faultLocation || '').includes(filters.keyword) || (o.faultDesc || '').includes(filters.keyword))))

async function load() {
  loading.value = true
  try {
    list.value = await orderAll()
    repairs.value = await repairUsers()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function showDetail(row) {
  orderDetail(row.id).then(d => { current.value = d; detailVisible.value = true })
}

function openDispatch(row) {
  target.value = row
  selectedRepair.value = repairs.value.find(r => r.id === row.repairUserId) || null
  dispatchVisible.value = true
}

async function doDispatch() {
  if (!selectedRepair.value) {
    ElMessage.warning('请选择维修人员')
    return
  }
  try {
    await dispatchOrder({ orderId: target.value.id, repairUserId: selectedRepair.value.id, repairUserName: selectedRepair.value.realName })
    ElMessage.success('派单成功，已通知维修人员')
    dispatchVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.hd { display: flex; align-items: center; justify-content: space-between; }
.hint { font-size: 12px; color: #909399; margin-left: 10px; }
.filters { display: flex; gap: 8px; }
</style>
