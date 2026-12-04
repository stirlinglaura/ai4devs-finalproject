package uy.raiza3.coach.dominio;

import java.time.Instant;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una observación del coach sobre una sección del A3.
 *
 * 📘 Cada observación trae un {@code mensaje} (qué ve) y una {@code pregunta} (qué debería
 *    preguntarse el equipo). La pregunta es obligatoria a propósito: un coach Lean pregunta,
 *    no dictamina. "Esto está mal, poné esto otro" le resuelve el A3 a alguien; "¿con qué dato
 *    sabés que esto es la causa?" le enseña el método.
 */
public class Observacion extends Entidad {

    private final TipoObservacion tipo;
    private final Severidad severidad;
    private final String mensaje;
    private final String pregunta;
    private EstadoObservacion estado;
    private UUID resueltaPorId;
    private Instant resueltaEn;

    public Observacion(TipoObservacion tipo, Severidad severidad, String mensaje, String pregunta) {
        this.tipo = java.util.Objects.requireNonNull(tipo, "tipo");
        this.severidad = java.util.Objects.requireNonNull(severidad, "severidad");
        this.mensaje = Limites.obligatorio(mensaje, Limites.MEDIO, "Mensaje de la observación");
        this.pregunta = Limites.obligatorio(pregunta, Limites.PREGUNTA, "Pregunta de la observación");
        this.estado = EstadoObservacion.PENDIENTE;
    }

    /** Acepta o descarta la observación, dejando registro de quién lo decidió y cuándo. */
    public void resolver(EstadoObservacion nuevoEstado, UUID usuarioId) {
        if (nuevoEstado != EstadoObservacion.ACEPTADA && nuevoEstado != EstadoObservacion.DESCARTADA) {
            throw new ReglaA3Incumplida("Una observación se acepta o se descarta.");
        }
        if (estado != EstadoObservacion.PENDIENTE) {
            throw new ReglaA3Incumplida("Esta observación ya estaba resuelta.");
        }
        this.estado = nuevoEstado;
        this.resueltaPorId = usuarioId;
        this.resueltaEn = Instant.now();
    }

    public TipoObservacion tipo() {
        return tipo;
    }

    public Severidad severidad() {
        return severidad;
    }

    public String mensaje() {
        return mensaje;
    }

    public String pregunta() {
        return pregunta;
    }

    public EstadoObservacion estado() {
        return estado;
    }

    public UUID resueltaPorId() {
        return resueltaPorId;
    }

    public Instant resueltaEn() {
        return resueltaEn;
    }
}
