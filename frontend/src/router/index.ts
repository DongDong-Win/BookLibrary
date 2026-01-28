import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/UserHome.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue')
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/Register.vue')
    },
    {
      path: '/notice',
      name: 'notice',
      component: () => import('../views/Notice.vue')
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('../views/Profile.vue'),
      meta: { requiresAuth: true, role: 'USER' }
    },
    {
      path: '/settings',
      name: 'settings',
      component: () => import('../views/Settings.vue'),
      meta: { requiresAuth: true, role: 'USER' }
    },
    {
      path: '/admin',
      name: 'admin-home',
      component: () => import('../views/AdminHome.vue'),
      meta: { requiresAuth: true, role: 'ADMIN' }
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
