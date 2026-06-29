import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './assets/style.css'

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
app.mount('#app')

// Global image error fallback
document.addEventListener('error', (e) => {
  if (e.target.tagName === 'IMG') {
    e.target.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
    e.target.style.minHeight = '200px'
    e.target.style.display = 'flex'
    e.target.style.alignItems = 'center'
    e.target.style.justifyContent = 'center'
  }
}, true)
