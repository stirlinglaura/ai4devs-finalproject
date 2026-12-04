/**
 * Módulo <b>conocimiento</b> (P3): embeddings y búsqueda de A3 similares.
 *
 * 📘 Es el módulo más desacoplado de todos: no lo llama nadie para escribir. REACCIONA al
 *    evento {@code InformeGuardado} y genera el embedding por su cuenta, de forma asíncrona.
 *    Si este módulo se cayera, el resto del sistema seguiría funcionando igual (se perdería la
 *    búsqueda de similares, nada más). Eso es lo que se busca con los eventos.
 *
 * 🔒 Toda búsqueda de similares filtra por {@code equipo_id} EN LA CONSULTA SQL. Es la regla
 *    más importante del módulo: un buscador semántico que no filtre por equipo es la forma más
 *    directa de mostrarle a una empresa los problemas de otra.
 *
 * ⏳ ENTREGA 3 (P3): este módulo está apenas esbozado. Lo que falta es el adaptador real de
 *    embeddings y la consulta con pgvector (ADR-002). La estructura está para que se vea dónde
 *    va y para que ArquitecturaTest verifique sus límites desde ahora.
 *
 * 💡 {@code informes::eventos} en allowedDependencies: solo puede usar los EVENTOS de informes,
 *    ni su API ni su dominio. Es la dependencia más chica que existe en el sistema.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Conocimiento",
        allowedDependencies = {"compartido", "informes::eventos", "informes"})
package uy.raiza3.conocimiento;
