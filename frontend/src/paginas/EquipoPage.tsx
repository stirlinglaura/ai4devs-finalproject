import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/cliente';
import type { EstadoA3, TipoA3 } from '../api/tipos';
import { AvisoError, Cargando, ChipEstado, Vacio, fecha } from '../compartido/Componentes';

/** Los A3 de un equipo, con filtros, alta y generación de invitaciones (HU-02, HU-04, HU-17). */
export function EquipoPage() {
  const { equipoId = '' } = useParams();
  const cliente = useQueryClient();

  const [estado, setEstado] = useState<EstadoA3 | ''>('');
  const [tipo, setTipo] = useState<TipoA3 | ''>('');
  const [titulo, setTitulo] = useState('');
  const [tipoNuevo, setTipoNuevo] = useState<TipoA3>('MEJORA');

  const equipos = useQuery({ queryKey: ['equipos'], queryFn: api.equipos });
  const equipo = equipos.data?.find((e) => e.id === equipoId);

  const informes = useQuery({
    queryKey: ['informes', equipoId, estado, tipo],
    queryFn: () => api.informesDe(equipoId, estado || undefined, tipo || undefined),
  });

  const miembros = useQuery({
    queryKey: ['miembros', equipoId],
    queryFn: () => api.miembros(equipoId),
  });

  const crear = useMutation({
    mutationFn: () => api.crearInforme(equipoId, titulo, tipoNuevo),
    onSuccess: () => {
      setTitulo('');
      cliente.invalidateQueries({ queryKey: ['informes', equipoId] });
    },
  });

  const invitar = useMutation({ mutationFn: () => api.generarInvitacion(equipoId, 5) });

  return (
    <div className="contenido">
      <p className="migas">
        <Link to="/">Mis equipos</Link> › {equipo?.nombre ?? 'Equipo'}
      </p>
      <h2>{equipo?.nombre ?? 'Equipo'}</h2>

      <div className="tarjeta">
        <h3>Crear un A3</h3>
        <form
          className="fila"
          onSubmit={(e) => {
            e.preventDefault();
            crear.mutate();
          }}
        >
          <label className="crece">
            Título — el problema, no la solución
            <input
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
              placeholder="Ej.: Scrap en la línea de envasado"
              required
            />
          </label>
          <label>
            Tipo
            <select value={tipoNuevo} onChange={(e) => setTipoNuevo(e.target.value as TipoA3)}>
              <option value="MEJORA">Mejora</option>
              <option value="NO_CONFORMIDAD">No conformidad (ISO)</option>
            </select>
          </label>
          <button type="submit" className="boton boton--primario" disabled={crear.isPending}>
            Crear
          </button>
        </form>
        <p className="meta">
          {tipoNuevo === 'NO_CONFORMIDAD'
            ? 'Una No conformidad agrega dos exigencias: no se analiza sin corrección inmediata registrada, y no se cierra sin verificación de eficacia.'
            : 'Un A3 de Mejora: el equipo elige un problema y lo resuelve siguiendo el ciclo PDCA.'}
        </p>
        <AvisoError error={crear.error} />
      </div>

      <div className="fila fila--filtros">
        <label>
          Estado
          <select value={estado} onChange={(e) => setEstado(e.target.value as EstadoA3 | '')}>
            <option value="">Todos</option>
            <option value="BORRADOR">Borrador</option>
            <option value="ANALISIS">Análisis</option>
            <option value="IMPLEMENTACION">Implementación</option>
            <option value="SEGUIMIENTO">Seguimiento</option>
            <option value="CERRADO">Cerrado</option>
          </select>
        </label>
        <label>
          Tipo
          <select value={tipo} onChange={(e) => setTipo(e.target.value as TipoA3 | '')}>
            <option value="">Los dos</option>
            <option value="MEJORA">Mejora</option>
            <option value="NO_CONFORMIDAD">No conformidad</option>
          </select>
        </label>
      </div>

      {informes.isLoading && <Cargando que="Buscando los A3 del equipo" />}
      <AvisoError error={informes.error} />
      {informes.data?.length === 0 && <Vacio>No hay A3 con esos filtros.</Vacio>}

      <div className="grilla">
        {informes.data?.map((informe) => (
          <Link key={informe.id} to={`/informes/${informe.id}`} className="tarjeta tarjeta--clicable">
            <div className="fila fila--entre">
              <ChipEstado estado={informe.estado} />
              {informe.tipo === 'NO_CONFORMIDAD' && <span className="chip chip--nc">No conformidad</span>}
            </div>
            <h3>{informe.titulo}</h3>
            <p className="meta">
              Autor: {miembros.data?.find((m) => m.id === informe.autorId)?.nombre ?? '—'}
              {' · '}
              Facilitador: {miembros.data?.find((m) => m.id === informe.facilitadorId)?.nombre ?? 'sin asignar'}
            </p>
            <p className="meta">Última modificación: {fecha(informe.actualizadoEn)}</p>
          </Link>
        ))}
      </div>

      <div className="tarjeta">
        <h3>Sumar gente al equipo</h3>
        <p className="meta">
          Se genera un código que vence en 7 días y sirve para 5 personas. Se lo pasás por donde
          quieras; quien lo use entra como miembro.
        </p>
        <button type="button" className="boton" onClick={() => invitar.mutate()} disabled={invitar.isPending}>
          Generar código
        </button>
        {invitar.data && (
          <p className="codigo">
            <code>{invitar.data.codigo}</code> · vence el {fecha(invitar.data.expiraEn)}
          </p>
        )}
        <AvisoError error={invitar.error} />
      </div>
    </div>
  );
}
