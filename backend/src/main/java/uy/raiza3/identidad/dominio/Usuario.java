package uy.raiza3.identidad.dominio;

import java.time.Instant;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una persona que usa el sistema.
 *
 * 🔒 {@code hashPassword} guarda el HASH, nunca la contraseña. El dominio ni siquiera conoce
 *    el algoritmo: recibe el hash ya calculado por el puerto HasheadorPassword. Así, cambiar
 *    de PBKDF2 a BCrypt no toca esta clase.
 *
 * 💡 El email se normaliza a minúsculas al crear: "Ana@X.com" y "ana@x.com" son la misma
 *    persona, y si no se normaliza acá, se cuelan usuarios duplicados.
 */
public class Usuario extends Entidad {

    private final String email;
    private String nombre;
    private String hashPassword;
    private final Instant creadoEn;

    private Usuario(String email, String nombre, String hashPassword) {
        this.email = normalizarEmail(email);
        this.nombre = Limites.obligatorio(nombre, 100, "Nombre");
        this.hashPassword = java.util.Objects.requireNonNull(hashPassword, "hashPassword");
        this.creadoEn = Instant.now();
    }

    public Usuario(UUID id, String email, String nombre, String hashPassword, Instant creadoEn) {
        super(id);
        this.email = email;
        this.nombre = nombre;
        this.hashPassword = hashPassword;
        this.creadoEn = creadoEn;
    }

    public static Usuario registrar(String email, String nombre, String hashPassword) {
        return new Usuario(email, nombre, hashPassword);
    }

    private static String normalizarEmail(String email) {
        String e = Limites.obligatorio(email, 254, "Email").toLowerCase();
        // Validación mínima a propósito: validar emails con una expresión regular completa es
        // una trampa clásica (la especificación real es enorme). Lo que confirma que un email
        // existe es mandarle un mensaje, no una regex.
        if (!e.contains("@") || e.startsWith("@") || e.endsWith("@")) {
            throw new ReglaA3Incumplida("«" + email + "» no parece un email.");
        }
        return e;
    }

    public void cambiarNombre(String nuevo) {
        this.nombre = Limites.obligatorio(nuevo, 100, "Nombre");
    }

    public void cambiarHashPassword(String nuevoHash) {
        this.hashPassword = java.util.Objects.requireNonNull(nuevoHash, "nuevoHash");
    }

    public String email() {
        return email;
    }

    public String nombre() {
        return nombre;
    }

    public String hashPassword() {
        return hashPassword;
    }

    public Instant creadoEn() {
        return creadoEn;
    }
}
