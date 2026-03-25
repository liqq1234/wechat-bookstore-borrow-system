import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import { createPinia } from 'pinia'

import http from './utils/http'
import storage from './utils/storage'
import base from './utils/base'
import api from './utils/api'
import * as validate from './utils/validate'
import { isAuth, getCurDate, getCurDateTime } from './utils/utils'

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局属性
app.config.globalProperties.$http = http
app.config.globalProperties.$storage = storage
app.config.globalProperties.$base = base.get()
app.config.globalProperties.$api = api
app.config.globalProperties.$validate = validate
app.config.globalProperties.isAuth = isAuth
app.config.globalProperties.getCurDate = getCurDate
app.config.globalProperties.getCurDateTime = getCurDateTime

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

app.mount('#app')
