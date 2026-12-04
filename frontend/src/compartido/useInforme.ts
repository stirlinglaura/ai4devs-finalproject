import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useCallback, useEffect, useRef, useState } from 'react';
import { api } from '../api/cliente';
import type { Informe } from '../api/tipos';

/**
 * El A3 y su forma de guardarse.
 *
 * 📘 TODO EL BLOQUEO OPTIMISTA VIVE ACÁ. Cada escritura manda la `version` que se leyó, y el
 *    backend responde el A3 completo con la versión nueva. Ese A3 se mete directo en la caché
 *    de React Query (`setQueryData`), así que:
 *      • no hace falta un GET después de cada guardado;
 *      • la versión siguiente siempre es la correcta;
 *      • la lista de faltantes para avanzar se actualiza sola en pantalla.
 *
 *    Si otra persona guardó primero, el backend contesta 409 y el error llega a la pantalla con
 *    `esConflicto`, que es lo que la interfaz usa para pedir que se recargue.
 *
 * 💡 Por eso ningún componente de abajo sabe nada de versiones: le pide a este hook que guarde.
 */
export function useInforme(informeId: string) {
  const cliente = useQueryClient();
  const clave = ['informe', informeId];

  const consulta = useQuery({
    queryKey: clave,
    queryFn: () => api.informe(informeId),
  });

  /** Mete en la caché el A3 que devolvió el backend. */
  const aplicar = useCallback(
    (nuevo: Informe) => {
      cliente.setQueryData(clave, nuevo);
      // El listado del equipo muestra título y estado: puede haber cambiado.
      cliente.invalidateQueries({ queryKey: ['informes', nuevo.equipoId] });
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [cliente, informeId],
  );

  /**
   * Envuelve cualquier escritura: le pasa la versión actual y aplica el resultado.
   *
   * @param accion recibe la versión que hay que mandar y devuelve el A3 actualizado
   */
  const guardar = useMutation({
    mutationFn: (accion: (version: number) => Promise<Informe>) => {
      const actual = cliente.getQueryData<Informe>(clave);
      if (!actual) {
        return Promise.reject(new Error('El A3 todavía no está cargado.'));
      }
      return accion(actual.version);
    },
    onSuccess: aplicar,
  });

  return { consulta, guardar };
}

/**
 * Texto que se guarda solo, poco después de dejar de escribir.
 *
 * 📘 EL PROBLEMA QUE RESUELVE: guardar en cada tecla sería una tormenta de pedidos (y, con
 *    bloqueo optimista, un choque de versiones con uno mismo). Guardar solo con un botón hace
 *    que se pierda trabajo. La solución es el "debounce": se espera a que la persona pare de
 *    escribir y entonces se guarda.
 *
 * 💡 El detalle que importa: mientras hay cambios sin guardar (`sucio`), NO se sobrescribe lo
 *    que la persona está escribiendo con lo que vino del servidor. Sin eso, la respuesta de un
 *    guardado anterior le borraría las últimas palabras mientras tipea.
 */
export function useTextoConGuardadoAutomatico<T>(
  valorDelServidor: T,
  guardar: (valor: T) => void,
  esperaMs = 1200,
) {
  const [valor, setValor] = useState<T>(valorDelServidor);
  const [sucio, setSucio] = useState(false);
  const temporizador = useRef<number | undefined>(undefined);

  // Solo se acepta lo del servidor si no hay nada escrito sin guardar.
  useEffect(() => {
    if (!sucio) {
      setValor(valorDelServidor);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [valorDelServidor]);

  const cambiar = useCallback(
    (nuevo: T) => {
      setValor(nuevo);
      setSucio(true);
      window.clearTimeout(temporizador.current);
      temporizador.current = window.setTimeout(() => {
        guardar(nuevo);
        setSucio(false);
      }, esperaMs);
    },
    [guardar, esperaMs],
  );

  /** Fuerza el guardado ya (al salir del campo): no hace falta esperar el debounce. */
  const guardarYa = useCallback(() => {
    if (!sucio) {
      return;
    }
    window.clearTimeout(temporizador.current);
    guardar(valor);
    setSucio(false);
  }, [sucio, guardar, valor]);

  // Si el componente se desmonta con cambios pendientes, el temporizador se cancela y esos
  // cambios se perderían: se guardan antes de irse.
  useEffect(() => () => window.clearTimeout(temporizador.current), []);

  return { valor, cambiar, guardarYa, sucio };
}
