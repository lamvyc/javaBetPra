import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    // Vite 代理：开发时把 /api 请求转发到后端，避免浏览器的跨域限制
    // 比如前端请求 /api/auth/login → 实际发到 http://localhost:8080/api/auth/login
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true  // 修改请求头里的 Origin，让后端以为请求来自 8080
      }
    }
  }
})
