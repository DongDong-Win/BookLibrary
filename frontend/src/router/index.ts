import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    //用户首页
    {
      path: '/',
      name: 'home',
      component: () => import('../views/UserHome.vue'),
      meta: { requiresAuth: false }
    },
    //登录页
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue')
    },
    //注册页
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/Register.vue')
    },
    //管理员首页
    {
      path: '/admin',
      name: 'admin-home',
      component: () => import('../views/AdminHome.vue'),
      meta: { requiresAuth: true, role: 'ADMIN' }
    },
    //用户功能页（父）
    {
      path: '/layout',
      name: 'layout',
      children: [
        //入馆须知（子）
        {
          path: 'notice',
          name: 'notice',
          component: () => import('../views/Notice.vue')
        },
        //便民指引（子）
        {
          path: 'guide',
          name: 'guide',
          component: () => import('../views/Guide.vue')
        },
        //公告（子）
        {
          path: 'announcement',
          name: 'announcement',
          component: () => import('../views/Announcement.vue')
        },
        //ai导航（子）
        {
          path: 'ai-nav',
          name: 'ai-nav',
          component: () => import('../views/AiNav.vue')
        },
        //个人中心（子）
        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/Profile.vue'),
          meta: { requiresAuth: true, role: 'USER' }
        },
        //账号设置（子）
        {
          path: 'settings',
          name: 'settings',
          component: () => import('../views/Settings.vue'),
          meta: { requiresAuth: true, role: 'USER' }
        }
      ],
      component: () => import('../views/Layout.vue')
    },
    //404页面
    {
      path: '/:404',
      name: 'not-found',
      component: () => import('../views/404.vue'),
      meta: { requiresAuth: false }
    },
    //通配符路由，重定向到404（错误地址统一返回404页面）
    {
      path: '/:pathMatch(.*)*',
      redirect: '/404',
    }
  ]
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.meta.role && userStore.role !== to.meta.role) {
    if (userStore.role === 'ADMIN') next('/admin')
    else if (userStore.role === 'USER') next('/')
    else next('/login')
  } else {
    next()
  }
})

export default router
