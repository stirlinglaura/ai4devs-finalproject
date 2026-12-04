import { useState } from 'react';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { AvisoError } from '../compartido/Componentes';
import { useSesion } from '../auth/SesionContext';

/**
 * Login y registro en una sola pantalla (HU-01).
 *
 * 💡 Se alternan con una pestaña en vez de ser dos rutas distintas: quien se equivocó de modo
 *    no pierde lo que ya escribió.
 */
export function LoginPage({ modo: modoInicial = 'login' }: { modo?: 'login' | 'registro' }) {
  const { sesion, entrar, registrarse } = useSesion();
  const ubicacion = useLocation();
  const [modo, setModo] = useState(modoInicial);
  const [email, setEmail] = useState('');
  const [nombre, setNombre] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<unknown>(null);
  const [enviando, setEnviando] = useState(false);

  // Si ya hay sesión, no tiene sentido mostrar el login.
  if (sesion) {
    const destino = (ubicacion.state as { desde?: string } | null)?.desde ?? '/';
    return <Navigate to={destino} replace />;
  }

  async function enviar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setEnviando(true);
    try {
      if (modo === 'login') {
        await entrar(email, password);
      } else {
        await registrarse(email, nombre, password);
      }
    } catch (err) {
      setError(err);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main className="centrado">
      <div className="tarjeta tarjeta--angosta">
        <h1 className="marca">
          Raíz<span>A3</span>
        </h1>
        <p className="subtitulo">Resolver problemas con el método A3 Lean, sin saltearse el análisis.</p>

        <div className="pestanas">
          <button type="button" className={modo === 'login' ? 'activa' : ''} onClick={() => setModo('login')}>
            Entrar
          </button>
          <button type="button" className={modo === 'registro' ? 'activa' : ''} onClick={() => setModo('registro')}>
            Crear cuenta
          </button>
        </div>

        <form onSubmit={enviar}>
          <label>
            Email
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              required
            />
          </label>

          {modo === 'registro' && (
            <label>
              Nombre
              <input type="text" value={nombre} onChange={(e) => setNombre(e.target.value)} required />
            </label>
          )}

          <label>
            Contraseña
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete={modo === 'login' ? 'current-password' : 'new-password'}
              required
              minLength={modo === 'registro' ? 8 : undefined}
            />
          </label>

          <AvisoError error={error} />

          <button type="submit" className="boton boton--primario" disabled={enviando}>
            {enviando ? 'Un momento…' : modo === 'login' ? 'Entrar' : 'Crear cuenta y entrar'}
          </button>
        </form>

        {/* El backend en perfil demo crea estas cuentas (ver SeedIdentidadDemo). */}
        <details className="demo">
          <summary>Cuentas de demostración</summary>
          <p>
            Si el backend corre con el perfil <code>demo</code>, podés entrar con{' '}
            <code>ana@raiza3.demo</code> (autora) o <code>bruno@raiza3.demo</code> (facilitador).
            La contraseña de las dos es <code>raiza3demo</code>.
          </p>
          <p className="nota">
            Hacen falta dos cuentas distintas porque el método no permite que nadie facilite su
            propio A3: Ana lo escribe, Bruno lo cuestiona y lo cierra.
          </p>
        </details>

        <p className="pie">
          <Link to="/unirme">Tengo un código de invitación</Link>
        </p>
      </div>
    </main>
  );
}
