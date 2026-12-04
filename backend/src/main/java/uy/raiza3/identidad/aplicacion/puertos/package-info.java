/**
 * <b>Puertos</b> del módulo identidad.
 *
 * 📘 ¿QUÉ ES UN PUERTO? Una interfaz que declara lo que la capa de aplicación NECESITA, escrita
 *    desde el punto de vista de quien la usa y no de quien la implementa. "Quiero guardar un
 *    usuario", no "quiero ejecutar un INSERT".
 *
 *    La implementación (el ADAPTADOR) vive en infraestructura. Por eso las flechas de
 *    dependencia apuntan siempre hacia adentro: aplicación no sabe que del otro lado hay
 *    PostgreSQL, un mapa en memoria o un archivo. Eso es la "inversión de dependencias", y es
 *    lo que hace que el dominio sea testeable sin base de datos y que cambiar de base no toque
 *    ninguna regla de negocio.
 */
package uy.raiza3.identidad.aplicacion.puertos;
