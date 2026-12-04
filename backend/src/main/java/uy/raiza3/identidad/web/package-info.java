/**
 * <b>Capa web</b> del módulo identidad: controladores REST.
 *
 * 📘 QUÉ HACE UN CONTROLADOR acá, y qué NO hace.
 *    HACE: recibir el pedido HTTP, validar la FORMA de los datos (@Valid), llamar a UN caso de
 *    uso y elegir el código de respuesta (200, 201, 204).
 *    NO HACE: reglas de negocio, consultas a la base, ni try/catch de errores de dominio
 *    (de eso se ocupa ManejadorErroresGlobal, en compartido/web).
 *
 * 💡 Si un controlador crece más de unas pocas líneas por método, casi siempre es porque se le
 *    metió lógica que pertenece a un caso de uso. Un controlador flaco es un buen controlador:
 *    todo lo que está acá es lo único que habría que reescribir si mañana la entrada fuera
 *    GraphQL o una cola de mensajes en vez de REST.
 */
package uy.raiza3.identidad.web;
