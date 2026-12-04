import { useQuery } from '@tanstack/react-query';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/cliente';
import { Analisis } from '../a3/Analisis';
import { BarraEstados } from '../a3/BarraEstados';
import { Contramedidas } from '../a3/Contramedidas';
import { Metricas } from '../a3/Metricas';
import { PanelCierre } from '../a3/PanelCierre';
import { PanelCoach } from '../a3/PanelCoach';
import { PanelNoConformidad } from '../a3/PanelNoConformidad';
import { SeccionesTexto } from '../a3/SeccionesTexto';
import { AvisoError, Cargando, fecha } from '../compartido/Componentes';
import { useInforme } from '../compartido/useInforme';

/**
 * La hoja A3 completa: una sola pantalla, en el orden del método.
 *
 * 📘 POR QUÉ UNA SOLA PÁGINA Y NO UN ASISTENTE DE PASOS: la hoja A3 cabe en una página a
 *    propósito. Su valor está en que las seis cajas se ven juntas — el problema al lado del
 *    objetivo, la causa al lado de la contramedida — para que salte a la vista cuando algo no
 *    cierra. Un asistente que muestra un paso a la vez esconde justamente eso.
 *
 * 💡 soloLectura: un A3 cerrado no se edita. Se puede leer y se puede reabrir (eso es una
 *    transición, y vive en la barra de estados), pero no se tocan sus secciones.
 */
export function EditorA3Page() {
  const { informeId = '' } = useParams();
  const { consulta, guardar } = useInforme(informeId);
  const informe = consulta.data;

  const miembros = useQuery({
    queryKey: ['miembros', informe?.equipoId],
    queryFn: () => api.miembros(informe!.equipoId),
    enabled: Boolean(informe?.equipoId),
  });

  const rubros = useQuery({ queryKey: ['rubros'], queryFn: api.rubros });
  const historial = useQuery({
    queryKey: ['historial', informeId],
    queryFn: () => api.historial(informeId),
  });

  if (consulta.isLoading) {
    return <Cargando que="Abriendo el A3" />;
  }
  if (!informe) {
    return (
      <div className="contenido">
        <AvisoError error={consulta.error} />
      </div>
    );
  }

  const soloLectura = informe.estado === 'CERRADO';
  const preset = rubros.data?.find((r) => r.codigo === informe.rubro);
  const equipo = miembros.data ?? [];

  return (
    <div className="contenido contenido--a3">
      <p className="migas">
        <Link to="/">Mis equipos</Link> › <Link to={`/equipos/${informe.equipoId}`}>Equipo</Link> ›{' '}
        {informe.titulo}
      </p>

      <h2>{informe.titulo}</h2>
      <p className="meta">
        {informe.tipo === 'NO_CONFORMIDAD' ? 'A3 de No conformidad' : 'A3 de Mejora'} ·{' '}
        rubro {preset?.nombre ?? informe.rubro} · versión {informe.version}
        {soloLectura && ' · cerrado: solo lectura'}
      </p>

      <BarraEstados informe={informe} miembros={equipo} guardar={guardar.mutate} error={guardar.error} />

      <div className="a3">
        <main className="a3__hoja">
          {informe.tipo === 'NO_CONFORMIDAD' && (
            <PanelNoConformidad
              informe={informe}
              miembros={equipo}
              guardar={guardar.mutate}
              soloLectura={soloLectura}
            />
          )}

          <SeccionesTexto informe={informe} guardar={guardar.mutate} soloLectura={soloLectura} />
          <Metricas informe={informe} guardar={guardar.mutate} soloLectura={soloLectura} />
          <Analisis informe={informe} preset={preset} guardar={guardar.mutate} soloLectura={soloLectura} />
          <Contramedidas
            informe={informe}
            miembros={equipo}
            guardar={guardar.mutate}
            soloLectura={soloLectura}
          />
          <PanelCierre informe={informe} guardar={guardar.mutate} soloLectura={soloLectura} />
        </main>

        <div className="a3__lateral">
          <PanelCoach informe={informe} />

          <aside className="tarjeta">
            <h3>Historial</h3>
            {historial.data?.length === 0 && <p className="meta">Todavía no cambió de estado.</p>}
            <ul className="historial">
              {historial.data?.map((cambio, i) => (
                <li key={i}>
                  {cambio.estadoAnterior} → <strong>{cambio.estadoNuevo}</strong>
                  <span className="meta">
                    {' '}
                    {equipo.find((m) => m.id === cambio.usuarioId)?.nombre ?? '—'} ·{' '}
                    {fecha(cambio.ocurridoEn)}
                  </span>
                </li>
              ))}
            </ul>
          </aside>
        </div>
      </div>
    </div>
  );
}
