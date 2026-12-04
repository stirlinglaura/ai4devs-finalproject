package uy.raiza3.coach.aplicacion.puertos;

import java.util.UUID;

/**
 * Puerto de salida: el límite de revisiones por equipo.
 *
 * 💡 Cada revisión le cuesta plata a quien paga la API. Sin un tope, un equipo entusiasta (o un
 *    bucle mal hecho en el frontend) puede gastar el presupuesto de un mes en una tarde. Cuando
 *    se pasa del tope, la API responde 429 Too Many Requests.
 */
public interface LimitadorUso {

    /** @return true si el equipo todavía puede pedir una revisión */
    boolean puedeRevisar(UUID equipoId);

    /** Anota una revisión consumida. */
    void registrarUso(UUID equipoId);

    /** Cuántas le quedan hoy (para mostrarlo en la pantalla antes de que se agoten). */
    int revisionesRestantes(UUID equipoId);
}
