import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
    history: createWebHistory((import.meta as any).env.BASE_URL),
    //置顶跳转
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  },
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    //登录页
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue'),
      meta: { requiresAuth: false }   // 登录页不需要鉴权
    },
    //用户首页
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/user/UserHome.vue'),
      meta: { requiresAuth: true }  // 需要鉴权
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
      component: () => import('../views/admin/AdminHome.vue'),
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
          component: () => import('../views/user/Notice.vue')
        },
        //便民指引（子）
        {
          path: 'guide',
          name: 'guide',
          component: () => import('../views/user/Guide.vue')
        },
        //公告（子）
        {
          path: 'announcement',
          name: 'announcement',
          component: () => import('../views/user/Announcement.vue')
        },
        //ai导航（子）
        {
          path: 'ai-nav',
          name: 'ai-nav',
          component: () => import('../views/user/AiNav.vue')
        },
        //个人中心（子）
        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/user/Profile.vue'),
          meta: { requiresAuth: true, role: 'USER' }
        },
        //账号设置（子）
        {
          path: 'settings',
          name: 'settings',
          component: () => import('../views/user/Settings.vue'),
          meta: { requiresAuth: true, role: 'USER' }
        }
      ],
      component: () => import('../components/Layout.vue')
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
