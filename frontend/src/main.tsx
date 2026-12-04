import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { App } from './App';
import { ProveedorSesion } from './auth/SesionContext';
import { ErrorApi } from './api/cliente';
import './index.css';

/**
 * El arranque de la aplicación.
 *
 * 📘 QUÉ HACE CADA ENVOLTORIO, de afuera hacia adentro:
 *      • QueryClientProvider — la caché de datos del servidor (React Query). Guarda las
 *        respuestas, evita pedir dos veces lo mismo y sabe cuándo algo quedó viejo.
 *      • BrowserRouter — traduce la URL del navegador a la pantalla que corresponde.
 *      • ProveedorSesion — quién está autenticado, disponible en cualquier componente.
 *
 * 💡 El reintento está apagado para los errores que no se arreglan reintentando: un 403 o un
 *    409 van a dar lo mismo tres veces, y mientras tanto la pantalla se queda colgada.
 */
const cliente = new QueryClient({
  defaultOptions: {
    queries: {
      retry: (intentos, error) => {
        if (error instanceof ErrorApi && error.status < 500) {
          return false;
        }
        return intentos < 2;
      },
      staleTime: 30_000,
      refetchOnWindowFocus: false,
    },
    mutations: { retry: false },
  },
});

createRoot(document.getElementById('raiz')!).render(
  <StrictMode>
    <QueryClientProvider client={cliente}>
      <BrowserRouter>
        <ProveedorSesion>
          <App />
        </ProveedorSesion>
      </BrowserRouter>
    </QueryClientProvider>
  </StrictMode>,
);
