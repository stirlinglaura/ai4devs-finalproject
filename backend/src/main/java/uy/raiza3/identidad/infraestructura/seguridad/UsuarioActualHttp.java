package uy.raiza3.identidad.infraestructura.seguridad;

import java.util.UUID;
import org.springframework.stereotype.Component;

import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.seguridad.UsuarioActual;

/**
 * Adaptador del puerto {@link UsuarioActual} para el mundo HTTP: lee lo que dejó el
 * {@link FiltroAutenticacion}.
 *
 * 💡 Acá se ve el valor del puerto: en un test se usa otra implementación que devuelve un id
 *    fijo, y el caso de uso no se entera de que no hay ningún servidor web corriendo.
 */
@Component
public class UsuarioActualHttp implements UsuarioActual {

    @Override
    public UUID idODenegar() {
        return ContextoUsuario.actual()
                .orElseThrow(() -> new AccesoDenegado("Tenés que iniciar sesión para hacer esto."));
    }
}
