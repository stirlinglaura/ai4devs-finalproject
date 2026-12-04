package uy.raiza3.informes.dominio;

/**
 * Los dos tipos de A3 que maneja RaízA3.
 *
 * 📘 ADR-011: UN SOLO AGREGADO para los dos tipos, no dos modelos paralelos.
 *    El método y las 7 secciones son iguales; la No conformidad solo AGREGA datos
 *    (origen, norma, requisito, corrección inmediata, verificación de eficacia) y reglas
 *    extra dentro de los mismos métodos de validación.
 */
public enum TipoA3 {

    /** Mejora continua: el equipo elige un problema que quiere resolver. */
    MEJORA,

    /**
     * No conformidad (ISO): algo incumplió un requisito y hay que responder formalmente.
     * Agrega dos reglas: no se analiza sin corrección inmediata registrada, y no se cierra
     * sin verificación de eficacia.
     */
    NO_CONFORMIDAD
}
