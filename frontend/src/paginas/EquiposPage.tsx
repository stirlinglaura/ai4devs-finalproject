import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { api } from '../api/cliente';
import type { Rubro } from '../api/tipos';
import { AvisoError, Cargando, Vacio } from '../compartido/Componentes';

/**
 * Los equipos de la persona, con el alta de equipo nuevo (HU-02).
 *
 * 📘 Todo A3 vive dentro de un equipo, y el equipo es la frontera de visibilidad: nadie ve los
 *    A3 de un equipo al que no pertenece. Por eso esta es la primera pantalla.
 */
export function EquiposPage() {
  const cliente = useQueryClient();
  const equipos = useQuery({ queryKey: ['equipos'], queryFn: api.equipos });
  const rubros = useQuery({ queryKey: ['rubros'], queryFn: api.rubros });

  const [nombre, setNombre] = useState('');
  const [rubro, setRubro] = useState<Rubro>('INDUSTRIA_AGRO');

  const crear = useMutation({
    mutationFn: () => api.crearEquipo(nombre, rubro),
    onSuccess: () => {
      setNombre('');
      cliente.invalidateQueries({ queryKey: ['equipos'] });
    },
  });

  return (
    <div className="contenido">
      <h2>Mis equipos</h2>

      {equipos.isLoading && <Cargando que="Buscando tus equipos" />}
      <AvisoError error={equipos.error} />

      {equipos.data?.length === 0 && (
        <Vacio>Todavía no estás en ningún equipo. Creá uno acá abajo o usá un código de invitación.</Vacio>
      )}

      <div className="grilla">
        {equipos.data?.map((equipo) => (
          <Link key={equipo.id} to={`/equipos/${equipo.id}`} className="tarjeta tarjeta--clicable">
            <h3>{equipo.nombre}</h3>
            <p className="meta">
              {rubros.data?.find((r) => r.codigo === equipo.rubro)?.nombre ?? equipo.rubro}
            </p>
            <p className="meta">
              {equipo.cantidadDeMiembros} {equipo.cantidadDeMiembros === 1 ? 'integrante' : 'integrantes'}
              {equipo.rolDelUsuario === 'ADMIN' && ' · sos admin'}
            </p>
          </Link>
        ))}
      </div>

      <div className="tarjeta">
        <h3>Crear un equipo</h3>
        <p className="meta">
          El rubro define las categorías del Ishikawa, las plantillas y el vocabulario del coach.
          Se puede cambiar después, pero los A3 ya creados conservan el rubro con el que nacieron.
        </p>
        <form
          className="fila"
          onSubmit={(e) => {
            e.preventDefault();
            crear.mutate();
          }}
        >
          <label className="crece">
            Nombre
            <input value={nombre} onChange={(e) => setNombre(e.target.value)} required />
          </label>
          <label>
            Rubro
            <select value={rubro} onChange={(e) => setRubro(e.target.value as Rubro)}>
              {rubros.data?.map((r) => (
                <option key={r.codigo} value={r.codigo}>
                  {r.nombre}
                </option>
              ))}
            </select>
          </label>
          <button type="submit" className="boton boton--primario" disabled={crear.isPending}>
            Crear
          </button>
        </form>
        <AvisoError error={crear.error} />
      </div>
    </div>
  );
}
