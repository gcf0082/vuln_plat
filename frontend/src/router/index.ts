import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/projects',
    name: 'Projects',
    component: () => import('@/views/Projects.vue')
  },
  {
    path: '/projects/create',
    name: 'CreateProject',
    component: () => import('@/views/ProjectForm.vue')
  },
  {
    path: '/projects/:id',
    name: 'ProjectDetail',
    component: () => import('@/views/ProjectDetail.vue')
  },
  {
    path: '/projects/:id/edit',
    name: 'EditProject',
    component: () => import('@/views/ProjectForm.vue')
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
    component: () => import('@/views/Reviews.vue')
  },
  {
    path: '/my-vulnerabilities',
    name: 'MyVulnerabilities',
    component: () => import('@/views/MyVulnerabilities.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
