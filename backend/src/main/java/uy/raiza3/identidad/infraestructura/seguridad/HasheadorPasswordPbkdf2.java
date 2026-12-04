package uy.raiza3.identidad.infraestructura.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.stereotype.Component;
import uy.raiza3.identidad.aplicacion.puertos.HasheadorPassword;

/**
 * Adaptador del puerto {@link HasheadorPassword} con PBKDF2-HMAC-SHA256 del JDK.
 *
 * 🔒 Tres cosas que hacen que esto sea un hash de contraseñas y no un hash cualquiera:
 *   1. SALT ALEATORIO por usuario: dos personas con la misma contraseña tienen hashes
 *      distintos, así una tabla precalculada (rainbow table) no sirve de nada.
 *   2. MUCHAS ITERACIONES (210.000, el valor que recomienda OWASP para PBKDF2-SHA256):
 *      hacen que probar contraseñas sea lento para quien ataca, sin molestar al login.
 *   3. COMPARACIÓN EN TIEMPO CONSTANTE: comparar con equals() tarda distinto según cuántos
 *      bytes coincidan, y ese tiempo filtra información. {@code MessageDigest.isEqual} no.
 *
 * ⚠️ Se usa PBKDF2 porque viene en el JDK y no agrega dependencias. Al activar Spring Security
 *    en la entrega 2, lo natural es pasar a BCrypt o Argon2: se escribe otro adaptador de este
 *    mismo puerto y no se toca ningún caso de uso.
 *
 * Formato guardado: {@code pbkdf2$<iteraciones>$<salt b64>$<hash b64>}. Guardar las iteraciones
 * adentro permite subirlas más adelante sin invalidar las contraseñas ya guardadas.
 */
@Component
public class HasheadorPasswordPbkdf2 implements HasheadorPassword {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 210_000;
    private static final int BYTES_SALT = 16;
    private static final int BITS_CLAVE = 256;
    private static final SecureRandom AZAR = new SecureRandom();

    @Override
    public String hashear(String passwordEnClaro) {
        byte[] salt = new byte[BYTES_SALT];
        AZAR.nextBytes(salt);
        byte[] hash = derivar(passwordEnClaro, salt, ITERACIONES);

        var b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERACIONES + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }

    @Override
    public boolean coincide(String passwordEnClaro, String hashGuardado) {
        if (passwordEnClaro == null || hashGuardado == null) {
            return false;
        }
        String[] partes = hashGuardado.split("\\$");
        if (partes.length != 4 || !"pbkdf2".equals(partes[0])) {
            return false;
        }
        int iteraciones = Integer.parseInt(partes[1]);
        byte[] salt = Base64.getDecoder().decode(partes[2]);
        byte[] esperado = Base64.getDecoder().decode(partes[3]);

        byte[] calculado = derivar(passwordEnClaro, salt, iteraciones);
        return java.security.MessageDigest.isEqual(esperado, calculado);
    }

    private byte[] derivar(String password, byte[] salt, int iteraciones) {
        try {
            KeySpec spec = new PBEKeySpec(
                    (password == null ? "" : password).toCharArray(), salt, iteraciones, BITS_CLAVE);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (Exception e) {
            // Si falta el algoritmo en la JVM no hay forma de seguir: es un error de instalación.
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña.", e);
        }
    }

    /** Solo para que el seed pueda crear usuarios de demo con una contraseña conocida. */
    static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
