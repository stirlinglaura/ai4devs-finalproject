import { Link, Navigate, Route, Routes } from 'react-router-dom';
import { useSesion } from './auth/SesionContext';
import { EditorA3Page } from './paginas/EditorA3Page';
import { EquipoPage } from './paginas/EquipoPage';
import { EquiposPage } from './paginas/EquiposPage';
import { LoginPage } from './paginas/LoginPage';
import { UnirmePage } from './paginas/UnirmePage';
import type { ReactNode } from 'react';

/**
 * Las rutas de la aplicación.
 *
 * 📘 QUÉ ES UNA "RUTA PROTEGIDA": una pantalla que no tiene sentido sin saber quién sos. En vez
 *    de que cada página controle si hay sesión, se envuelve con <Protegida>, que redirige al
 *    login cuando no hay. Un solo lugar que decide, en vez de la misma pregunta repetida en
 *    cinco páginas.
 *
 * 🔒 Esto es comodidad de interfaz, NO seguridad: la autorización de verdad la hace el backend
 *    en cada caso de uso (verifica que seas miembro del equipo dueño del A3). Si alguien
 *    escribe la URL de un A3 ajeno, el backend contesta 403 aunque el frontend lo deje pasar.
 */
function Protegida({ children }: { children: ReactNode }) {
  const { sesion } = useSesion();
  return sesion ? <>{children}</> : <Navigate to="/login" replace />;
}

export function App() {
  const { sesion, salir } = useSesion();

  return (
    <div className="app">
      <header className="barra">
        <Link to="/" className="marca">
          Raíz<span>A3</span>
        </Link>
        {sesion && (
          <div className="barra__derecha">
            <span className="meta">{sesion.nombre}</span>
            <Link to="/unirme" className="boton boton--chico">
              Unirme a un equipo
            </Link>
            <button type="button" className="boton boton--chico" onClick={salir}>
              Salir
            </button>
          </div>
        )}
      </header>

      <Routes>
        <Route path="/login" element={sesion ? <Navigate to="/" replace /> : <LoginPage />} />
        <Route path="/registro" element={sesion ? <Navigate to="/" replace /> : <LoginPage modo="registro" />} />
        <Route
          path="/"
          element={
            <Protegida>
              <EquiposPage />
            </Protegida>
          }
        />
        <Route
          path="/equipos/:equipoId"
          element={
            <Protegida>
              <EquipoPage />
            </Protegida>
          }
        />
        <Route
          path="/informes/:informeId"
          element={
            <Protegida>
              <EditorA3Page />
            </Protegida>
          }
        />
        <Route
          path="/unirme"
          element={
            <Protegida>
              <UnirmePage />
            </Protegida>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </div>
  );
}
