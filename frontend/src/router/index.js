import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'creators',
        name: 'Creators',
        component: () => import('@/views/Creators.vue'),
        meta: { title: '创作者' }
      },
      {
        path: 'creators/:id',
        name: 'CreatorDetail',
        component: () => import('@/views/CreatorDetail.vue'),
        meta: { title: '创作者详情' }
      },
      {
        path: 'works',
        name: 'Works',
        component: () => import('@/views/Works.vue'),
        meta: { title: '作品' }
      },
      {
        path: 'work/:id',
        name: 'WorkDetail',
        component: () => import('@/views/WorkDetail.vue'),
        meta: { title: '作品详情' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'my-follows',
        name: 'MyFollows',
        component: () => import('@/views/MyFollows.vue'),
        meta: { title: '我的关注', requiresAuth: true }
      },
      {
        path: 'my-purchases',
        name: 'MyPurchases',
        component: () => import('@/views/MyPurchases.vue'),
        meta: { title: '已购内容', requiresAuth: true }
      }
    ]
  },
  {
    path: '/creator',
    component: () => import('@/views/creator/CreatorLayout.vue'),
    meta: { requiresAuth: true, requiresCreator: true },
    children: [
      {
        path: 'dashboard',
        name: 'CreatorDashboard',
        component: () => import('@/views/creator/Dashboard.vue'),
        meta: { title: '数据看板' }
      },
      {
        path: 'works',
        name: 'CreatorWorks',
        component: () => import('@/views/creator/MyWorks.vue'),
        meta: { title: '我的作品' }
      },
      {
        path: 'work/create',
        name: 'CreateWork',
        component: () => import('@/views/creator/WorkEdit.vue'),
        meta: { title: '发布作品' }
      },
      {
        path: 'work/edit/:id',
        name: 'EditWork',
        component: () => import('@/views/creator/WorkEdit.vue'),
        meta: { title: '编辑作品' }
      },
      {
        path: 'fans',
        name: 'CreatorFans',
        component: () => import('@/views/creator/Fans.vue'),
        meta: { title: '粉丝管理' }
      },
      {
        path: 'income',
        name: 'CreatorIncome',
        component: () => import('@/views/creator/Income.vue'),
        meta: { title: '收入明细' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '管理后台' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'creators',
        name: 'AdminCreators',
        component: () => import('@/views/admin/CreatorAudit.vue'),
        meta: { title: '创作者审核' }
      },
      {
        path: 'works',
        name: 'AdminWorks',
        component: () => import('@/views/admin/WorksManage.vue'),
        meta: { title: '作品管理' }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/apply-creator',
    name: 'ApplyCreator',
    component: () => import('@/views/ApplyCreator.vue'),
    meta: { title: '申请成为创作者', requiresAuth: true }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 创作者平台` : '创作者平台'
  
  const user = store.state.user
  
  if (to.meta.requiresAuth && !user) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.requiresCreator && user && user.role !== 1) {
    next({ name: 'Home' })
    return
  }
  
  if (to.meta.requiresAdmin && user && user.role !== 2) {
    next({ name: 'Home' })
    return
  }
  
  next()
})

export default router
