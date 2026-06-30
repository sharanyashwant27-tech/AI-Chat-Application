import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8082',
    },
  },
  build: {
    outDir: process.env.BACKEND_STATIC_DIR
      ? path.resolve(process.env.BACKEND_STATIC_DIR)
      : 'dist',
    emptyOutDir: true,
  },
});
