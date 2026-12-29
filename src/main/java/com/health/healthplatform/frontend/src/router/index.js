import { createRouter, createWebHistory } from 'vue-router'
import HealthMap from '../views/HealthMap.vue'
import RouteMap from '../views/RouteMap.vue'
import RiskAlert from '../views/RiskAlert.vue'
import Emergency from '../views/Emergency.vue'
import MedicalService from '../views/MedicalService.vue'
import PersonalCenter from '../views/PersonalCenter.vue'
import AdminRisk from '../views/AdminRisk.vue'

const routes = [
  {
    path: '/',
    redirect: '/health-map'
  },
  {
    path: '/health-map',
    name: 'HealthMap',
    component: HealthMap
  },
  {
    path: '/route',
    name: 'RouteMap',
    component: RouteMap
  },
  {
    path: '/risk-alert',
    name: 'RiskAlert',
    component: RiskAlert
  },
  {
    path: '/emergency',
    name: 'Emergency',
    component: Emergency
  },
  {
    path: '/medical-service',
    name: 'MedicalService',
    component: MedicalService
  },
  {
    path: '/personal-center',
    name: 'PersonalCenter',
    component: PersonalCenter
  },
  {
    path: '/admin/risk',
    name: 'AdminRisk',
    component: AdminRisk
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router

