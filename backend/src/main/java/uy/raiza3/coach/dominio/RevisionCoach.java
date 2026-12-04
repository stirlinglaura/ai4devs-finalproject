package uy.raiza3.coach.dominio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import uy.raiza3.compartido.dominio.RaizAgregado;
import uy.raiza3.informes.Seccion;

/**
 * Una revisión del coach: qué sección se revisó, con qué prompt y qué observaciones salieron.
 *
 * 📘 Es el agregado raíz del módulo coach, y sus hijas son las observaciones.
 *
 * 💡 Guarda MUCHOS metadatos (versión de prompt, modelo, tokens, latencia) y no es burocracia:
 *      • {@code hashContenido} permite no volver a llamar al modelo si la sección no cambió
 *        (cada llamada cuesta plata y tarda);
 *      • {@code versionPrompt} + {@code modelo} permiten saber, meses después, con qué se
 *        generó una observación; sin eso, cambiar un prompt es cambiar algo a ciegas;
 *      • tokens y latencia son lo único que después permite responder "¿cuánto nos cuesta?".
 */
public class RevisionCoach extends RaizAgregado {

    private final UUID informeId;
    private final Seccion seccion;
    private final String hashContenido;
    private final String versionPrompt;
    private final String modelo;
    private final int tokensEntrada;
    private final int tokensSalida;
    private final long latenciaMs;
    private final UUID solicitadaPorId;
    private final Instant creadaEn;
    private final List<Observacion> observaciones;

    public RevisionCoach(UUID informeId, Seccion seccion, String hashContenido, String versionPrompt,
                         String modelo, int tokensEntrada, int tokensSalida, long latenciaMs,
                         UUID solicitadaPorId, List<Observacion> observaciones) {
        this.informeId = informeId;
        this.seccion = seccion;
        this.hashContenido = hashContenido;
        this.versionPrompt = versionPrompt;
        this.modelo = modelo;
        this.tokensEntrada = tokensEntrada;
        this.tokensSalida = tokensSalida;
        this.latenciaMs = latenciaMs;
        this.solicitadaPorId = solicitadaPorId;
        this.observaciones = List.copyOf(observaciones);
        this.creadaEn = Instant.now();
    }

    /**
     * Huella del contenido revisado (SHA-256).
     *
     * 💡 Es la clave del caché: si el texto de la sección no cambió, el hash es el mismo y se
     *    devuelve la revisión anterior en lugar de pagar otra llamada al modelo.
     */
    public static String hashDe(String contenido) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((contenido == null ? "" : contenido).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular el hash del contenido.", e);
        }
    }

    public java.util.Optional<Observacion> buscarObservacion(UUID observacionId) {
        return observaciones.stream().filter(o -> o.id().equals(observacionId)).findFirst();
    }

    public UUID informeId() {
        return informeId;
    }

    public Seccion seccion() {
        return seccion;
    }

    public String hashContenido() {
        return hashContenido;
    }

    public String versionPrompt() {
        return versionPrompt;
    }

    public String modelo() {
        return modelo;
    }

    public int tokensEntrada() {
        return tokensEntrada;
    }

    public int tokensSalida() {
        return tokensSalida;
    }

    public long latenciaMs() {
        return latenciaMs;
    }

    public UUID solicitadaPorId() {
        return solicitadaPorId;
    }

    public Instant creadaEn() {
        return creadaEn;
    }

    public List<Observacion> observaciones() {
        return observaciones;
    }
}
