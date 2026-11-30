<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="hd">
          <b>用户与权限管理</b>
          <el-button type="primary" @click="openAdd">新增用户</el-button>
        </div>
      </template>

      <el-table :data="list" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="账号" width="120" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <el-tag size="small" :type="roleType(row.role)">{{ roleLabel(row.role) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系方式" width="140" />
        <el-table-column prop="dept" label="所属部门 / 校区" min-width="160" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="toggle(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="visible" title="新增用户" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="账号"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:220px">
            <el-option label="普通用户" value="ROLE_USER" />
            <el-option label="维修人员" value="ROLE_REPAIR" />
            <el-option label="管理员" value="ROLE_ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="部门/校区"><el-input v-model="form.dept" /></el-form-item>
        <el-form-item label="初始密码"><el-input v-model="form.password" placeholder="默认 123456" /></el-form-item>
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
import { userList, userSave, userUpdate, userDelete } from '../api'

const list = ref([])
const loading = ref(false)
const visible = ref(false)
const form = reactive({ username: '', realName: '', role: 'ROLE_USER', phone: '', dept: '', password: '123456' })

const roleLabel = r => ({ ROLE_USER: '普通用户', ROLE_REPAIR: '维修人员', ROLE_ADMIN: '管理员' }[r] || r)
const roleType = r => ({ ROLE_USER: 'info', ROLE_REPAIR: 'warning', ROLE_ADMIN: 'success' }[r] || '')

async function load() {
  loading.value = true
  try {
    list.value = await userList()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function openAdd() {
  Object.assign(form, { username: '', realName: '', role: 'ROLE_USER', phone: '', dept: '', password: '123456' })
  visible.value = true
}

async function save() {
  if (!form.username.trim()) {
    ElMessage.warning('请填写账号')
    return
  }
  try {
    await userSave({ ...form })
    ElMessage.success('新增成功')
    visible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function toggle(row) {
  try {
    await userUpdate({ id: row.id, status: row.status === 1 ? 0 : 1 })
    ElMessage.success('已更新状态')
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除用户 ${row.realName} 吗？`, '提示', { type: 'warning' })
    await userDelete(row.id)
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
</style>
