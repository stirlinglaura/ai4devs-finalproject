package uy.raiza3.coach.aplicacion.puertos;

import java.util.UUID;

/**
 * Puerto de salida: el límite de revisiones por equipo.
 *
 * 💡 Cada revisión le cuesta plata a quien paga la API. Sin un tope, un equipo entusiasta (o un
 *    bucle mal hecho en el frontend) puede gastar el presupuesto de un mes en una tarde. Cuando
 *    se pasa del tope, la API responde 429 Too Many Requests.
 *
 * ⏳ ENTREGA 2 (T-14): hoy el tope es un cupo diario por EQUIPO. Lo decidido, y lo que promete
 *    la documentación (ficha LLM10, §2, modelo de datos, API y criterio de T-14), es un límite
 *    por USUARIO y por MINUTO más un presupuesto mensual con corte. El cambio toca la firma de
 *    este puerto: va a necesitar el usuario, no solo el equipo.
 */
public interface LimitadorUso {

    /** @return true si el equipo todavía puede pedir una revisión */
    boolean puedeRevisar(UUID equipoId);

    /** Anota una revisión consumida. */
    void registrarUso(UUID equipoId);

    /** Cuántas le quedan hoy (para mostrarlo en la pantalla antes de que se agoten). */
    int revisionesRestantes(UUID equipoId);
}
