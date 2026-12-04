package uy.raiza3.informes.aplicacion.puertos;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.InformeA3;
import uy.raiza3.informes.dominio.TipoA3;

/**
 * Puerto de salida: guardar y recuperar el agregado InformeA3 COMPLETO.
 *
 * 📘 Regla de DDD: hay UN repositorio POR AGREGADO, no uno por tabla. No existe
 *    RepositorioMetricas ni RepositorioContramedidas, aunque sean tablas: se cargan y se
 *    guardan con su informe. Si cada hijo tuviera su repositorio, cualquiera podría modificar
 *    una contramedida sin pasar por el informe, y las reglas del método (la contramedida
 *    huérfana, por ejemplo) se podrían esquivar.
 */
public interface RepositorioInformes {

    /** Guarda el agregado completo e incrementa su versión. */
    void guardar(InformeA3 informe);

    Optional<InformeA3> buscarPorId(UUID id);

    /**
     * Los A3 de un equipo, con filtros opcionales.
     *
     * 🔒 El equipoId NO es opcional a propósito: así es imposible escribir por error una
     *    consulta que devuelva los A3 de todos los equipos.
     *
     * @param estado null = todos los estados
     * @param tipo   null = los dos tipos
     */
    List<InformeA3> listarDeEquipo(UUID equipoId, EstadoA3 estado, TipoA3 tipo);
}
