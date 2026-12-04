package uy.raiza3.coach.aplicacion.puertos;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import uy.raiza3.coach.dominio.RevisionCoach;
import uy.raiza3.informes.Seccion;

/** Puerto de salida: guardar y recuperar revisiones del coach. */
public interface RepositorioRevisiones {

    void guardar(RevisionCoach revision);

    Optional<RevisionCoach> buscarPorId(UUID id);

    /**
     * Busca una revisión ya hecha para el MISMO contenido.
     *
     * 💡 Este método ES el caché: si el texto de la sección no cambió, su hash es el mismo y
     *    se devuelve la revisión anterior sin llamar al modelo. Un caché basado en el contenido
     *    y no en el tiempo nunca devuelve algo desactualizado.
     */
    Optional<RevisionCoach> buscarPorContenido(UUID informeId, Seccion seccion, String hashContenido);

    List<RevisionCoach> listarDeInforme(UUID informeId);

    /**
     * La revisión que contiene esa observación.
     *
     * 💡 Existe porque la API identifica las observaciones solas
     *    (PATCH /api/observaciones/{id}), pero la observación es una entidad HIJA: se carga y
     *    se guarda con su revisión. El puerto expone la pregunta como la necesita el caso de
     *    uso, y cada adaptador la resuelve como pueda (un JOIN en SQL, un recorrido en memoria).
     */
    Optional<RevisionCoach> buscarPorObservacion(UUID observacionId);

    /** Cuántas revisiones pidió un equipo desde un momento dado (para el límite de uso). */
    int contarDesde(UUID equipoId, java.time.Instant desde);
}
