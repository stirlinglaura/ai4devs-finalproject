import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api/cliente';
import { AvisoError } from '../compartido/Componentes';

/** Sumarse a un equipo con un código de invitación (HU-03). */
export function UnirmePage() {
  const [codigo, setCodigo] = useState('');
  const navegar = useNavigate();
  const cliente = useQueryClient();

  const unirse = useMutation({
    mutationFn: () => api.aceptarInvitacion(codigo.trim().toUpperCase()),
    onSuccess: (equipo) => {
      cliente.invalidateQueries({ queryKey: ['equipos'] });
      navegar(`/equipos/${equipo.id}`);
    },
  });

  return (
    <div className="contenido">
      <p className="migas">
        <Link to="/">Mis equipos</Link> › Unirme a un equipo
      </p>
      <div className="tarjeta tarjeta--angosta">
        <h2>Unirme a un equipo</h2>
        <form
          onSubmit={(e) => {
            e.preventDefault();
            unirse.mutate();
          }}
        >
          <label>
            Código de invitación
            <input
              value={codigo}
              onChange={(e) => setCodigo(e.target.value)}
              placeholder="RA3-XXX-XXX"
              required
            />
          </label>
          <AvisoError error={unirse.error} />
          <button type="submit" className="boton boton--primario" disabled={unirse.isPending}>
            Unirme
          </button>
        </form>
      </div>
    </div>
  );
}
