<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="6" v-for="c in cards" :key="c.label">
        <el-card shadow="never" class="stat-card">
          <div class="label">{{ c.label }}</div>
          <div class="value">{{ c.value }}<span class="unit">{{ c.unit }}</span></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <el-card shadow="never" header="故障类型分布">
          <div v-for="(v, k) in data.typeDist" :key="k" class="bar-row">
            <span class="bar-label">{{ k }}</span>
            <div class="bar-track"><div class="bar" :style="{ width: pct(v, maxType) }"></div></div>
            <span class="bar-num">{{ v }}</span>
          </div>
          <el-empty v-if="!data.typeDist || Object.keys(data.typeDist).length === 0" description="暂无数据" :image-size="60" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" header="工单状态分布">
          <div v-for="s in statusRows" :key="s.label" class="bar-row">
            <span class="bar-label">{{ s.label }}</span>
            <div class="bar-track"><div class="bar" :style="{ width: pct(s.value, maxStatus) }"></div></div>
            <span class="bar-num">{{ s.value }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" header="紧急等级分布" style="margin-top:16px">
      <el-row :gutter="16">
        <el-col :span="8" v-for="(v, k) in data.levelDist" :key="k">
          <div class="level-box">
            <el-tag :type="levelType(k)">{{ levelLabel(k) }}</el-tag>
            <span class="level-num">{{ v }} 单</span>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!data.levelDist || Object.keys(data.levelDist).length === 0" description="暂无数据" :image-size="60" />
    </el-card>
    <div class="refresh">
      <el-button size="small" @click="load">刷新数据</el-button>
      <span class="note">数据来自统计服务（8084），通过 Feign 实时拉取工单服务</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { dashboard } from '../api'
import { levelLabel, levelType } from '../utils/format'

const data = ref({})
const cards = computed(() => [
  { label: '工单总量', value: data.value.total ?? 0, unit: ' 单' },
  { label: '已完成率', value: data.value.finishRate ?? 0, unit: ' %' },
  { label: '平均满意度', value: data.value.avgScore ?? 0, unit: ' 分' },
  { label: '平均维修时长', value: data.value.avgHours ?? 0, unit: ' 小时' }
])
const statusRows = computed(() => [
  { label: '待派单', value: data.value.waitDispatch || 0 },
  { label: '待接单', value: data.value.waitAccept || 0 },
  { label: '维修中', value: data.value.repairing || 0 },
  { label: '待评价', value: data.value.waitEvaluate || 0 },
  { label: '已闭环', value: data.value.finished || 0 },
  { label: '已撤销', value: data.value.canceled || 0 }
])
const maxStatus = computed(() => Math.max(1, ...statusRows.value.map(s => s.value)))
const maxType = computed(() => Math.max(1, ...Object.values(data.value.typeDist || { 0: 1 })))

function pct(v, max) {
  return Math.round((v / max) * 100) + '%'
}

async function load() {
  try {
    data.value = await dashboard()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.stat-card .label { font-size: 13px; color: #909399; }
.stat-card .value { font-size: 30px; font-weight: 700; color: #1f4e79; margin-top: 6px; }
.unit { font-size: 13px; font-weight: normal; color: #909399; margin-left: 4px; }
.bar-row { display: flex; align-items: center; gap: 10px; margin: 10px 0; }
.bar-label { width: 70px; font-size: 13px; color: #606266; }
.bar-track { flex: 1; height: 14px; background: #f0f2f5; border-radius: 7px; overflow: hidden; }
.bar { height: 100%; background: linear-gradient(90deg, #2e86c1, #1f4e79); border-radius: 7px; }
.bar-num { width: 40px; text-align: right; font-size: 13px; }
.level-box { background: #f8f9fb; border-radius: 8px; padding: 14px; display: flex;
  align-items: center; justify-content: space-between; }
.level-num { font-size: 18px; font-weight: 600; color: #1f4e79; }
.refresh { margin-top: 16px; display: flex; align-items: center; gap: 12px; }
.note { font-size: 12px; color: #909399; }
</style>
