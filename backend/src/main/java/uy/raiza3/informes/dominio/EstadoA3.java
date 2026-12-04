package uy.raiza3.informes.dominio;

/**
 * Estados del A3, que son el ciclo PDCA de Lean:
 *
 * <pre>
 *   BORRADOR ─────► ANALISIS ─────► IMPLEMENTACION ─────► SEGUIMIENTO ─────► CERRADO
 *     PLAN           PLAN                DO                  CHECK             ACT
 *  (el problema)  (la causa)        (las acciones)        (¿funcionó?)    (estandarizar)
 * </pre>
 *
 * 💡 El orden de las constantes ES la secuencia: no se saltean etapas ni se vuelve atrás.
 *    Volver atrás parece cómodo, pero rompe la trazabilidad de un A3 (que es su razón de ser:
 *    contar la historia de cómo se resolvió el problema).
 */
public enum EstadoA3 {

    BORRADOR,
    ANALISIS,
    IMPLEMENTACION,
    SEGUIMIENTO,
    CERRADO;

    /** @return el estado que sigue, o vacío si ya está cerrado. */
    public java.util.Optional<EstadoA3> siguiente() {
        int i = ordinal();
        return i + 1 < values().length
                ? java.util.Optional.of(values()[i + 1])
                : java.util.Optional.empty();
    }

    /** ¿{@code destino} es exactamente el estado que sigue a este? */
    public boolean esSiguiente(EstadoA3 destino) {
        return siguiente().filter(s -> s == destino).isPresent();
    }

    /** Nombre legible, para los mensajes de error que lee la persona. */
    public String legible() {
        return switch (this) {
            case BORRADOR -> "Borrador";
            case ANALISIS -> "Análisis";
            case IMPLEMENTACION -> "Implementación";
            case SEGUIMIENTO -> "Seguimiento";
            case CERRADO -> "Cerrado";
        };
    }
}
