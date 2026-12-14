package uy.raiza3.identidad.aplicacion.casosdeuso;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaMiembro;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioUsuarios;

/**
 * Caso de uso: los miembros de un equipo.
 *
 * 💡 La pantalla del A3 lo necesita para dos cosas concretas: elegir el facilitador y asignar
 *    responsables a las acciones del plan. Sin esta lista, la interfaz tendría que pedir que
 *    alguien pegue un UUID a mano.
 *
 * 🔒 Solo lo ven los miembros del propio equipo, y devuelve apenas id y nombre: la lista de
 *    integrantes de un equipo no es información que deba salir a cualquiera.
 */
@Service
public class ListarMiembros {

    private final RepositorioEquipos equipos;
    private final RepositorioUsuarios usuarios;
    private final UsuarioActual usuarioActual;

    public ListarMiembros(RepositorioEquipos equipos, RepositorioUsuarios usuarios, UsuarioActual usuarioActual) {
        this.equipos = equipos;
        this.usuarios = usuarios;
        this.usuarioActual = usuarioActual;
    }

    public List<RespuestaMiembro> ejecutar(UUID equipoId) {
        UUID usuarioId = usuarioActual.idODenegar();
        if (equipos.buscarMembresia(equipoId, usuarioId).isEmpty()) {
            throw new AccesoDenegado("No sos miembro de este equipo.");
        }

        return equipos.listarMembresias(equipoId).stream()
                .map(m -> usuarios.buscarPorId(m.usuarioId())
                        .map(u -> new RespuestaMiembro(u.id(), u.nombre(), u.email(), m.rol().name()))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }
}
