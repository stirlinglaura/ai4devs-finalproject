package uy.raiza3.coach.infraestructura;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import uy.raiza3.coach.aplicacion.puertos.LimitadorUso;

/**
 * Adaptador del puerto {@link LimitadorUso}: cupo diario de revisiones por equipo.
 *
 * ⚠️ PROVISORIO (entrega 1): el contador vive en memoria, así que se reinicia con la app y no
 *    funcionaría con dos instancias. Para un MVP de un solo contenedor alcanza.
 *    ⏳ ENTREGA 2: contar sobre la tabla revision_coach (que ya guarda fecha y equipo), que es
 *    la fuente de verdad real y no se pierde al reiniciar.
 *
 * 💡 La ventana es el DÍA CALENDARIO y no "las últimas 24 horas" a propósito: "mañana se te
 *    renuevan" es una explicación que se entiende; "en 6 horas y 23 minutos" no.
 */
@Component
public class LimitadorUsoEnMemoria implements LimitadorUso {

    private final int cupoDiario;
    private final Map<String, Integer> usosPorEquipoYDia = new ConcurrentHashMap<>();

    public LimitadorUsoEnMemoria(@Value("${raiza3.coach.cupo-diario-por-equipo:30}") int cupoDiario) {
        this.cupoDiario = cupoDiario;
    }

    @Override
    public boolean puedeRevisar(UUID equipoId) {
        return usos(equipoId) < cupoDiario;
    }

    @Override
    public void registrarUso(UUID equipoId) {
        usosPorEquipoYDia.merge(clave(equipoId), 1, Integer::sum);
    }

    @Override
    public int revisionesRestantes(UUID equipoId) {
        return Math.max(0, cupoDiario - usos(equipoId));
    }

    private int usos(UUID equipoId) {
        return usosPorEquipoYDia.getOrDefault(clave(equipoId), 0);
    }

    /** La fecha va en la clave: al cambiar el día, el contador del día anterior deja de contar. */
    private String clave(UUID equipoId) {
        return equipoId + "|" + LocalDate.now();
    }
}
