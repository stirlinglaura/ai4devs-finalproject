/**
 * <b>Adaptadores de persistencia</b> del módulo identidad.
 *
 * ⏳ ENTREGA 2: acá van los @Entity de JPA, los repositorios de Spring Data y los mapeadores
 *    hacia el dominio. Hoy hay adaptadores EN MEMORIA, que implementan los mismos puertos.
 *
 * 📘 Y eso es exactamente lo que demuestra para qué sirve la arquitectura hexagonal: se puede
 *    cambiar la base de datos entera —de un mapa en memoria a PostgreSQL— y no se toca ni una
 *    línea del dominio ni de los casos de uso. Lo único que cambia es qué clase implementa el
 *    puerto.
 */
package uy.raiza3.identidad.infraestructura.persistencia;
