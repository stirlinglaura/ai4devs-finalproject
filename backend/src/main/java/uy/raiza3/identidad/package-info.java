/**
 * Módulo <b>identidad</b>: usuarios, autenticación, equipos (con su rubro), membresías e
 * invitaciones por código.
 *
 * 📘 Es el módulo de más abajo: no depende de ningún otro (solo de compartido). Los demás le
 *    preguntan cosas a él, nunca al revés. Si algún día identidad necesitara algo de informes,
 *    sería señal de que una responsabilidad está en el módulo equivocado.
 *
 * API pública (lo que está en este paquete raíz): {@link uy.raiza3.identidad.ApiIdentidad} y
 * {@link uy.raiza3.identidad.DatosEquipo}.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Identidad",
        allowedDependencies = {"compartido"})
package uy.raiza3.identidad;
