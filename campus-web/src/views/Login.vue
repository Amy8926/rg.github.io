<template>
  <div class="login-page">
    <div class="login-card">
      <h2>校园智能工单运维平台</h2>
      <p class="sub">基于微服务与 AI 辅助 · 毕业设计演示系统</p>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.username" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="doLogin">登 录</el-button>
      </el-form>

      <div class="tips">
        <div class="tip-title">测试账号（密码均为 123456）</div>
        <div class="tip-row">
          <el-tag size="small" type="info" @click="fill('student')">普通用户 student</el-tag>
          <el-tag size="small" type="warning" @click="fill('repair01')">维修人员 repair01</el-tag>
          <el-tag size="small" type="success" @click="fill('admin')">管理员 admin</el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'student', password: '123456' })

function fill(name) {
  form.username = name
  form.password = '123456'
}

async function doLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const user = await login(form)
    localStorage.setItem('campus_user', JSON.stringify(user))
    ElMessage.success('登录成功：' + user.realName)
    router.push(user.role === 'ROLE_ADMIN' ? '/admin-orders'
      : user.role === 'ROLE_REPAIR' ? '/repair' : '/submit')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page { height: 100vh; display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #1f4e79 0%, #2e86c1 100%); }
.login-card { width: 420px; background: #fff; padding: 36px 40px; border-radius: 12px;
  box-shadow: 0 12px 32px rgba(0,0,0,.18); }
h2 { margin: 0 0 6px; font-size: 24px; color: #1f2d3d; text-align: center; }
.sub { margin: 0 0 26px; font-size: 12px; color: #909399; text-align: center; }
.tips { margin-top: 22px; border-top: 1px dashed #ebeef5; padding-top: 16px; }
.tip-title { font-size: 12px; color: #909399; margin-bottom: 8px; }
.tip-row { display: flex; gap: 8px; flex-wrap: wrap; }
.tip-row .el-tag { cursor: pointer; }
</style>
