import path from 'path'
import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'
import postcssMpLocalBg from './scripts/postcss-mp-local-bg.js'
import viteMpLocalBg from './scripts/vite-mp-local-bg.js'

const rootDir = path.resolve(__dirname)
const backendTarget = 'http://127.0.0.1:9294'

export default defineConfig(() => ({
  plugins: [
    uni(),
    viteMpLocalBg({ root: rootDir }),
  ],
  css: {
    postcss: {
      plugins: [
        postcssMpLocalBg({ root: rootDir }),
      ],
    },
  },
  resolve: {
    alias: {
      // HBuilderX 项目内 uview-plus easycom 使用 uni_modules/ 前缀，CLI 需手动映射
      uni_modules: path.resolve(rootDir, 'uni_modules'),
    },
  },
  server: {
    port: 5173,
    // H5 开发代理：浏览器只访问 localhost:5173，由 Vite 转发到后端，避免跨域
    proxy: {
      '/sqx_fast': {
        target: backendTarget,
        changeOrigin: true,
      },
    },
  },
}))
