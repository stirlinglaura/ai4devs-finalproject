import { useState } from 'react';
import { api } from '../api/cliente';
import type { DecisionCierre, Informe } from '../api/tipos';

/**
 * Decisión de cierre y conclusión (HU-12).
 *
 * 📘 LA PREGUNTA QUE CIERRA UN A3 NO ES "¿terminamos?" SINO "¿qué aprendimos?":
 *      • ESTANDARIZAR — funcionó: se vuelve la forma normal de trabajar (procedimiento,
 *        instructivo, checklist) para que no se pierda cuando cambie la gente.
 *      • ITERAR — no alcanzó: el problema sigue, hay que volver a analizar. No es un fracaso;
 *        es información. Un A3 que iteró enseña más que uno que se cerró de compromiso.
 *
 * 💡 La decisión se guarda ANTES de avanzar a CERRADO; sin ella, avanzarA devuelve la
 *    decisión como faltante. Y solo el facilitador puede cerrar, por eso el botón de avanzar
 *    vive en la barra de estados y no acá.
 */
export function PanelCierre({
  informe,
  guardar,
  soloLectura,
}: {
  informe: Informe;
  guardar: (accion: (version: number) => Promise<Informe>) => void;
  soloLectura: boolean;
}) {
  const [decision, setDecision] = useState<DecisionCierre>(informe.decisionCierre ?? 'ESTANDARIZAR');
  const [conclusion, setConclusion] = useState(informe.conclusion ?? '');

  return (
    <section className="seccion">
      <header>
        <h3>6 · Qué aprendimos</h3>
      </header>

      {informe.estado === 'BORRADOR' || informe.estado === 'ANALISIS' ? (
        <p className="meta">
          El cierre se decide al final, con los resultados de las métricas a la vista. Falta
          recorrer Implementación y Seguimiento.
        </p>
      ) : null}

      <form
        onSubmit={(e) => {
          e.preventDefault();
          guardar((version) => api.decidirCierre(informe.id, decision, conclusion, version));
        }}
      >
        <fieldset>
          <legend>Decisión</legend>
          <label className="marcable">
            <input
              type="radio"
              name="decision"
              value="ESTANDARIZAR"
              checked={decision === 'ESTANDARIZAR'}
              disabled={soloLectura}
              onChange={() => setDecision('ESTANDARIZAR')}
            />
            <span>
              <strong>Estandarizar</strong> — funcionó; lo volvemos la forma normal de trabajar.
            </span>
          </label>
          <label className="marcable">
            <input
              type="radio"
              name="decision"
              value="ITERAR"
              checked={decision === 'ITERAR'}
              disabled={soloLectura}
              onChange={() => setDecision('ITERAR')}
            />
            <span>
              <strong>Iterar</strong> — no alcanzó; hay que volver al análisis con lo aprendido.
            </span>
          </label>
        </fieldset>

        <label>
          Conclusión
          <textarea
            rows={4}
            value={conclusion}
            disabled={soloLectura}
            onChange={(e) => setConclusion(e.target.value)}
            placeholder="Qué pasó, qué sirvió, qué no, y qué queda para la próxima."
          />
        </label>

        {!soloLectura && (
          <button type="submit" className="boton">
            Guardar decisión y conclusión
          </button>
        )}
      </form>

      {informe.decisionCierre && (
        <p className="meta">
          Decisión guardada: <strong>{informe.decisionCierre === 'ESTANDARIZAR' ? 'Estandarizar' : 'Iterar'}</strong>
        </p>
      )}
    </section>
  );
}
