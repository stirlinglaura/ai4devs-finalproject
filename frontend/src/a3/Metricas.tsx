import { useState } from 'react';
import { api } from '../api/cliente';
import type { Informe, Metrica, SentidoMetrica } from '../api/tipos';

/**
 * Las métricas del A3: cómo se mide el problema y cuánto se quiere mejorar (HU-06).
 *
 * 📘 El SENTIDO no es un adorno: sin él no se puede saber si el resultado fue bueno. Bajar el
 *    scrap de 8 a 3 es una mejora; bajar la satisfacción de 8 a 3 es un desastre. El número
 *    solo no alcanza.
 *
 * 💡 El endpoint reemplaza la lista completa, así que agregar y borrar es editar un arreglo
 *    local y mandarlo entero. Evita toda una familia de errores de sincronización.
 */
export function Metricas({
  informe,
  guardar,
  soloLectura,
}: {
  informe: Informe;
  guardar: (accion: (version: number) => Promise<Informe>) => void;
  soloLectura: boolean;
}) {
  const [nueva, setNueva] = useState({
    nombre: '',
    unidad: '',
    sentido: 'MENOR_ES_MEJOR' as SentidoMetrica,
    lineaBase: '',
    valorObjetivo: '',
  });

  /** Manda la lista completa, con el cambio aplicado. */
  function mandar(items: unknown[]) {
    guardar((version) => api.guardarMetricas(informe.id, items, version));
  }

  const aCuerpo = (m: Metrica) => ({
    nombre: m.nombre,
    unidad: m.unidad,
    sentido: m.sentido,
    lineaBase: m.lineaBase,
    valorObjetivo: m.valorObjetivo,
    resultado: m.resultado,
  });

  function agregar() {
    mandar([
      ...informe.metricas.map(aCuerpo),
      {
        nombre: nueva.nombre,
        unidad: nueva.unidad,
        sentido: nueva.sentido,
        lineaBase: Number(nueva.lineaBase),
        valorObjetivo: Number(nueva.valorObjetivo),
        resultado: null,
      },
    ]);
    setNueva({ ...nueva, nombre: '', unidad: '', lineaBase: '', valorObjetivo: '' });
  }

  function quitar(id: string) {
    mandar(informe.metricas.filter((m) => m.id !== id).map(aCuerpo));
  }

  /** En SEGUIMIENTO se carga el resultado real: es lo que habilita el cierre. */
  function cargarResultado(id: string, resultado: string) {
    mandar(
      informe.metricas.map((m) =>
        m.id === id ? { ...aCuerpo(m), resultado: resultado === '' ? null : Number(resultado) } : aCuerpo(m),
      ),
    );
  }

  const enSeguimiento = informe.estado === 'SEGUIMIENTO' || informe.estado === 'CERRADO';

  return (
    <section className="seccion">
      <header>
        <h3>2 · Cómo se mide</h3>
      </header>

      {informe.metricas.length === 0 && (
        <p className="vacio">
          Sin al menos una métrica con línea base y objetivo, no se puede saber si el problema
          mejoró. Es lo primero que el A3 va a pedir para avanzar.
        </p>
      )}

      {informe.metricas.length > 0 && (
        <table>
          <thead>
            <tr>
              <th>Métrica</th>
              <th>Hoy</th>
              <th>Objetivo</th>
              <th>Mejorar es</th>
              {enSeguimiento && <th>Resultado</th>}
              {!soloLectura && <th />}
            </tr>
          </thead>
          <tbody>
            {informe.metricas.map((m) => (
              <tr key={m.id}>
                <td>
                  {m.nombre} <span className="meta">({m.unidad})</span>
                </td>
                <td>{m.lineaBase}</td>
                <td>{m.valorObjetivo}</td>
                <td className="meta">{m.sentido === 'MENOR_ES_MEJOR' ? 'que baje' : 'que suba'}</td>
                {enSeguimiento && (
                  <td>
                    <input
                      type="number"
                      step="any"
                      className="angosto"
                      defaultValue={m.resultado ?? ''}
                      disabled={informe.estado === 'CERRADO'}
                      onBlur={(e) => cargarResultado(m.id, e.target.value)}
                    />
                    {m.objetivoAlcanzado !== null && (
                      <span className={m.objetivoAlcanzado ? 'ok' : 'no-ok'}>
                        {m.objetivoAlcanzado ? ' ✓ alcanzado' : ' ✗ no alcanzado'}
                      </span>
                    )}
                  </td>
                )}
                {!soloLectura && (
                  <td>
                    <button type="button" className="boton boton--chico" onClick={() => quitar(m.id)}>
                      Quitar
                    </button>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {!soloLectura && (
        <form
          className="fila"
          onSubmit={(e) => {
            e.preventDefault();
            agregar();
          }}
        >
          <label className="crece">
            Qué se mide
            <input
              value={nueva.nombre}
              onChange={(e) => setNueva({ ...nueva, nombre: e.target.value })}
              placeholder="Ej.: Scrap línea 2"
              required
            />
          </label>
          <label>
            Unidad
            <input
              className="angosto"
              value={nueva.unidad}
              onChange={(e) => setNueva({ ...nueva, unidad: e.target.value })}
              placeholder="%"
              required
            />
          </label>
          <label>
            Hoy
            <input
              className="angosto"
              type="number"
              step="any"
              value={nueva.lineaBase}
              onChange={(e) => setNueva({ ...nueva, lineaBase: e.target.value })}
              required
            />
          </label>
          <label>
            Objetivo
            <input
              className="angosto"
              type="number"
              step="any"
              value={nueva.valorObjetivo}
              onChange={(e) => setNueva({ ...nueva, valorObjetivo: e.target.value })}
              required
            />
          </label>
          <label>
            Mejorar es
            <select
              value={nueva.sentido}
              onChange={(e) => setNueva({ ...nueva, sentido: e.target.value as SentidoMetrica })}
            >
              <option value="MENOR_ES_MEJOR">que baje</option>
              <option value="MAYOR_ES_MEJOR">que suba</option>
            </select>
          </label>
          <button type="submit" className="boton">
            Agregar
          </button>
        </form>
      )}
    </section>
  );
}
