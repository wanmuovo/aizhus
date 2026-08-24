import { createRouter, createWebHistory } from 'vue-router'
import BackendLayout from '@/components/BackendLayout.vue'
import AuthLayout from '@/components/AuthLayout.vue'
import FrontendLayout from '@/components/FrontendLayout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: FrontendLayout,
      children: [
        {
          path: '',
          component: () => import('@/views/home.vue'),
        },
        {
          path: 'consultation',
          component: () => import('@/views/consultation.vue'),
          meta: { title: '咨询咨询' }
        },
        {
          path: 'emotion-diary',
          component: () => import('@/views/emotion.vue'),
          meta: { title: '情绪日志' }
        },
        {
          path: 'knowledge',
          component: () => import('@/views/knowledge.vue'),
          meta: { title: '知识库' }
        },
        {
          path: 'knowledge/article/:id',
          component: () => import('@/views/articleDetail.vue'),
        }
      ]
    },
    {
      path: '/back',
      component: BackendLayout,
      children: [
        {
          path: '',
          redirect: '/back/dashboard'
        },
        {
          path: 'dashboard',
          component: () => import('@/views/dashboard.vue'),
          meta: { title: '数据分析', icon: 'PieChart' }
        },
        {
          path: 'document',
          component: () => import('@/views/Document.vue'),
          meta: { title: '知识文章', icon: 'ChatLineSquare' }
        },
        {
          path: 'consultations',
          component: () => import('@/views/consultations.vue'),
          meta: { title: '咨询记录', icon: 'Message' }
        },
        {
          path: 'emotional',
          component: () => import('@/views/emotional.vue'),
          meta: { title: '情绪日志', icon: 'User' }
        }
      ]
    },
    {
      path: '/auth',
      component: AuthLayout,
      children: [
        {
          path: 'login',
          component: () => import('@/views/login.vue'),
          meta: { title: '登录' }
        },
        {
          path: 'register',
          component: () => import('@/views/register.vue'),
          meta: { title: '注册' }
        }
      ]
    }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')
  let userInfo = null
  if (userInfoStr) {
    try {
      userInfo = JSON.parse(userInfoStr)
    } catch (e) {
      userInfo = null
    }
  }

  // 白名单：登录、注册页面直接放行
  if (to.path.startsWith('/auth')) {
    if (token && userInfo && to.path === '/auth/login') {
      if (userInfo.userType === 2) {
        return next('/back/dashboard')
      }
      return next('/')
    }
    return next()
  }

  // 后台路由需要鉴权
  if (to.path.startsWith('/back')) {
    if (!token || !userInfo) {
      return next('/auth/login')
    }
    if (userInfo.userType === 2) {
      return next()
    }
    return next('/')
  }

  // 前台页面直接放行
  next()
})

export default router
