import { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { api } from '../api/cliente';
import type { Informe, Observacion, Revision, Seccion } from '../api/tipos';
import { AvisoError, ChipSeveridad } from '../compartido/Componentes';

/**
 * El coach de método (HU-07, HU-08, HU-16).
 *
 * 📘 LA REGLA MÁS IMPORTANTE DE ESTA PANTALLA: el coach SOLO SUGIERE (ADR-004). No tiene
 *    ningún botón que escriba en el A3. Pregunta, señala y se queda esperando; quien decide
 *    es el equipo. Cada observación se acepta o se descarta, y queda registrado cuál fue.
 *
 *    Por qué se diseñó así: si el coach pudiera corregir el A3, el equipo dejaría de pensar y
 *    empezaría a aprobar. El valor del método A3 está en el razonamiento del equipo, no en el
 *    documento. Una herramienta que razona por ellos les saca justamente lo que vinieron a
 *    buscar.
 *
 * 💡 Detalles que se ven acá:
 *      • "Sin cambios desde la última revisión" = el backend devolvió la revisión de la caché
 *        (hash del contenido) y no gastó una llamada al modelo.
 *      • "Te quedan N revisiones hoy" viene del cupo diario por equipo; agotado, es un 429.
 */
const REVISABLES: { seccion: Seccion; nombre: string; porQue: string }[] = [
  {
    seccion: 'SITUACION_ACTUAL',
    nombre: 'Situación actual',
    porQue: 'Mira si hay hechos con números o solo impresiones, y si se cuela una causa o una solución.',
  },
  {
    seccion: 'OBJETIVO',
    nombre: 'Objetivo',
    porQue: 'Mira si es medible y tiene fecha, y si es un objetivo y no una tarea.',
  },
  {
    seccion: 'CAUSA_RAIZ',
    nombre: 'Causa raíz',
    porQue: 'Mira si la cadena de porqués se sostiene y si la causa está verificada o es una hipótesis.',
  },
];

export function PanelCoach({ informe }: { informe: Informe }) {
  const [revisiones, setRevisiones] = useState<Partial<Record<Seccion, Revision>>>({});

  const revisar = useMutation({
    mutationFn: (seccion: Seccion) => api.revisar(informe.id, seccion),
    onSuccess: (revision) => setRevisiones((previas) => ({ ...previas, [revision.seccion]: revision })),
  });

  const resolver = useMutation({
    mutationFn: ({ id, estado }: { id: string; estado: 'ACEPTADA' | 'DESCARTADA' }) =>
      api.resolverObservacion(id, estado),
    onSuccess: (observacion) =>
      // La observación resuelta se reemplaza en la revisión donde estaba.
      setRevisiones((previas) => {
        const copia: Partial<Record<Seccion, Revision>> = { ...previas };
        for (const clave of Object.keys(copia) as Seccion[]) {
          const revision = copia[clave];
          if (revision?.observaciones.some((o) => o.id === observacion.id)) {
            copia[clave] = {
              ...revision,
              observaciones: revision.observaciones.map((o) => (o.id === observacion.id ? observacion : o)),
            };
          }
        }
        return copia;
      }),
  });

  return (
    <aside className="coach">
      <header>
        <h3>Coach de método</h3>
        <p className="meta">
          Pregunta sobre el <em>método</em>, no sobre el contenido técnico. No modifica el A3:
          cada observación la aceptás o la descartás vos.
        </p>
      </header>

      <AvisoError error={revisar.error} />
      <AvisoError error={resolver.error} />

      {REVISABLES.map(({ seccion, nombre, porQue }) => {
        const revision = revisiones[seccion];
        const pendiente = revisar.isPending && revisar.variables === seccion;
        return (
          <div key={seccion} className="coach__seccion">
            <div className="fila fila--entre">
              <strong>{nombre}</strong>
              <button
                type="button"
                className="boton boton--chico"
                onClick={() => revisar.mutate(seccion)}
                disabled={pendiente}
              >
                {pendiente ? 'Revisando…' : revision ? 'Revisar de nuevo' : 'Pedir revisión'}
              </button>
            </div>
            <p className="meta">{porQue}</p>

            {revision && (
              <>
                <p className="meta">
                  {revision.desdeCache
                    ? 'Sin cambios desde la última revisión: se muestra la anterior.'
                    : `Modelo ${revision.modelo} · prompt ${revision.versionPrompt}`}
                  {' · '}
                  te quedan {revision.revisionesRestantes} revisiones hoy
                </p>
                {revision.observaciones.length === 0 ? (
                  <p className="coach__ok">Sin observaciones de método en esta sección.</p>
                ) : (
                  <ul className="observaciones">
                    {revision.observaciones.map((o) => (
                      <ItemObservacion
                        key={o.id}
                        observacion={o}
                        resolviendo={resolver.isPending && resolver.variables?.id === o.id}
                        resolver={(estado) => resolver.mutate({ id: o.id, estado })}
                      />
                    ))}
                  </ul>
                )}
              </>
            )}
          </div>
        );
      })}
    </aside>
  );
}

function ItemObservacion({
  observacion,
  resolver,
  resolviendo,
}: {
  observacion: Observacion;
  resolver: (estado: 'ACEPTADA' | 'DESCARTADA') => void;
  resolviendo: boolean;
}) {
  return (
    <li className={`observacion observacion--${observacion.estado.toLowerCase()}`}>
      <div className="fila fila--entre">
        <ChipSeveridad severidad={observacion.severidad} />
        <span className="meta">{observacion.tipo.replaceAll('_', ' ').toLowerCase()}</span>
      </div>
      <p>{observacion.mensaje}</p>
      {observacion.pregunta && <p className="observacion__pregunta">{observacion.pregunta}</p>}

      {observacion.estado === 'PENDIENTE' ? (
        <div className="fila">
          <button
            type="button"
            className="boton boton--chico"
            onClick={() => resolver('ACEPTADA')}
            disabled={resolviendo}
          >
            La tomo en cuenta
          </button>
          <button
            type="button"
            className="boton boton--chico"
            onClick={() => resolver('DESCARTADA')}
            disabled={resolviendo}
          >
            No aplica
          </button>
        </div>
      ) : (
        <p className="meta">{observacion.estado === 'ACEPTADA' ? 'Tomada en cuenta.' : 'Descartada.'}</p>
      )}
    </li>
  );
}
