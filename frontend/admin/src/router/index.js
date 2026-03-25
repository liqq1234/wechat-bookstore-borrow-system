import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../views/layout/index.vue'),
    redirect: '/yonghu',
    children: [
      {
        path: 'updatePassword',
        name: 'UpdatePassword',
        component: () => import('../views/update-password.vue'),
        meta: { title: '修改密码' }
      },
      {
        path: 'center',
        name: 'Center',
        component: () => import('../views/center.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/modules/users/list.vue'),
        meta: { title: '管理员管理' }
      },
      {
        path: 'yonghu',
        name: 'Yonghu',
        component: () => import('../views/modules/yonghu/list.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'rechargeRecord',
        name: 'RechargeRecord',
        component: () => import('../views/modules/rechargeRecord/list.vue'),
        meta: { title: '充值记录管理' }
      },
      {
        path: 'tushu',
        name: 'Tushu',
        component: () => import('../views/modules/tushu/list.vue'),
        meta: { title: '图书管理' }
      },
      {
        path: 'news',
        name: 'News',
        component: () => import('../views/modules/news/list.vue'),
        meta: { title: '公告信息管理' }
      },
      {
        path: 'dictionaryNews',
        name: 'DictionaryNews',
        component: () => import('../views/modules/dictionary/list.vue'),
        meta: { title: '公告类型管理' }
      },
      {
        path: 'dictionaryTushu',
        name: 'DictionaryTushu',
        component: () => import('../views/modules/dictionary/list.vue'),
        meta: { title: '图书类型管理' }
      },
      {
        path: 'forum',
        name: 'Forum',
        component: () => import('../views/modules/forum/list.vue'),
        meta: { title: '论坛信息管理' }
      },
      {
        path: 'borrowRecord',
        name: 'BorrowRecord',
        component: () => import('../views/modules/borrowRecord/list.vue'),
        meta: { title: '图书借阅管理' }
      },
      {
        path: 'tushuOrder',
        name: 'TushuOrder',
        component: () => import('../views/modules/tushuOrder/list.vue'),
        meta: { title: '图书订单管理' }
      },
      {
        path: 'tushuCollection',
        name: 'TushuCollection',
        component: () => import('../views/modules/tushuCollection/list.vue'),
        meta: { title: '图书收藏管理' }
      },
      {
        path: 'tushuLiuyan',
        name: 'TushuLiuyan',
        component: () => import('../views/modules/tushuLiuyan/list.vue'),
        meta: { title: '图书留言管理' }
      },
      {
        path: 'config',
        name: 'Config',
        component: () => import('../views/modules/config/list.vue'),
        meta: { title: '轮播图管理' }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/Home.vue') // Placeholder 404
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('Token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
