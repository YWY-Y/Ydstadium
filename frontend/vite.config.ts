import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/notice': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/score': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/competition': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    }
  }
})
