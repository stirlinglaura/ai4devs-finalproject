/**
 * Módulo <b>informes</b>: el agregado InformeA3 y las reglas del método A3.
 *
 * 📘 LÍMITES DEL MÓDULO (los verifica ArquitecturaTest, no la buena voluntad).
 *    Lo que está en ESTE paquete raíz es la API pública: lo que otros módulos pueden usar
 *    ({@link uy.raiza3.informes.ApiInformes}, {@link uy.raiza3.informes.Seccion},
 *    {@link uy.raiza3.informes.ContenidoSeccion}).
 *    Los subpaquetes (dominio, aplicacion, infraestructura, web) son INTERNOS: si el módulo
 *    coach intentara importar uy.raiza3.informes.dominio.InformeA3, el test falla.
 *
 *    ¿Por qué tanto cuidado? Porque el día que coach pueda tocar el InformeA3 por dentro, se
 *    rompe ADR-004 (el coach solo sugiere) sin que nadie lo note en la revisión de un PR.
 *
 * {@code allowedDependencies} declara con quién puede hablar este módulo: con compartido
 * (base común) y con identidad (para preguntar si el usuario es miembro del equipo).
 * Si alguien agrega una dependencia hacia coach, el test falla.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Informes A3",
        allowedDependencies = {"compartido", "identidad"})
package uy.raiza3.informes;
