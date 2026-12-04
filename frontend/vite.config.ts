import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// 💡 Si el backend corre en otro puerto (por ejemplo porque el 8080 está ocupado), se le pasa
//    por variable de entorno: RAIZA3_API=http://localhost:8081 npm run dev
// 💡 Se lee por globalThis y no con `process.env` directo porque este proyecto no tiene
//    instalados los tipos de Node (@types/node); así el chequeo de tipos pasa igual.
const entorno = (globalThis as { process?: { env?: Record<string, string | undefined> } }).process?.env;
const backend = entorno?.RAIZA3_API ?? 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // 📘 EL PROXY: en desarrollo el frontend corre en :5173 y el backend en :8080.
    //    Con este proxy, el navegador pide a /api/... (su propio origen) y Vite lo reenvía al
    //    backend. Ventaja: el código del cliente usa rutas relativas, las mismas que va a usar
    //    en producción, donde Spring Boot sirve el frontend compilado (ADR-009) y no hay dos
    //    orígenes. Así no hay una URL de desarrollo distinta esparcida por el código.
    proxy: {
      '/api': {
        target: backend,
        changeOrigin: true,
      },
    },
  },
  build: {
    // ⏳ ENTREGA 2: este directorio se copia dentro del jar de Spring Boot
    //    (src/main/resources/static) en el build multi-etapa del Dockerfile.
    outDir: 'dist',
  },
});
