/**
 * <b>Puertos</b> del módulo coach (ver identidad/aplicacion/puertos para qué es un puerto).
 *
 * 💡 Son seis puertos para un módulo chico, y es a propósito: cada uno aísla algo que va a
 *    cambiar (el proveedor de LLM, el formato de los prompts, la política de privacidad, el
 *    tope de uso). Lo que cambia seguido conviene tenerlo detrás de una interfaz.
 */
package uy.raiza3.coach.aplicacion.puertos;
