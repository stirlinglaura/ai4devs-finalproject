import { api } from '../api/cliente';
import { ESTADOS, type Informe, type Miembro } from '../api/tipos';
import { AvisoError, etapaPdca, nombreEstado } from '../compartido/Componentes';

/**
 * La barra del ciclo PDCA: en qué estado está el A3, qué falta para avanzar y el botón de avanzar.
 *
 * 📘 ES EL CORAZÓN DE LA PANTALLA, y la razón es el método: el A3 no avanza porque alguien
 *    aprete un botón, avanza cuando el análisis está hecho. Por eso los faltantes se muestran
 *    SIEMPRE, mientras la persona trabaja, y no como un error después de intentar avanzar.
 *
 * 💡 Los faltantes vienen del backend (`faltantesParaAvanzar`), que los calcula con la MISMA
 *    validación que corre al avanzar. Si la lista se calculara acá, la pantalla podría decir
 *    una cosa y el servidor otra.
 */
export function BarraEstados({
  informe,
  miembros,
  guardar,
  error,
}: {
  informe: Informe;
  miembros: Miembro[];
  guardar: (accion: (version: number) => Promise<Informe>) => void;
  error: unknown;
}) {
  const indiceActual = ESTADOS.indexOf(informe.estado);
  const siguiente = ESTADOS[indiceActual + 1];
  const puedeAvanzar = informe.faltantesParaAvanzar.length === 0 && siguiente !== undefined;

  // Nadie facilita su propio A3: el autor no aparece entre los candidatos.
  const candidatosAFacilitador = miembros.filter((m) => m.id !== informe.autorId);

  return (
    <section className="barra-estados">
      <ol className="pdca">
        {ESTADOS.map((estado, i) => (
          <li
            key={estado}
            className={i < indiceActual ? 'hecho' : i === indiceActual ? 'actual' : 'futuro'}
          >
            <span className="pdca__punto" />
            {nombreEstado(estado)}
          </li>
        ))}
      </ol>
      <p className="meta">{etapaPdca(informe.estado)}</p>

      {informe.estado !== 'CERRADO' && (
        <div className="avanzar">
          {informe.faltantesParaAvanzar.length > 0 ? (
            <div className="faltantes">
              <h4>Para pasar a {siguiente ? nombreEstado(siguiente) : '—'} falta:</h4>
              <ul>
                {informe.faltantesParaAvanzar.map((f) => (
                  <li key={f}>{f}</li>
                ))}
              </ul>
            </div>
          ) : (
            <p className="listo">Está todo lo necesario para pasar a {siguiente ? nombreEstado(siguiente) : '—'}.</p>
          )}

          <button
            type="button"
            className="boton boton--primario"
            disabled={!puedeAvanzar}
            onClick={() => guardar((version) => api.avanzar(informe.id, siguiente!, version))}
          >
            Avanzar a {siguiente ? nombreEstado(siguiente) : '—'}
          </button>
        </div>
      )}

      <div className="facilitador">
        <label>
          Facilitador
          <select
            value={informe.facilitadorId ?? ''}
            disabled={informe.estado === 'CERRADO'}
            onChange={(e) =>
              guardar((version) => api.asignarFacilitador(informe.id, e.target.value, version))
            }
          >
            <option value="" disabled>
              Sin asignar
            </option>
            {candidatosAFacilitador.map((m) => (
              <option key={m.id} value={m.id}>
                {m.nombre}
              </option>
            ))}
          </select>
        </label>
        <p className="meta">
          Quien facilita cuestiona el análisis y es el único que puede cerrar el A3. No puede ser
          su autor: nadie se audita a sí mismo con rigor.
        </p>
      </div>

      <AvisoError error={error} />
    </section>
  );
}
