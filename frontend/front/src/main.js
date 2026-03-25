import { createSSRApp } from 'vue'
import App from './App.vue'
import request from './utils/request.js'

export function createApp() {
	const app = createSSRApp(App)
	
	// 全局挂载请求工具
	app.config.globalProperties.$http = request
	
	return {
		app
	}
}
