package uy.raiza3.identidad.aplicacion;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uy.raiza3.identidad.ApiIdentidad;
import uy.raiza3.identidad.DatosEquipo;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.identidad.dominio.Membresia;

/**
 * Implementación de la API pública del módulo ({@link ApiIdentidad}).
 *
 * 📘 Acá se ve el patrón completo: la INTERFAZ está en el paquete raíz (es pública, otros
 *    módulos la usan) y la IMPLEMENTACIÓN está acá adentro (es un detalle, nadie de afuera la
 *    nombra). Spring inyecta la interfaz; el módulo informes nunca menciona esta clase.
 */
@Service
public class ServicioIdentidad implements ApiIdentidad {

    private final RepositorioEquipos equipos;

    public ServicioIdentidad(RepositorioEquipos equipos) {
        this.equipos = equipos;
    }

    @Override
    public boolean esMiembro(UUID equipoId, UUID usuarioId) {
        return equipos.buscarMembresia(equipoId, usuarioId).isPresent();
    }

    @Override
    public Optional<DatosEquipo> buscarEquipo(UUID equipoId) {
        return equipos.buscarPorId(equipoId)
                .map(e -> new DatosEquipo(e.id(), e.nombre(), e.rubro()));
    }

    @Override
    public boolean esAdmin(UUID equipoId, UUID usuarioId) {
        return equipos.buscarMembresia(equipoId, usuarioId).filter(Membresia::esAdmin).isPresent();
    }
}
