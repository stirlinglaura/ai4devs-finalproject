package uy.raiza3.coach.dominio;

/**
 * Qué tan importante es una observación del coach.
 *
 * 💡 Sirve para ORDENAR, no para bloquear: ninguna observación impide avanzar. Si el coach
 *    pudiera bloquear, pasaría a decidir, y eso es justo lo que ADR-004 no quiere.
 */
public enum Severidad {
    ALTA,
    MEDIA,
    BAJA
}
