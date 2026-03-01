import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/projects',
    name: 'Projects',
    component: () => import('@/views/Projects.vue')
  },
  {
    path: '/projects/create',
    name: 'CreateProject',
    component: () => import('@/views/ProjectForm.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/projects/:id',
    name: 'ProjectDetail',
    component: () => import('@/views/ProjectDetail.vue')
  },
  {
    path: '/projects/:id/edit',
    name: 'EditProject',
    component: () => import('@/views/ProjectForm.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/vulnerabilities',
    name: 'Vulnerabilities',
    component: () => import('@/views/Vulnerabilities.vue')
  },
  {
    path: '/vulnerabilities/:id',
    name: 'VulnerabilityDetail',
    component: () => import('@/views/VulnerabilityDetail.vue')
  },
  {
    path: '/vulnerabilities/create',
    name: 'CreateVulnerability',
    component: () => import('@/views/VulnerabilityForm.vue')
  },
  {
    path: '/vulnerabilities/:id/edit',
    name: 'EditVulnerability',
    component: () => import('@/views/VulnerabilityForm.vue')
  },
  {
    path: '/reviews',
    name: 'Reviews',
    component: () => import('@/views/Reviews.vue'),
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/my-vulnerabilities',
    name: 'MyVulnerabilities',
    component: () => import('@/views/MyVulnerabilities.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
