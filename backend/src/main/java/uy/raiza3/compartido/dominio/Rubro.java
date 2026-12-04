package uy.raiza3.compartido.dominio;

/**
 * Rubro (sector) de un equipo. Determina las categorías de Ishikawa válidas, las plantillas
 * sugeridas y el vocabulario que usa el coach.
 *
 * 📘 ¿Por qué está en "compartido" y no en identidad o informes? Porque lo usan los dos:
 *    el equipo lo elige (identidad) y cada A3 lo copia al crearse (informes). Es vocabulario
 *    común, no el modelo de un contexto.
 *
 * ⚠️ El enum solo lista QUÉ rubros existen. El CONTENIDO de cada rubro (categorías, plantillas,
 *    contexto del coach) es un archivo .yml en resources/rubros/ — ADR-010: agregar un rubro
 *    no debe requerir programar. Si agregás un valor acá, agregá su .yml y la migración del CHECK.
 */
public enum Rubro {
    SOFTWARE,
    INDUSTRIA_AGRO,
    GESTION_SERVICIOS
}
