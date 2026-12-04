package uy.raiza3.informes.infraestructura.persistencia;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import uy.raiza3.informes.aplicacion.puertos.PublicadorEventos;
import uy.raiza3.informes.dominio.eventos.InformeGuardado;

/**
 * Adaptador del puerto {@link PublicadorEventos} usando el mecanismo de eventos de Spring.
 *
 * 📘 Del otro lado, el módulo conocimiento escucha con {@code @ApplicationModuleListener} de
 *    Spring Modulith, que además hace el manejo asíncrono y transaccional. Quien publica no
 *    sabe quién escucha: por eso se puede agregar un módulo que reaccione a este evento sin
 *    tocar una línea de informes.
 */
@Component
public class PublicadorEventosSpring implements PublicadorEventos {

    private final ApplicationEventPublisher publicador;

    public PublicadorEventosSpring(ApplicationEventPublisher publicador) {
        this.publicador = publicador;
    }

    @Override
    public void publicar(InformeGuardado evento) {
        publicador.publishEvent(evento);
    }
}
