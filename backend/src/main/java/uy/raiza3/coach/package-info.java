/**
 * Módulo <b>coach</b>: la revisión con IA.
 *
 * 📘 ADR-004, LA DECISIÓN QUE DEFINE ESTE MÓDULO: <b>el coach solo sugiere</b>. No tiene ni una
 *    operación de escritura sobre el A3. Cada observación se acepta o se descarta y queda
 *    registrada.
 *
 *    ¿Por qué no dejar que complete el A3, si el modelo "sabe" hacerlo? Porque el objetivo del
 *    producto es que el EQUIPO aprenda el método A3. Un coach que escribe por vos produce A3
 *    perfectos y equipos que no entendieron nada; el valor estaba en el razonamiento, no en el
 *    documento.
 *
 * 💡 La restricción no es un acuerdo: está en el tipo. {@code allowedDependencies} deja a coach
 *    hablar solo con informes, y la única puerta de informes ({@link uy.raiza3.informes.ApiInformes})
 *    no tiene métodos de escritura. Si alguien intentara saltearlo, ArquitecturaTest falla.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Coach",
        allowedDependencies = {"compartido", "informes", "identidad"})
package uy.raiza3.coach;
