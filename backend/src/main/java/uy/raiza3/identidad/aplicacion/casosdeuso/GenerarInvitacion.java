package uy.raiza3.identidad.aplicacion.casosdeuso;

import java.util.UUID;
import org.springframework.stereotype.Service;

import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaInvitacion;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioInvitaciones;
import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.identidad.dominio.Invitacion;
import uy.raiza3.identidad.dominio.Membresia;

/**
 * Caso de uso: generar un código de invitación (HU-02).
 *
 * 🔒 AUTORIZACIÓN POR OBJETO: no basta con estar logueado; hay que ser ADMIN DE ESTE equipo.
 *    Se verifica acá, en el caso de uso, no en la capa web: si mañana se agrega otra forma de
 *    entrar (un comando, una tarea), el control sigue estando.
 */
@Service
public class GenerarInvitacion {

    private final RepositorioEquipos equipos;
    private final RepositorioInvitaciones invitaciones;
    private final UsuarioActual usuarioActual;

    public GenerarInvitacion(RepositorioEquipos equipos, RepositorioInvitaciones invitaciones,
                             UsuarioActual usuarioActual) {
        this.equipos = equipos;
        this.invitaciones = invitaciones;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaInvitacion ejecutar(UUID equipoId, int usosMaximos) {
        UUID usuarioId = usuarioActual.idODenegar();

        Membresia membresia = equipos.buscarMembresia(equipoId, usuarioId)
                .orElseThrow(() -> new AccesoDenegado("No sos miembro de este equipo."));
        if (!membresia.esAdmin()) {
            throw new AccesoDenegado("Solo un administrador del equipo puede generar invitaciones.");
        }

        Invitacion invitacion = Invitacion.generar(equipoId, usuarioId, usosMaximos);
        invitaciones.guardar(invitacion);

        return new RespuestaInvitacion(invitacion.codigo(), invitacion.expiraEn(),
                invitacion.usosMaximos(), invitacion.usos());
    }
}
