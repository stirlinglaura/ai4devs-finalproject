package uy.raiza3.identidad.aplicacion.puertos;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import uy.raiza3.identidad.dominio.Equipo;
import uy.raiza3.identidad.dominio.Membresia;

/**
 * Puerto de salida: equipos y sus membresías.
 *
 * 💡 Las membresías viven en el mismo repositorio que los equipos porque se consultan juntas
 *    casi siempre ("los equipos de este usuario"). Partirlas en dos repositorios obligaría a
 *    dos viajes a la base para responder la pregunta más frecuente del sistema.
 */
public interface RepositorioEquipos {

    void guardar(Equipo equipo);

    Optional<Equipo> buscarPorId(UUID id);

    void guardarMembresia(Membresia membresia);

    Optional<Membresia> buscarMembresia(UUID equipoId, UUID usuarioId);

    /** Los equipos a los que pertenece el usuario. */
    List<Equipo> listarDeUsuario(UUID usuarioId);

    List<Membresia> listarMembresias(UUID equipoId);
}
