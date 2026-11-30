import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    children: [
      { path: '', redirect: '/submit' },
      { path: 'submit', component: () => import('../views/SubmitOrder.vue'), meta: { title: '发起报修' } },
      { path: 'my-orders', component: () => import('../views/MyOrders.vue'), meta: { title: '我的工单' } },
      { path: 'repair', component: () => import('../views/RepairTasks.vue'), meta: { title: '维修任务' } },
      { path: 'admin-orders', component: () => import('../views/AdminOrders.vue'), meta: { title: '工单调度' } },
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '统计看板' } },
      { path: 'knowledge', component: () => import('../views/Knowledge.vue'), meta: { title: '知识库' } },
      { path: 'users', component: () => import('../views/Users.vue'), meta: { title: '用户管理' } },
      { path: 'notices', component: () => import('../views/Notices.vue'), meta: { title: '消息通知' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('campus_user')
  if (to.path !== '/login' && !user) {
    next('/login')
  } else {
    next()
  }
})

export default router
