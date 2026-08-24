import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(process.cwd(), 'src'),
    }
  },
  server:{
    proxy:{
      '/api':{
        target:'http://159.75.169.224:1235',
        changeOrigin:true
      },
      '/files':{
        target:'http://159.75.169.224:1235',
        changeOrigin:true
      },
      '/upload':{
        target:'http://159.75.169.224:1235',
        changeOrigin:true
      }
    }
  }
})
