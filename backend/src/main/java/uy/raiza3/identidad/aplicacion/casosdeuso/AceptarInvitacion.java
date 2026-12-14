package uy.raiza3.identidad.aplicacion.casosdeuso;

import org.springframework.stereotype.Service;

import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.dominio.excepciones.NoEncontrado;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaEquipo;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioInvitaciones;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.identidad.dominio.Equipo;
import uy.raiza3.identidad.dominio.Invitacion;
import uy.raiza3.identidad.dominio.Membresia;
import uy.raiza3.identidad.dominio.RolEquipo;

/** Caso de uso: sumarse a un equipo con un código (HU-03). */
@Service
public class AceptarInvitacion {

    private final RepositorioEquipos equipos;
    private final RepositorioInvitaciones invitaciones;
    private final UsuarioActual usuarioActual;

    public AceptarInvitacion(RepositorioEquipos equipos, RepositorioInvitaciones invitaciones,
                             UsuarioActual usuarioActual) {
        this.equipos = equipos;
        this.invitaciones = invitaciones;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaEquipo ejecutar(String codigo) {
        var usuarioId = usuarioActual.idODenegar();

        Invitacion invitacion = invitaciones.buscarPorCodigo(codigo == null ? "" : codigo.trim().toUpperCase())
                .orElseThrow(() -> new NoEncontrado("Ese código de invitación no existe."));

        Equipo equipo = equipos.buscarPorId(invitacion.equipoId())
                .orElseThrow(() -> new NoEncontrado("el equipo", invitacion.equipoId()));

        // Si ya es miembro no se gasta un uso de la invitación: es un caso normal, no un error.
        if (equipos.buscarMembresia(equipo.id(), usuarioId).isPresent()) {
            throw new ReglaA3Incumplida("Ya sos parte del equipo «" + equipo.nombre() + "».");
        }

        invitacion.usar();          // el dominio decide si venció o se agotó
        invitaciones.guardar(invitacion);
        equipos.guardarMembresia(new Membresia(equipo.id(), usuarioId, RolEquipo.MIEMBRO));

        return new RespuestaEquipo(equipo.id(), equipo.nombre(), equipo.rubro(),
                RolEquipo.MIEMBRO.name(), equipos.listarMembresias(equipo.id()).size());
    }
}
