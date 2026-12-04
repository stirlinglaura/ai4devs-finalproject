package uy.raiza3.identidad.aplicacion.casosdeuso;

import org.springframework.stereotype.Service;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.PedidoCrearEquipo;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaEquipo;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.identidad.dominio.Equipo;
import uy.raiza3.identidad.dominio.Membresia;
import uy.raiza3.identidad.dominio.RolEquipo;

/**
 * Caso de uso: crear un equipo con su rubro (HU-02).
 *
 * 💡 Quien crea el equipo queda ADMIN automáticamente. Si no, el equipo nacería sin nadie que
 *    pueda invitar gente: un equipo de una sola persona que no puede crecer.
 */
@Service
public class CrearEquipo {

    private final RepositorioEquipos equipos;
    private final UsuarioActual usuarioActual;

    public CrearEquipo(RepositorioEquipos equipos, UsuarioActual usuarioActual) {
        this.equipos = equipos;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaEquipo ejecutar(PedidoCrearEquipo pedido) {
        var creadorId = usuarioActual.idODenegar();

        Equipo equipo = Equipo.crear(pedido.nombre(), pedido.rubro(), creadorId);
        equipos.guardar(equipo);
        equipos.guardarMembresia(new Membresia(equipo.id(), creadorId, RolEquipo.ADMIN));

        return new RespuestaEquipo(equipo.id(), equipo.nombre(), equipo.rubro(), RolEquipo.ADMIN.name(), 1);
    }
}
