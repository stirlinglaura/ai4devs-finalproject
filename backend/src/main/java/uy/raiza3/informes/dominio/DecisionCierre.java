package uy.raiza3.informes.dominio;

/**
 * Qué decide el equipo al cerrar el A3. Es la "A" de PDCA (Act).
 *
 * 📘 En Lean, cerrar un A3 no es archivarlo: es decidir qué hacer con lo aprendido.
 *    Si funcionó, se estandariza (pasa a ser la nueva forma de trabajar).
 *    Si no funcionó, se itera (el aprendizaje alimenta un A3 nuevo).
 */
public enum DecisionCierre {
    ESTANDARIZAR,
    ITERAR
}
