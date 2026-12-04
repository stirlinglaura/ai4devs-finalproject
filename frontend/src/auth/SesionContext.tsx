import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from 'react';
import { api, borrarSesion, guardarSesion, leerSesion } from '../api/cliente';
import type { Sesion } from '../api/tipos';

/**
 * Quién está usando la aplicación, disponible en cualquier componente.
 *
 * 📘 Es el equivalente en el frontend del puerto UsuarioActual del backend: un solo lugar que
 *    sabe quién está autenticado, para que ningún componente lea localStorage por su cuenta.
 *
 * 💡 El estado arranca leyendo localStorage: si la persona recarga la página, sigue adentro.
 */
interface ValorSesion {
  sesion: Sesion | null;
  entrar: (email: string, password: string) => Promise<void>;
  registrarse: (email: string, nombre: string, password: string) => Promise<void>;
  salir: () => void;
}

const Contexto = createContext<ValorSesion | null>(null);

export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [sesion, setSesion] = useState<Sesion | null>(() => leerSesion());

  const entrar = useCallback(async (email: string, password: string) => {
    const nueva = await api.login(email, password);
    guardarSesion(nueva);
    setSesion(nueva);
  }, []);

  const registrarse = useCallback(async (email: string, nombre: string, password: string) => {
    const nueva = await api.registro(email, nombre, password);
    guardarSesion(nueva);
    setSesion(nueva);
  }, []);

  const salir = useCallback(() => {
    borrarSesion();
    setSesion(null);
  }, []);

  const valor = useMemo(() => ({ sesion, entrar, registrarse, salir }), [sesion, entrar, registrarse, salir]);
  return <Contexto.Provider value={valor}>{children}</Contexto.Provider>;
}

export function useSesion(): ValorSesion {
  const valor = useContext(Contexto);
  if (!valor) {
    throw new Error('useSesion se usó fuera de ProveedorSesion.');
  }
  return valor;
}
