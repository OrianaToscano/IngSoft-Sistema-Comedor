import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

export default defineConfig({
    plugins: [react()],
    resolve: {
        alias: {
            '@': path.resolve(__dirname, './src'),
        },
    },
    test: {
        environment: 'happy-dom',
        setupFiles: ['./src/__tests__/setupTests.ts'],
        globals: true,  // <- AÑADE ESTA LÍNEA
    },
})