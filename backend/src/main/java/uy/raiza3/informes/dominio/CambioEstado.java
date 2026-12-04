package uy.raiza3.informes.dominio;

import java.time.Instant;
import java.util.UUID;

/**
 * Una línea del historial: quién movió el A3 de un estado a otro, y cuándo.
 *
 * 📘 Es un VALUE OBJECT inmutable y además un registro de auditoría: nunca se edita ni se
 *    borra. El historial es parte del valor de un A3 (cuenta la historia de cómo se resolvió
 *    el problema) y, en una No conformidad, es lo que mira una auditoría.
 */
public record CambioEstado(
        EstadoA3 estadoAnterior,
        EstadoA3 estadoNuevo,
        UUID usuarioId,
        Instant ocurridoEn) {
}
