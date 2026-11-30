<template>
  <el-card shadow="never">
    <template #header>
      <div class="hd">
        <div>
          <b>消息通知</b>
          <span class="hint">工单派单、完工、状态变更由系统自动推送</span>
        </div>
        <el-button size="small" @click="readAll">全部标为已读</el-button>
      </div>
    </template>

    <el-table :data="list" stripe v-loading="loading">
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.isRead === 1 ? 'info' : 'danger'">
            {{ row.isRead === 1 ? '已读' : '未读' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" width="180" />
      <el-table-column prop="content" label="内容" min-width="300" />
      <el-table-column label="时间" width="160">
        <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && list.length === 0" description="暂无通知" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { noticeList, noticeReadAll } from '../api'
import { fmtTime } from '../utils/format'

const user = JSON.parse(localStorage.getItem('campus_user') || '{}')
const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = await noticeList(user.id)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function readAll() {
  try {
    await noticeReadAll(user.id)
    ElMessage.success('已全部标记为已读')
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
</style>
