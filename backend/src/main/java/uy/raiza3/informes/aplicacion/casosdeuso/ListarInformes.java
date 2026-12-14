package uy.raiza3.informes.aplicacion.casosdeuso;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import uy.raiza3.identidad.ApiIdentidad;
import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.aplicacion.MapeadorInformes;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.ResumenInforme;
import uy.raiza3.informes.aplicacion.puertos.RepositorioInformes;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.TipoA3;

/**
 * Caso de uso: listar los A3 de un equipo, con filtros por estado y tipo (HU-04).
 *
 * 🔒 Se verifica la membresía ANTES de consultar, y el equipoId va en la consulta: nunca se
 *    traen todos los informes para filtrarlos después en memoria. Filtrar después es cómodo
 *    y es la forma habitual de que un dato se escape.
 */
@Service
public class ListarInformes {

    private final RepositorioInformes informes;
    private final ApiIdentidad identidad;
    private final UsuarioActual usuarioActual;

    public ListarInformes(RepositorioInformes informes, ApiIdentidad identidad, UsuarioActual usuarioActual) {
        this.informes = informes;
        this.identidad = identidad;
        this.usuarioActual = usuarioActual;
    }

    public List<ResumenInforme> ejecutar(UUID equipoId, EstadoA3 estado, TipoA3 tipo) {
        UUID usuarioId = usuarioActual.idODenegar();
        if (!identidad.esMiembro(equipoId, usuarioId)) {
            throw new AccesoDenegado("No sos miembro de este equipo.");
        }
        return informes.listarDeEquipo(equipoId, estado, tipo).stream()
                .map(MapeadorInformes::aResumen)
                .toList();
    }
}
