package uy.raiza3.identidad.aplicacion.dto;

import java.util.List;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Rubro;

/**
 * DTO de los casos de uso de identidad.
 *
 * 📘 ¿QUÉ ES UN DTO? "Data Transfer Object": un paquete de datos sin comportamiento, para
 *    entrar o salir de la aplicación. ¿Por qué no devolver las entidades del dominio y listo?
 *    Por tres razones:
 *      • se filtrarían datos que no deben salir (el hash de la contraseña, por ejemplo);
 *      • la forma del JSON de la API quedaría atada al modelo interno: refactorizar el dominio
 *        rompería el frontend;
 *      • las entidades tienen comportamiento y reglas; un DTO es solo datos, y eso es justo lo
 *        que viaja por HTTP.
 *
 * 💡 Están todos en un archivo porque son records de 2 o 3 líneas: un archivo por cada uno
 *    serían 8 archivos de 4 líneas y nadie los encontraría.
 */
public final class DtosIdentidad {

    private DtosIdentidad() {
    }

    /** Entrada del login. */
    public record PedidoLogin(String email, String password) {
    }

    /** Salida del login: el token y los datos mínimos de la persona. */
    public record RespuestaLogin(String token, UUID usuarioId, String nombre, String email) {
    }

    public record PedidoCrearEquipo(String nombre, Rubro rubro) {
    }

    public record RespuestaEquipo(UUID id, String nombre, Rubro rubro, String rolDelUsuario, int cantidadDeMiembros) {
    }

    public record PedidoInvitacion(int usosMaximos) {
    }

    public record RespuestaInvitacion(String codigo, java.time.Instant expiraEn, int usosMaximos, int usos) {
    }

    public record PedidoRegistro(String email, String nombre, String password) {
    }

    /** Un integrante del equipo. Solo lo necesario para elegirlo en un selector. */
    public record RespuestaMiembro(UUID id, String nombre, String email, String rol) {
    }

    public record RespuestaEquipos(List<RespuestaEquipo> equipos) {
    }
}
