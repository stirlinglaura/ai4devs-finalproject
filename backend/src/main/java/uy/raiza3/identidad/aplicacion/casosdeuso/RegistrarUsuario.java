package uy.raiza3.identidad.aplicacion.casosdeuso;

import org.springframework.stereotype.Service;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaLogin;
import uy.raiza3.identidad.aplicacion.puertos.GeneradorToken;
import uy.raiza3.identidad.aplicacion.puertos.HasheadorPassword;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioUsuarios;
import uy.raiza3.identidad.dominio.Usuario;

/**
 * Caso de uso: crear una cuenta (HU-01).
 *
 * 💡 Deja la sesión iniciada: devuelve el token igual que el login. Obligar a loguearse justo
 *    después de registrarse es un paso de más que no protege nada.
 */
@Service
public class RegistrarUsuario {

    /** Mínimo de caracteres de la contraseña. */
    private static final int LARGO_MINIMO_PASSWORD = 8;

    private final RepositorioUsuarios usuarios;
    private final HasheadorPassword hasheador;
    private final GeneradorToken tokens;

    public RegistrarUsuario(RepositorioUsuarios usuarios, HasheadorPassword hasheador, GeneradorToken tokens) {
        this.usuarios = usuarios;
        this.hasheador = hasheador;
        this.tokens = tokens;
    }

    public RespuestaLogin ejecutar(String email, String nombre, String passwordEnClaro) {
        Usuario usuario = crear(email, nombre, passwordEnClaro);
        return new RespuestaLogin(
                tokens.generar(usuario.id(), usuario.email()),
                usuario.id(), usuario.nombre(), usuario.email());
    }

    /**
     * Crea el usuario sin iniciar sesión. Lo usa el seed del perfil demo, que necesita los
     * usuarios pero no sus tokens.
     */
    public Usuario crear(String email, String nombre, String passwordEnClaro) {
        if (passwordEnClaro == null || passwordEnClaro.length() < LARGO_MINIMO_PASSWORD) {
            throw new ReglaA3Incumplida(
                    "La contraseña tiene que tener al menos " + LARGO_MINIMO_PASSWORD + " caracteres.");
        }
        String normalizado = email == null ? "" : email.trim().toLowerCase();
        if (usuarios.existeEmail(normalizado)) {
            throw new ReglaA3Incumplida("Ya hay una cuenta con ese email.");
        }

        Usuario usuario = Usuario.registrar(normalizado, nombre, hasheador.hashear(passwordEnClaro));
        usuarios.guardar(usuario);
        return usuario;
    }
}
