import { useState } from 'react';
import { api } from '../api/cliente';
import type { Informe, Miembro } from '../api/tipos';
import { AvisoError, fecha } from '../compartido/Componentes';

/**
 * Datos de No conformidad y verificación de eficacia (HU-14, HU-15).
 *
 * 📘 POR QUÉ ESTE PANEL SOLO APARECE EN ALGUNOS A3: un A3 de No conformidad es el mismo A3,
 *    con dos exigencias más que vienen de ISO 9001:
 *      1. No se puede empezar el análisis sin registrar la CORRECCIÓN INMEDIATA — qué se hizo
 *         ya para contener el problema (parar la línea, retirar el lote, avisar al cliente).
 *         La corrección no es la contramedida: apaga el fuego, no evita el próximo.
 *      2. No se puede cerrar sin VERIFICACIÓN DE EFICACIA — alguien tiene que mirar, después
 *         de implementar, si el problema realmente dejó de pasar, y dejar la evidencia.
 *
 *    Las dos reglas las hace cumplir el dominio (InformeA3.avanzarA). Esta pantalla solo pone
 *    los campos y explica para qué son.
 */
export function PanelNoConformidad({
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
  const nc = informe.noConformidad;
  const [datos, setDatos] = useState({
    origen: nc?.origen ?? '',
    norma: nc?.norma ?? '',
    requisito: nc?.requisito ?? '',
    correccionInmediata: nc?.correccionInmediata ?? '',
    correccionFecha: nc?.correccionFecha ?? '',
  });
  const [verificacion, setVerificacion] = useState({ fecha: '', evidencia: '' });
  const [errorLocal, setErrorLocal] = useState<unknown>(null);

  function guardarDatos() {
    setErrorLocal(null);
    guardar((version) =>
      api
        .guardarNoConformidad(informe.id, {
          ...datos,
          correccionFecha: datos.correccionFecha || null,
          version,
        })
        .catch((e) => {
          setErrorLocal(e);
          throw e;
        }),
    );
  }

  function guardarVerificacion() {
    setErrorLocal(null);
    guardar((version) =>
      api
        .guardarVerificacionEficacia(informe.id, verificacion.fecha, verificacion.evidencia, version)
        .catch((e) => {
          setErrorLocal(e);
          throw e;
        }),
    );
  }

  const puedeVerificar = informe.estado === 'SEGUIMIENTO';

  return (
    <section className="seccion seccion--nc">
      <header>
        <h3>No conformidad · datos ISO</h3>
      </header>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          guardarDatos();
        }}
      >
        <div className="fila">
          <label className="crece">
            Origen
            <input
              value={datos.origen}
              disabled={soloLectura}
              onChange={(e) => setDatos({ ...datos, origen: e.target.value })}
              placeholder="Auditoría interna, reclamo de cliente, control de proceso…"
            />
          </label>
          <label>
            Norma
            <input
              value={datos.norma}
              disabled={soloLectura}
              onChange={(e) => setDatos({ ...datos, norma: e.target.value })}
              placeholder="ISO 9001:2015"
            />
          </label>
          <label>
            Requisito
            <input
              value={datos.requisito}
              disabled={soloLectura}
              onChange={(e) => setDatos({ ...datos, requisito: e.target.value })}
              placeholder="8.5.1"
            />
          </label>
        </div>

        <label>
          Corrección inmediata — qué se hizo ya para contener el problema
          <textarea
            rows={3}
            value={datos.correccionInmediata}
            disabled={soloLectura}
            onChange={(e) => setDatos({ ...datos, correccionInmediata: e.target.value })}
            placeholder="Se retuvo el lote 4471 y se avisó al cliente el mismo día."
          />
        </label>
        <p className="meta">
          Esto no es la contramedida. La corrección contiene el problema de hoy; la contramedida
          ataca la causa para que no vuelva.
        </p>

        <label>
          Fecha de la corrección
          <input
            type="date"
            value={datos.correccionFecha}
            disabled={soloLectura}
            onChange={(e) => setDatos({ ...datos, correccionFecha: e.target.value })}
          />
        </label>

        {!soloLectura && (
          <button type="submit" className="boton">
            Guardar datos de la no conformidad
          </button>
        )}
      </form>

      <hr />

      <h4>Verificación de eficacia</h4>
      {informe.verificacionEficacia ? (
        <div className="verificacion">
          <p>
            Verificada el {fecha(informe.verificacionEficacia.fecha)} por{' '}
            {miembros.find((m) => m.id === informe.verificacionEficacia?.verificadaPorId)?.nombre ?? '—'}
          </p>
          <p>{informe.verificacionEficacia.evidencia}</p>
        </div>
      ) : !puedeVerificar ? (
        <p className="meta">
          Se registra en Seguimiento, cuando ya hay datos para saber si las contramedidas
          funcionaron. {informe.estado === 'CERRADO' ? '' : 'Todavía falta llegar a esa etapa.'}
        </p>
      ) : (
        <form
          onSubmit={(e) => {
            e.preventDefault();
            guardarVerificacion();
          }}
        >
          <div className="fila">
            <label>
              Fecha
              <input
                type="date"
                value={verificacion.fecha}
                onChange={(e) => setVerificacion({ ...verificacion, fecha: e.target.value })}
                required
              />
            </label>
            <label className="crece">
              Evidencia
              <input
                value={verificacion.evidencia}
                onChange={(e) => setVerificacion({ ...verificacion, evidencia: e.target.value })}
                placeholder="Ej.: 3 meses sin desvíos en el control de peso (registro CP-2026-11)."
                required
              />
            </label>
          </div>
          <button type="submit" className="boton">
            Registrar verificación
          </button>
          <p className="meta">Queda a tu nombre: el backend registra quién verificó.</p>
        </form>
      )}

      <AvisoError error={errorLocal} />
    </section>
  );
}
