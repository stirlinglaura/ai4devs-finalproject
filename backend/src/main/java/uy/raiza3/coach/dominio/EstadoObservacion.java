package uy.raiza3.coach.dominio;

/**
 * Qué hizo el equipo con una observación.
 *
 * 📘 DESCARTADA no es un fracaso del coach: el equipo conoce su contexto y a veces el coach se
 *    equivoca. Lo que importa es que la decisión quede REGISTRADA (quién y cuándo), porque esa
 *    traza es la que después permite saber si el coach sirve y en qué se equivoca seguido.
 */
public enum EstadoObservacion {
    PENDIENTE,
    ACEPTADA,
    DESCARTADA
}
