package uy.raiza3.identidad.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.identidad.aplicacion.casosdeuso.IniciarSesion;
import uy.raiza3.identidad.aplicacion.casosdeuso.RegistrarUsuario;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.PedidoLogin;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaLogin;

/**
 * POST /api/auth/registro y POST /api/auth/login — HU-01.
 *
 * 💡 Son los dos únicos endpoints que no piden token, por razones obvias: son los que lo dan.
 */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final IniciarSesion iniciarSesion;
    private final RegistrarUsuario registrarUsuario;

    public AutenticacionController(IniciarSesion iniciarSesion, RegistrarUsuario registrarUsuario) {
        this.iniciarSesion = iniciarSesion;
        this.registrarUsuario = registrarUsuario;
    }

    /**
     * 💡 El DTO de entrada de la WEB es distinto del DTO del caso de uso, aunque hoy tengan los
     *    mismos dos campos. ¿Vale la pena? Sí: acá viven las anotaciones de validación de HTTP
     *    (@Email, @NotBlank), que son un detalle de la web. El caso de uso no tiene por qué
     *    cargar con ellas, y así se puede llamar desde un test sin pasar por la validación de
     *    Jakarta.
     */
    public record CuerpoLogin(
            @NotBlank(message = "Escribí tu email.") @Email(message = "Ese email no parece válido.") String email,
            @NotBlank(message = "Escribí tu contraseña.") String password) {
    }

    public record CuerpoRegistro(
            @NotBlank(message = "Escribí tu email.") @Email(message = "Ese email no parece válido.") String email,
            @NotBlank(message = "Escribí tu nombre.") String nombre,
            @NotBlank(message = "Elegí una contraseña.")
            @Size(min = 8, message = "La contraseña tiene que tener al menos 8 caracteres.") String password) {
    }

    @PostMapping("/login")
    public RespuestaLogin login(@Valid @RequestBody CuerpoLogin cuerpo) {
        return iniciarSesion.ejecutar(new PedidoLogin(cuerpo.email(), cuerpo.password()));
    }

    /** Crea la cuenta y deja la sesión iniciada: devuelve el mismo token que el login. */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaLogin registro(@Valid @RequestBody CuerpoRegistro cuerpo) {
        return registrarUsuario.ejecutar(cuerpo.email(), cuerpo.nombre(), cuerpo.password());
    }
}
