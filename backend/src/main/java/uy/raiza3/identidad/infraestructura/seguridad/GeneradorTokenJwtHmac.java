package uy.raiza3.identidad.infraestructura.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import uy.raiza3.identidad.aplicacion.puertos.GeneradorToken;

/**
 * Adaptador del puerto {@link GeneradorToken}: emite y valida un JWT firmado con HS256.
 *
 * 📘 ¿QUÉ ES UN JWT? Tres partes separadas por puntos, en Base64URL:
 *    {@code encabezado.contenido.firma}. El contenido NO está encriptado (cualquiera lo lee);
 *    lo que da la garantía es la FIRMA: sin la clave secreta no se puede fabricar un token
 *    válido, así que el servidor puede confiar en lo que dice sin guardar sesiones.
 *
 * 🔒 Por eso mismo: en el contenido NO van datos sensibles. Van el id del usuario, su email y
 *    el vencimiento, y nada más.
 *
 * ⚠️ Implementado con el JDK (Mac + Base64) para no agregar dependencias en la entrega 1. En
 *    la entrega 2, con Spring Security, lo natural es reemplazarlo por su soporte de JWT:
 *    otro adaptador del mismo puerto, sin tocar casos de uso.
 */
@Component
public class GeneradorTokenJwtHmac implements GeneradorToken {

    private static final String ALGORITMO_MAC = "HmacSHA256";
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_DEC = Base64.getUrlDecoder();

    private final ObjectMapper json = new ObjectMapper();
    private final byte[] clave;
    private final long vigenciaSegundos;

    public GeneradorTokenJwtHmac(
            @Value("${raiza3.jwt.secreto}") String secreto,
            @Value("${raiza3.jwt.vigencia-segundos:28800}") long vigenciaSegundos) {
        // Una clave corta hace que la firma se pueda romper por fuerza bruta: 32 bytes es el mínimo para HS256.
        if (secreto == null || secreto.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "raiza3.jwt.secreto tiene que tener al menos 32 bytes. Configuralo por variable de entorno.");
        }
        this.clave = secreto.getBytes(StandardCharsets.UTF_8);
        this.vigenciaSegundos = vigenciaSegundos;
    }

    @Override
    public String generar(UUID usuarioId, String email) {
        try {
            long ahora = Instant.now().getEpochSecond();
            String encabezado = B64.encodeToString(json.writeValueAsBytes(
                    Map.of("alg", "HS256", "typ", "JWT")));
            String contenido = B64.encodeToString(json.writeValueAsBytes(Map.of(
                    "sub", usuarioId.toString(),
                    "email", email,
                    "iat", ahora,
                    "exp", ahora + vigenciaSegundos)));

            String sinFirmar = encabezado + "." + contenido;
            return sinFirmar + "." + B64.encodeToString(firmar(sinFirmar));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el token.", e);
        }
    }

    @Override
    public Optional<UUID> validar(String token) {
        try {
            if (token == null) {
                return Optional.empty();
            }
            String[] partes = token.split("\\.");
            if (partes.length != 3) {
                return Optional.empty();
            }

            // 1. La firma primero: si no es nuestra, no se mira el contenido siquiera.
            byte[] firmaEsperada = firmar(partes[0] + "." + partes[1]);
            if (!java.security.MessageDigest.isEqual(firmaEsperada, B64_DEC.decode(partes[2]))) {
                return Optional.empty();
            }

            // 2. El vencimiento.
            Map<?, ?> contenido = json.readValue(B64_DEC.decode(partes[1]), Map.class);
            long exp = ((Number) contenido.get("exp")).longValue();
            if (Instant.now().getEpochSecond() >= exp) {
                return Optional.empty();
            }

            return Optional.of(UUID.fromString((String) contenido.get("sub")));
        } catch (Exception e) {
            // Un token mal formado no es un error del servidor: es simplemente un token inválido.
            return Optional.empty();
        }
    }

    private byte[] firmar(String datos) throws Exception {
        Mac mac = Mac.getInstance(ALGORITMO_MAC);
        mac.init(new SecretKeySpec(clave, ALGORITMO_MAC));
        return mac.doFinal(datos.getBytes(StandardCharsets.UTF_8));
    }
}
