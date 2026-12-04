/**
 * Eventos de dominio que publica el módulo informes.
 *
 * 📘 Está marcado como "interfaz nombrada" (named interface) de Modulith: aunque sea un
 *    subpaquete interno, los eventos SÍ son parte del contrato público, porque otros módulos
 *    los escuchan. Así conocimiento puede importar InformeGuardado sin violar los límites,
 *    pero sigue sin poder tocar uy.raiza3.informes.dominio.InformeA3.
 *
 * 💡 ¿Por qué eventos y no una llamada directa? Porque generar el embedding de un A3 tarda y
 *    cuesta. Con un evento, quien guarda el A3 recibe su respuesta enseguida y el embedding
 *    se calcula después, sin bloquear a nadie.
 */
@org.springframework.modulith.NamedInterface("eventos")
package uy.raiza3.informes.dominio.eventos;
