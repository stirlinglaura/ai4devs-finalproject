import { useState } from 'react';
import { api } from '../api/cliente';
import type { Accion, Contramedida, EstadoAccion, Informe, Miembro } from '../api/tipos';

/**
 * Contramedidas y plan de acción (HU-09).
 *
 * 📘 LA REGLA QUE ESTA PANTALLA HACE VISIBLE: toda contramedida tiene que atacar al menos una
 *    causa raíz. Por eso las causas raíz aparecen como casillas al crear la contramedida, y las
 *    que quedaron sin vincular se marcan en rojo como "huérfanas".
 *
 *    Es el error más común al hacer un A3: el equipo hace el análisis y después implementa lo
 *    que ya tenía decidido de antemano. Vincular cada contramedida a la causa que ataca es lo
 *    que obliga a que el análisis sirva para algo.
 */
export function Contramedidas({
  informe,
  miembros,
  guardar,
  soloLectura,
}: {
  informe: Informe;
  miembros: Miembro[];
  guardar: (accion: (version: number) => Promise<Informe>) => void;
  soloLectura: boolean;
}) {
  const [nueva, setNueva] = useState({ titulo: '', descripcion: '', causas: [] as string[] });
  const [accionNueva, setAccionNueva] = useState<Record<string, { descripcion: string; responsableId: string; fechaLimite: string }>>({});

  const aCuerpoAccion = (a: Accion) => ({
    descripcion: a.descripcion,
    responsableId: a.responsableId,
    fechaLimite: a.fechaLimite,
    estado: a.estado,
  });

  const aCuerpo = (c: Contramedida) => ({
    titulo: c.titulo,
    descripcion: c.descripcion,
    causasVinculadas: c.causasVinculadas,
    acciones: c.acciones.map(aCuerpoAccion),
  });

  function mandar(items: unknown[]) {
    guardar((version) => api.guardarContramedidas(informe.id, items, version));
  }

  function agregar() {
    mandar([
      ...informe.contramedidas.map(aCuerpo),
      { titulo: nueva.titulo, descripcion: nueva.descripcion, causasVinculadas: nueva.causas, acciones: [] },
    ]);
    setNueva({ titulo: '', descripcion: '', causas: [] });
  }

  function quitar(id: string) {
    mandar(informe.contramedidas.filter((c) => c.id !== id).map(aCuerpo));
  }

  function agregarAccion(contramedida: Contramedida) {
    const datos = accionNueva[contramedida.id];
    if (!datos?.descripcion) {
      return;
    }
    mandar(
      informe.contramedidas.map((c) =>
        c.id === contramedida.id
          ? {
              ...aCuerpo(c),
              acciones: [
                ...c.acciones.map(aCuerpoAccion),
                {
                  descripcion: datos.descripcion,
                  responsableId: datos.responsableId || null,
                  fechaLimite: datos.fechaLimite || null,
                  estado: 'PENDIENTE',
                },
              ],
            }
          : aCuerpo(c),
      ),
    );
    setAccionNueva({ ...accionNueva, [contramedida.id]: { descripcion: '', responsableId: '', fechaLimite: '' } });
  }

  /** El estado de una acción tiene su propio endpoint: es lo que más se toca en IMPLEMENTACION. */
  function cambiarEstadoAccion(accionId: string, estado: EstadoAccion) {
    guardar((version) => api.cambiarEstadoAccion(informe.id, accionId, estado, version));
  }

  const nombreDe = (id: string | null) =>
    id === null ? 'sin responsable' : (miembros.find((m) => m.id === id)?.nombre ?? '—');

  return (
    <section className="seccion">
      <header>
        <h3>4 · Qué vamos a hacer</h3>
      </header>

      {informe.causasRaiz.length === 0 && (
        <p className="vacio">
          Primero marcá al menos una causa raíz en el análisis. Sin causa raíz, cualquier
          contramedida es una solución buscando un problema.
        </p>
      )}

      {informe.contramedidas.map((c) => (
        <div key={c.id} className={`contramedida ${c.causasVinculadas.length === 0 ? 'contramedida--huerfana' : ''}`}>
          <div className="fila fila--entre">
            <strong>{c.titulo}</strong>
            {!soloLectura && (
              <button type="button" className="boton boton--chico" onClick={() => quitar(c.id)}>
                Quitar
              </button>
            )}
          </div>
          {c.descripcion && <p>{c.descripcion}</p>}

          {c.causasVinculadas.length === 0 ? (
            <p className="alerta">
              ⚠ No ataca ninguna causa raíz. Así, el A3 no va a poder avanzar a Implementación.
            </p>
          ) : (
            <ul className="vinculos">
              {c.causasVinculadas.map((causaId) => (
                <li key={causaId}>
                  ataca: {informe.causasRaiz.find((r) => r.id === causaId)?.descripcion ?? '—'}
                </li>
              ))}
            </ul>
          )}

          <h5>Plan</h5>
          {c.acciones.length === 0 && <p className="meta">Sin acciones todavía.</p>}
          <ul className="acciones">
            {c.acciones.map((a) => (
              <li key={a.id}>
                <select
                  value={a.estado}
                  disabled={soloLectura}
                  onChange={(e) => cambiarEstadoAccion(a.id, e.target.value as EstadoAccion)}
                >
                  <option value="PENDIENTE">Pendiente</option>
                  <option value="EN_CURSO">En curso</option>
                  <option value="COMPLETADA">Completada</option>
                </select>
                <span className={a.estado === 'COMPLETADA' ? 'tachado' : ''}>{a.descripcion}</span>
                <span className="meta">
                  {nombreDe(a.responsableId)} · {a.fechaLimite ?? 'sin fecha'}
                </span>
                {(a.responsableId === null || a.fechaLimite === null) && (
                  <span className="alerta">⚠ falta responsable o fecha</span>
                )}
              </li>
            ))}
          </ul>

          {!soloLectura && (
            <form
              className="fila"
              onSubmit={(e) => {
                e.preventDefault();
                agregarAccion(c);
              }}
            >
              <label className="crece">
                Acción
                <input
                  value={accionNueva[c.id]?.descripcion ?? ''}
                  onChange={(e) =>
                    setAccionNueva({
                      ...accionNueva,
                      [c.id]: { ...(accionNueva[c.id] ?? { responsableId: '', fechaLimite: '' }), descripcion: e.target.value },
                    })
                  }
                  required
                />
              </label>
              <label>
                Responsable
                <select
                  value={accionNueva[c.id]?.responsableId ?? ''}
                  onChange={(e) =>
                    setAccionNueva({
                      ...accionNueva,
                      [c.id]: { ...(accionNueva[c.id] ?? { descripcion: '', fechaLimite: '' }), responsableId: e.target.value },
                    })
                  }
                >
                  <option value="">—</option>
                  {miembros.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.nombre}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Para cuándo
                <input
                  type="date"
                  value={accionNueva[c.id]?.fechaLimite ?? ''}
                  onChange={(e) =>
                    setAccionNueva({
                      ...accionNueva,
                      [c.id]: { ...(accionNueva[c.id] ?? { descripcion: '', responsableId: '' }), fechaLimite: e.target.value },
                    })
                  }
                />
              </label>
              <button type="submit" className="boton">
                Agregar
              </button>
            </form>
          )}
        </div>
      ))}

      {!soloLectura && informe.causasRaiz.length > 0 && (
        <form
          className="nueva-contramedida"
          onSubmit={(e) => {
            e.preventDefault();
            agregar();
          }}
        >
          <h5>Nueva contramedida</h5>
          <label>
            Título
            <input value={nueva.titulo} onChange={(e) => setNueva({ ...nueva, titulo: e.target.value })} required />
          </label>
          <label>
            Descripción
            <textarea
              rows={2}
              value={nueva.descripcion}
              onChange={(e) => setNueva({ ...nueva, descripcion: e.target.value })}
            />
          </label>
          <fieldset>
            <legend>¿Qué causa raíz ataca?</legend>
            {informe.causasRaiz.map((r) => (
              <label key={r.id} className="marcable">
                <input
                  type="checkbox"
                  checked={nueva.causas.includes(r.id)}
                  onChange={(e) =>
                    setNueva({
                      ...nueva,
                      causas: e.target.checked
                        ? [...nueva.causas, r.id]
                        : nueva.causas.filter((x) => x !== r.id),
                    })
                  }
                />
                <span>{r.descripcion}</span>
              </label>
            ))}
          </fieldset>
          <button type="submit" className="boton boton--primario">
            Agregar contramedida
          </button>
        </form>
      )}
    </section>
  );
}
