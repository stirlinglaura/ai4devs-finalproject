package uy.raiza3.informes.aplicacion.puertos;

import uy.raiza3.informes.dominio.eventos.InformeGuardado;

/**
 * Puerto de salida: publicar los eventos de dominio del módulo.
 *
 * 📘 ¿Por qué un puerto si Spring ya trae ApplicationEventPublisher? Para que los casos de uso
 *    no dependan de Spring. Un test verifica "se publicó InformeGuardado" con un doble de dos
 *    líneas, sin contexto de Spring de por medio.
 */
public interface PublicadorEventos {

    void publicar(InformeGuardado evento);
}
