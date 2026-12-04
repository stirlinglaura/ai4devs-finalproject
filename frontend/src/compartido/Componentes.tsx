import type { ReactNode } from 'react';
import { ErrorApi } from '../api/cliente';
import type { EstadoA3, Severidad } from '../api/tipos';

/**
 * Componentes chicos que se repiten en toda la aplicación.
 *
 * 💡 Están juntos en un archivo porque son de pocas líneas cada uno. Cuando alguno crezca o
 *    tenga estado propio, se muda a su archivo.
 */

/** Muestra un error de la API. Si trae faltantes o errores de campo, los lista. */
export function AvisoError({ error }: { error: unknown }) {
  if (!error) {
    return null;
  }

  const esApi = error instanceof ErrorApi;
  const mensaje = error instanceof Error ? error.message : String(error);
  const faltantes = esApi ? error.faltantes : [];
  const campos = esApi ? error.campos : [];
  const detalles = [...faltantes, ...campos];

  return (
    <div className={`aviso ${esApi && error.esConflicto ? 'aviso--conflicto' : 'aviso--error'}`} role="alert">
      <strong>{mensaje}</strong>
      {detalles.length > 0 && (
        <ul>
          {detalles.map((d) => (
            <li key={d}>{d}</li>
          ))}
        </ul>
      )}
      {esApi && error.esConflicto && (
        <p className="aviso__nota">
          Otra persona del equipo guardó cambios en este A3 mientras lo editabas. Recargá la
          página para ver su versión y no pisarle el trabajo.
        </p>
      )}
    </div>
  );
}

export function Cargando({ que = 'Cargando' }: { que?: string }) {
  return <p className="cargando">{que}…</p>;
}

export function Vacio({ children }: { children: ReactNode }) {
  return <p className="vacio">{children}</p>;
}

/** Etiqueta de estado del A3, con su color del ciclo PDCA. */
export function ChipEstado({ estado }: { estado: EstadoA3 }) {
  return <span className={`chip chip--${estado.toLowerCase()}`}>{nombreEstado(estado)}</span>;
}

export function ChipSeveridad({ severidad }: { severidad: Severidad }) {
  return <span className={`chip chip--sev-${severidad.toLowerCase()}`}>{severidad}</span>;
}

export function nombreEstado(estado: EstadoA3): string {
  switch (estado) {
    case 'BORRADOR':
      return 'Borrador';
    case 'ANALISIS':
      return 'Análisis';
    case 'IMPLEMENTACION':
      return 'Implementación';
    case 'SEGUIMIENTO':
      return 'Seguimiento';
    case 'CERRADO':
      return 'Cerrado';
  }
}

/** Qué etapa del PDCA es cada estado. Se muestra para que el método se aprenda usándolo. */
export function etapaPdca(estado: EstadoA3): string {
  switch (estado) {
    case 'BORRADOR':
    case 'ANALISIS':
      return 'PLAN · entender el problema y su causa';
    case 'IMPLEMENTACION':
      return 'DO · ejecutar las contramedidas';
    case 'SEGUIMIENTO':
      return 'CHECK · ¿funcionó?';
    case 'CERRADO':
      return 'ACT · estandarizar lo aprendido';
  }
}

export function fecha(iso: string | null): string {
  if (!iso) {
    return '—';
  }
  return new Date(iso).toLocaleDateString('es-UY', { day: '2-digit', month: '2-digit', year: 'numeric' });
}
