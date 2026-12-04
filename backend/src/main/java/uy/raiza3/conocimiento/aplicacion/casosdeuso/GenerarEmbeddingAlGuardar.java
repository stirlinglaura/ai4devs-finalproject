package uy.raiza3.conocimiento.aplicacion.casosdeuso;

import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import uy.raiza3.informes.dominio.eventos.InformeGuardado;

/**
 * Escucha {@code InformeGuardado} y regenera el embedding del A3.
 *
 * 📘 {@code @ApplicationModuleListener} de Spring Modulith hace tres cosas de una vez: corre el
 *    método de forma ASÍNCRONA (quien guardó el A3 ya recibió su respuesta), lo hace en su
 *    propia transacción, y recién después de que la transacción de quien publicó haya
 *    confirmado. Eso último importa: si el guardado del A3 falla y se deshace, acá no llega
 *    nada, y no queda un embedding de algo que no se guardó.
 *
 * 💡 Por eso generar embeddings no retrasa el guardado: es trabajo que cuesta plata y tiempo,
 *    y a la persona que está escribiendo el A3 no le importa.
 *
 * ⏳ ENTREGA 3 (P3): falta el cuerpo. Cuando esté, va a: pedirle a informes el texto de las
 *    secciones, generar el vector con GeneradorEmbeddings y guardarlo con RepositorioEmbeddings.
 *    Está acá ya para que la conexión por eventos esté armada y verificada por el test de
 *    arquitectura.
 */
@Component
public class GenerarEmbeddingAlGuardar {

    @ApplicationModuleListener
    public void al(InformeGuardado evento) {
        // TODO entrega 3 (P3): generar y guardar el embedding de evento.informeId().
        //      Ojo al guardarlo: el equipoId del evento va en la fila del embedding, para que
        //      la búsqueda pueda filtrar por equipo sin JOIN.
    }
}
