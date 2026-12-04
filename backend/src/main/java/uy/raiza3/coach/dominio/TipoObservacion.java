package uy.raiza3.coach.dominio;

/**
 * Qué clase de problema de MÉTODO detectó el coach.
 *
 * 📘 Fijate que ninguno es sobre ortografía ni sobre estilo: el coach cuida el método A3, no la
 *    redacción. Los tipos salen de los errores clásicos que describe el método:
 *
 *    • CONFUNDE_SINTOMA_CON_CAUSA — "el sistema está lento" no es una causa, es el síntoma.
 *    • HIPOTESIS_SIN_VERIFICAR — se afirma algo sin dato que lo respalde.
 *    • ATRIBUYE_A_PERSONAS — se culpa a alguien en vez de mirar el proceso.
 *    • FALTA_DATO — no hay número, fecha ni evidencia donde hace falta.
 *    • OBJETIVO_NO_MEDIBLE — "mejorar la calidad" no se puede verificar.
 *    • SALTO_LOGICO — el porqué siguiente no se deduce del anterior.
 *    • ALCANCE_DEMASIADO_AMPLIO — el problema es tan grande que no se puede resolver.
 */
public enum TipoObservacion {
    CONFUNDE_SINTOMA_CON_CAUSA,
    HIPOTESIS_SIN_VERIFICAR,
    ATRIBUYE_A_PERSONAS,
    FALTA_DATO,
    OBJETIVO_NO_MEDIBLE,
    SALTO_LOGICO,
    ALCANCE_DEMASIADO_AMPLIO
}
