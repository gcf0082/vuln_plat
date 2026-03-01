import { config } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import ElementPlus from 'element-plus'

const pinia = createPinia()

const router = createRouter({
  history: createWebHistory(),
  routes: []
})

config.global.plugins.push(pinia)
config.global.plugins.push(router)
config.global.plugins.push(ElementPlus)
