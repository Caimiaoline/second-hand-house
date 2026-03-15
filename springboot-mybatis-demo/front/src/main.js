import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
// 引入全局css
import '@/assets/css/global.css'
// 引入element-plus
import ElementPlus from 'element-plus'
// 引入element-plus相关样式
import 'element-plus/dist/index.css'
// import 'element-plus/theme-chalk/index.css';
// import 'element-plus/lib/theme-chalk/index.css';
// 使用组件
createApp(App).use(store).use(router).use(ElementPlus).mount('#app')

