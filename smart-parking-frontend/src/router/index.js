import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import ParkingSpaceView from '../views/ParkingSpaceView.vue'
import ParkingRecordView from '../views/ParkingRecordView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/dashboard',
    },
    {
      path: '/dashboard',
      name: 'dashboard',
      component: DashboardView,
    },
    {
      path: '/parking-space',
      name: 'parking-space',
      component: ParkingSpaceView,
    },
    {
      path: '/parking-record',
      name: 'parking-record',
      component: ParkingRecordView,
    },
    {
      path: '/export',
      name: 'Export',
      component: () => import('../views/ExportView.vue')
    },
    {
      path: '/finance',
      name: 'Finance',
      component: () => import('../views/FinanceView.vue')
    }
  ],
})

export default router