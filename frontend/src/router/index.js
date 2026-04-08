import Vue from 'vue'
import VueRouter from 'vue-router'
import Login from '../views/Login.vue'
import BookmarkManager from '../views/BookmarkManager.vue'
import UserManagement from '../views/UserManagement.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'BookmarkManager',
    component: BookmarkManager,
    meta: { requiresAuth: true }
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: UserManagement,
    meta: { requiresAuth: true, requiresAdmin: true }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  
  if (to.meta.requiresAuth && !token) {
    // 需要认证但没有token，跳转到登录页
    next('/login')
  } else if (to.meta.requiresAdmin && role !== 'ADMIN') {
    // 需要管理员权限但不是管理员
    next('/')
  } else if (to.path === '/login' && token) {
    // 已登录但访问登录页，跳转到主页
    next('/')
  } else {
    next()
  }
})

export default router
