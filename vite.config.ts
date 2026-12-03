import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    strictPort: true,
    cors: true,
    hmr: { host: 'localhost' },
    headers: { 'X-Frame-Options': 'ALLOWALL' }
  },
  preview: {
    host: '0.0.0.0',
    port: 4173,
    cors: true,
    headers: { 'X-Frame-Options': 'ALLOWALL' }
  },
  build: { outDir: 'dist', sourcemap: false },
})
