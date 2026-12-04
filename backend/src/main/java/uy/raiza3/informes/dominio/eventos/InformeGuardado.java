package uy.raiza3.informes.dominio.eventos;

import java.time.Instant;
import java.util.UUID;

/**
 * Se publica cada vez que se guarda un A3. Lo escucha el módulo conocimiento para regenerar
 * el embedding y así poder buscar A3 similares (P3).
 *
 * 📘 CONCEPTO DDD: EVENTO DE DOMINIO. Es un hecho que ya pasó, por eso el nombre está en
 *    pasado ("InformeGuardado", no "GuardarInforme"). Quien lo publica no sabe ni le importa
 *    quién lo escucha: eso es lo que mantiene los módulos despegados entre sí.
 *
 * 💡 Lleva el equipoId además del informeId porque la búsqueda de similares SIEMPRE filtra
 *    por equipo: nadie puede ver los A3 de otra empresa, ni siquiera a través del buscador.
 */
public record InformeGuardado(
        UUID informeId,
        UUID equipoId,
        Instant ocurridoEn) {

    public InformeGuardado(UUID informeId, UUID equipoId) {
        this(informeId, equipoId, Instant.now());
    }
}
