/**
 * Código que todos los módulos pueden usar: tipos base del dominio (Entidad, RaizAgregado),
 * los errores comunes y el manejo de errores HTTP.
 *
 * 📘 Es un módulo ABIERTO (type = OPEN). Un módulo normal solo expone las clases de su
 *    paquete raíz; uno abierto expone también sus subpaquetes. Lo hacemos acá porque
 *    "compartido" no es un contexto de negocio, es la base común: que informes use
 *    compartido.dominio.Limites no es una violación de límites, es lo esperado.
 */
@org.springframework.modulith.ApplicationModule(
        type = org.springframework.modulith.ApplicationModule.Type.OPEN)
package uy.raiza3.compartido;
