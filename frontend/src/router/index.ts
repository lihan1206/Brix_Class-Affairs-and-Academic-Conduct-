import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue')
    },
    {
      path: '/',
      component: () => import('../views/Layout.vue'),
      children: [
        {
          path: '',
          name: 'dashboard',
          component: () => import('../views/Dashboard.vue')
        },
        {
          path: 'classes',
          name: 'classes',
          component: () => import('../views/ClassManagement.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'classes/:id',
          name: 'class-detail',
          component: () => import('../views/ClassDetail.vue')
        },
        {
          path: 'attendance',
          name: 'attendance',
          component: () => import('../views/Attendance.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'grades',
          name: 'grades',
          component: () => import('../views/Grades.vue')
        },
        {
          path: 'notifications',
          name: 'notifications',
          component: () => import('../views/Notifications.vue')
        },
        {
          path: 'class-committee',
          name: 'class-committee',
          component: () => import('../views/ClassCommittee.vue')
        },
        {
          path: 'class-meetings',
          name: 'class-meetings',
          component: () => import('../views/ClassMeetings.vue')
        },
        {
          path: 'class-address-book',
          name: 'class-address-book',
          component: () => import('../views/ClassAddressBook.vue')
        },
        {
          path: 'homework',
          name: 'homework',
          component: () => import('../views/Homework.vue')
        },
        {
          path: 'warning-rules',
          name: 'warning-rules',
          component: () => import('../views/WarningRules.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'academic-warnings',
          name: 'academic-warnings',
          component: () => import('../views/AcademicWarnings.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'system-management',
          name: 'system-management',
          component: () => import('../views/SystemManagement.vue'),
          meta: { roles: ['ADMIN'] }
        },
        {
          path: 'transactions',
          name: 'transactions',
          component: () => import('../views/TransactionManagement.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'publish-transaction',
          name: 'publish-transaction',
          component: () => import('../views/PublishTransaction.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'profile',
          name: 'profile',
          component: () => import('../views/Profile.vue')
        },
        {
          path: 'academic-dashboard',
          name: 'academic-dashboard',
          component: () => import('../views/AcademicDashboard.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'academic-analysis',
          name: 'academic-analysis',
          component: () => import('../views/AcademicAnalysis.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'affairs-analysis',
          name: 'affairs-analysis',
          component: () => import('../views/AffairsAnalysis.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        },
        {
          path: 'comprehensive-reports',
          name: 'comprehensive-reports',
          component: () => import('../views/ComprehensiveReports.vue'),
          meta: { roles: ['ADMIN', 'TEACHER'] }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('../views/NotFound.vue')
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  if (to.name !== 'login' && !userStore.isAuthenticated) {
    userStore.loadUser()
    if (!userStore.isAuthenticated) {
      next({ name: 'login' })
      return
    }
  }

  // Role-based access control
  if (to.meta.roles && userStore.user) {
    const roles = to.meta.roles as string[]
    if (!roles.includes(userStore.user.role)) {
      // Redirect to dashboard or a 403 page if user doesn't have permission
      // For now, redirect to dashboard
      next({ name: 'dashboard' })
      return
    }
  }

  next()
})

export default router
