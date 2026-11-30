<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="hd">
          <div>
            <b>维修知识库</b>
            <span class="hint">工单完工后系统自动入库；也可由管理员手动维护</span>
          </div>
          <div class="ops">
            <el-input v-model="keyword" placeholder="搜索故障类型 / 描述 / 方案" clearable style="width:260px" @keyup.enter="load" />
            <el-button @click="load">搜索</el-button>
            <el-button v-if="isAdmin" type="primary" @click="openAdd">新增案例</el-button>
          </div>
        </div>
      </template>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="故障类型" width="110">
          <template #default="{ row }"><el-tag size="small">{{ row.faultType }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="faultDesc" label="故障现象" min-width="200" show-overflow-tooltip />
        <el-table-column prop="solveMethod" label="处理方案" min-width="260" show-overflow-tooltip />
        <el-table-column prop="refCount" label="引用次数" width="100" />
        <el-table-column label="入库时间" width="150">
          <template #default="{ row }">{{ fmtTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column v-if="isAdmin" label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" :title="form.id ? '编辑案例' : '新增案例'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="故障类型">
          <el-select v-model="form.faultType" style="width:200px">
            <el-option v-for="c in ['水电','网络','设备','保洁','其他']" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障现象">
          <el-input v-model="form.faultDesc" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="处理方案">
          <el-input v-model="form.solveMethod" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { knowledgeList, knowledgeSave, knowledgeDelete } from '../api'
import { fmtTime } from '../utils/format'

const user = JSON.parse(localStorage.getItem('campus_user') || '{}')
const isAdmin = user.role === 'ROLE_ADMIN'

const list = ref([])
const loading = ref(false)
const keyword = ref('')
const visible = ref(false)
const form = reactive({ id: null, faultType: '水电', faultDesc: '', solveMethod: '' })

async function load() {
  loading.value = true
  try {
    list.value = await knowledgeList(keyword.value)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, { id: null, faultType: '水电', faultDesc: '', solveMethod: '' })
  visible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  visible.value = true
}

async function save() {
  if (!form.faultDesc.trim() || !form.solveMethod.trim()) {
    ElMessage.warning('请填写完整')
    return
  }
  try {
    await knowledgeSave({ ...form })
    ElMessage.success('保存成功')
    visible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('确定删除该案例吗？', '提示', { type: 'warning' })
    await knowledgeDelete(row.id)
    ElMessage.success('已删除')
    load()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(load)
</script>

<style scoped>
.hd { display: flex; align-items: center; justify-content: space-between; }
.hint { font-size: 12px; color: #909399; margin-left: 10px; }
.ops { display: flex; gap: 8px; }
</style>
