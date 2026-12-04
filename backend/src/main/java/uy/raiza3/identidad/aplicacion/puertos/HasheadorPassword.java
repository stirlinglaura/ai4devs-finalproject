package uy.raiza3.identidad.aplicacion.puertos;

/**
 * Puerto de salida: cómo se guardan y verifican las contraseñas.
 *
 * 🔒 Está detrás de un puerto por una razón concreta: los algoritmos de hash de contraseñas
 *    se vuelven obsoletos. El día que haya que pasar de PBKDF2 a Argon2, se escribe un
 *    adaptador nuevo y no se toca ni un caso de uso.
 */
public interface HasheadorPassword {

    /** @return el hash, con su salt y sus parámetros adentro (nunca la contraseña) */
    String hashear(String passwordEnClaro);

    /** Compara en tiempo constante, para no filtrar información por el tiempo de respuesta. */
    boolean coincide(String passwordEnClaro, String hashGuardado);
}
