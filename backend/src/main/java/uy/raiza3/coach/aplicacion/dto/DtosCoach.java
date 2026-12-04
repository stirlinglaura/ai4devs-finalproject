package uy.raiza3.coach.aplicacion.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import uy.raiza3.coach.dominio.EstadoObservacion;
import uy.raiza3.coach.dominio.Severidad;
import uy.raiza3.coach.dominio.TipoObservacion;
import uy.raiza3.informes.Seccion;

/** DTO de los casos de uso del coach (ver DtosIdentidad para qué es un DTO). */
public final class DtosCoach {

    private DtosCoach() {
    }

    /**
     * El resultado de una revisión.
     *
     * @param desdeCache true si no se llamó al modelo porque la sección no había cambiado.
     *                   Se informa a propósito: que la persona sepa que está viendo la revisión
     *                   anterior y no una nueva.
     * @param revisionesRestantes cuántas revisiones le quedan al equipo
     */
    public record RespuestaRevision(
            UUID revisionId,
            UUID informeId,
            Seccion seccion,
            List<ObservacionSalida> observaciones,
            String versionPrompt,
            String modelo,
            boolean desdeCache,
            int revisionesRestantes,
            Instant creadaEn) {
    }

    public record ObservacionSalida(
            UUID id,
            TipoObservacion tipo,
            Severidad severidad,
            String mensaje,
            String pregunta,
            EstadoObservacion estado,
            UUID resueltaPorId,
            Instant resueltaEn) {
    }

    /** Entrada de PATCH /api/observaciones/{id}: aceptar o descartar. */
    public record PedidoResolverObservacion(EstadoObservacion estado) {
    }
}
