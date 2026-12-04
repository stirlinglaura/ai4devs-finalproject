package uy.raiza3.identidad.aplicacion.casosdeuso;

import java.util.List;
import org.springframework.stereotype.Service;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaEquipo;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.compartido.seguridad.UsuarioActual;

/** Caso de uso: los equipos del usuario que pide (HU-02). */
@Service
public class ListarEquipos {

    private final RepositorioEquipos equipos;
    private final UsuarioActual usuarioActual;

    public ListarEquipos(RepositorioEquipos equipos, UsuarioActual usuarioActual) {
        this.equipos = equipos;
        this.usuarioActual = usuarioActual;
    }

    public List<RespuestaEquipo> ejecutar() {
        var usuarioId = usuarioActual.idODenegar();

        // 🔒 Se listan los equipos DEL USUARIO, no todos: el filtro va en la consulta, no después.
        return equipos.listarDeUsuario(usuarioId).stream()
                .map(e -> {
                    String rol = equipos.buscarMembresia(e.id(), usuarioId)
                            .map(m -> m.rol().name())
                            .orElse("MIEMBRO");
                    int miembros = equipos.listarMembresias(e.id()).size();
                    return new RespuestaEquipo(e.id(), e.nombre(), e.rubro(), rol, miembros);
                })
                .toList();
    }
}
