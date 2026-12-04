package uy.raiza3.informes.dominio;

/**
 * Hacia dónde tiene que moverse una métrica para que sea una mejora.
 *
 * 💡 Sin este dato no se puede saber si el resultado fue bueno: bajar el scrap de 8% a 3%
 *    es una mejora, pero bajar la satisfacción de 8 a 3 es un desastre. El número solo
 *    no alcanza; hace falta el sentido.
 */
public enum SentidoMetrica {
    MENOR_ES_MEJOR,
    MAYOR_ES_MEJOR
}
