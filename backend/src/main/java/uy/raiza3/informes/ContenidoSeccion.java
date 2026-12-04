package uy.raiza3.informes;

import java.util.UUID;
import uy.raiza3.compartido.dominio.Rubro;

/**
 * El contenido de una sección de un A3, en texto plano, para que el coach pueda revisarla.
 *
 * 📘 Es un DTO de SALIDA (un "data transfer object": un paquete de datos sin comportamiento).
 *    El coach recibe esto y NO el InformeA3: así no tiene forma de modificar el A3 ni aunque
 *    quisiera. Eso es ADR-004 ("el coach solo sugiere") hecho cumplir por el tipo, no por un
 *    comentario pidiendo por favor.
 *
 * @param informeId  de qué informe salió
 * @param equipoId   de qué equipo es (el coach lo necesita para los límites de uso)
 * @param rubro      para que el prompt use el vocabulario del rubro
 * @param seccion    qué sección es
 * @param texto      el contenido ya aplanado (las listas vienen como texto con guiones)
 */
public record ContenidoSeccion(
        UUID informeId,
        UUID equipoId,
        Rubro rubro,
        Seccion seccion,
        String texto) {
}
