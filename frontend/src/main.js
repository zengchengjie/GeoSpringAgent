import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import axios from 'axios'

// 配置axios默认值
axios.defaults.withCredentials = true

// 将axios添加到Vue原型中，方便全局使用
const app = createApp(App)
app.config.globalProperties.$axios = axios

app.use(store)
app.use(router)
app.use(ElementPlus)

app.mount('#app')
