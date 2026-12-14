package uy.raiza3.identidad.aplicacion.casosdeuso;

import org.springframework.stereotype.Service;

import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.PedidoLogin;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaLogin;
import uy.raiza3.identidad.aplicacion.puertos.GeneradorToken;
import uy.raiza3.identidad.aplicacion.puertos.HasheadorPassword;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioUsuarios;
import uy.raiza3.identidad.dominio.Usuario;

/**
 * Caso de uso: iniciar sesión (HU-01).
 *
 * 📘 UN CASO DE USO = UNA ACCIÓN que alguien quiere hacer con el sistema. Orquesta: busca lo
 *    que necesita por los puertos, le pide al dominio que decida, y guarda el resultado.
 *    No contiene reglas de negocio (esas están en el dominio) ni sabe de HTTP (eso es la web).
 *
 * 🔒 Fijate que el mensaje de error es el MISMO si el email no existe o si la contraseña está
 *    mal ("Email o contraseña incorrectos"). Distinguirlos le diría a un atacante qué emails
 *    están registrados, que es justo lo que necesita para el paso siguiente.
 */
@Service
public class IniciarSesion {

    private final RepositorioUsuarios usuarios;
    private final HasheadorPassword hasheador;
    private final GeneradorToken tokens;

    /**
     * 💡 Las dependencias entran por el CONSTRUCTOR y son interfaces (puertos), nunca clases
     *    concretas. Spring ve el constructor y pone los adaptadores solos; un test pone dobles
     *    de prueba, sin levantar nada.
     */
    public IniciarSesion(RepositorioUsuarios usuarios, HasheadorPassword hasheador, GeneradorToken tokens) {
        this.usuarios = usuarios;
        this.hasheador = hasheador;
        this.tokens = tokens;
    }

    public RespuestaLogin ejecutar(PedidoLogin pedido) {
        String email = pedido.email() == null ? "" : pedido.email().trim().toLowerCase();

        Usuario usuario = usuarios.buscarPorEmail(email)
                .orElseThrow(() -> new AccesoDenegado("Email o contraseña incorrectos."));

        if (!hasheador.coincide(pedido.password(), usuario.hashPassword())) {
            throw new AccesoDenegado("Email o contraseña incorrectos.");
        }

        String token = tokens.generar(usuario.id(), usuario.email());
        return new RespuestaLogin(token, usuario.id(), usuario.nombre(), usuario.email());
    }
}
