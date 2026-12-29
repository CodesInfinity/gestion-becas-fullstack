import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Configuración de Vite con proxy en desarrollo:
// cualquier petición a /api/* se reenvía al backend en Spring Boot (puerto 8080),
// evitando problemas de CORS y replicando cómo Nginx o un API Gateway enrutan en producción.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})