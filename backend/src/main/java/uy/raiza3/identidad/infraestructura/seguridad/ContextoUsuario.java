package uy.raiza3.identidad.infraestructura.seguridad;

import java.util.Optional;
import java.util.UUID;

/**
 * Guarda quién está autenticado durante UN pedido HTTP.
 *
 * 📘 Usa un ThreadLocal: una variable cuyo valor es distinto en cada hilo. Como el servidor
 *    atiende cada pedido en su propio hilo, cada pedido ve su propio usuario.
 *
 * ⚠️ Un ThreadLocal que no se limpia es una fuga de memoria Y un agujero de seguridad: el hilo
 *    se reutiliza para el pedido siguiente y el usuario anterior quedaría pegado. Por eso el
 *    filtro llama a {@link #limpiar()} en un bloque finally, siempre.
 */
public final class ContextoUsuario {

    private static final ThreadLocal<UUID> ACTUAL = new ThreadLocal<>();

    private ContextoUsuario() {
    }

    static void establecer(UUID usuarioId) {
        ACTUAL.set(usuarioId);
    }

    static void limpiar() {
        ACTUAL.remove();
    }

    public static Optional<UUID> actual() {
        return Optional.ofNullable(ACTUAL.get());
    }
}
