<template>
  <div class="layout">
    <header class="header">
      <div class="logo">
        <span class="dot"></span>
        校园智能工单运维平台
        <span class="badge">微服务 + AI</span>
      </div>
      <div class="right">
        <span class="role">{{ roleName }}</span>
        <span class="name">{{ user.realName }}</span>
        <el-button link type="primary" @click="logout">退出</el-button>
      </div>
    </header>

    <nav class="nav">
      <router-link v-for="m in menus" :key="m.path" :to="m.path" class="nav-item"
                   :class="{ active: $route.path === m.path }">
        {{ m.title }}
      </router-link>
    </nav>

    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('campus_user') || '{}')

const roleMap = {
  ROLE_USER: '普通用户',
  ROLE_REPAIR: '维修人员',
  ROLE_ADMIN: '系统管理员'
}
const roleName = computed(() => roleMap[user.role] || '访客')

const allMenus = [
  { path: '/submit', title: '发起报修', roles: ['ROLE_USER'] },
  { path: '/my-orders', title: '我的工单', roles: ['ROLE_USER'] },
  { path: '/repair', title: '维修任务', roles: ['ROLE_REPAIR'] },
  { path: '/admin-orders', title: '工单调度', roles: ['ROLE_ADMIN'] },
  { path: '/dashboard', title: '统计看板', roles: ['ROLE_ADMIN'] },
  { path: '/knowledge', title: '知识库', roles: ['ROLE_ADMIN', 'ROLE_REPAIR'] },
  { path: '/users', title: '用户管理', roles: ['ROLE_ADMIN'] },
  { path: '/notices', title: '消息通知', roles: ['ROLE_USER', 'ROLE_REPAIR', 'ROLE_ADMIN'] }
]

const menus = computed(() => allMenus.filter(m => m.roles.includes(user.role)))

function logout() {
  localStorage.removeItem('campus_user')
  router.push('/login')
}
</script>

<style scoped>
.header { height: 60px; background: #1f4e79; color: #fff; display: flex;
  align-items: center; justify-content: space-between; padding: 0 24px; }
.logo { font-size: 18px; font-weight: 600; display: flex; align-items: center; gap: 8px; }
.dot { width: 10px; height: 10px; border-radius: 50%; background: #67c23a; }
.badge { font-size: 11px; font-weight: normal; background: rgba(255,255,255,.18);
  padding: 2px 8px; border-radius: 10px; }
.right { display: flex; align-items: center; gap: 14px; font-size: 13px; }
.role { background: rgba(255,255,255,.15); padding: 2px 10px; border-radius: 10px; }
.nav { display: flex; gap: 4px; background: #fff; padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,.06); overflow-x: auto; }
.nav-item { padding: 14px 18px; font-size: 14px; color: #303133; text-decoration: none;
  border-bottom: 2px solid transparent; white-space: nowrap; }
.nav-item.active { color: #1f4e79; border-bottom-color: #1f4e79; font-weight: 600; }
.main { padding: 20px 24px 40px; max-width: 1240px; margin: 0 auto; }
</style>
