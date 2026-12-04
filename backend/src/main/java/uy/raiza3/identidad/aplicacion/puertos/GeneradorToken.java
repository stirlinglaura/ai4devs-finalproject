package uy.raiza3.identidad.aplicacion.puertos;

import java.util.Optional;
import java.util.UUID;

/** Puerto de salida: emitir y validar el token de sesión (JWT). */
public interface GeneradorToken {

    String generar(UUID usuarioId, String email);

    /** @return el id del usuario si el token es válido y no venció; vacío si no */
    Optional<UUID> validar(String token);
}
