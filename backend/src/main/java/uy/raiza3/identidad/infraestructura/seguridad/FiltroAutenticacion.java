package uy.raiza3.identidad.infraestructura.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import uy.raiza3.identidad.aplicacion.puertos.GeneradorToken;

/**
 * Lee el encabezado {@code Authorization: Bearer <JWT>} de cada pedido y, si el token es
 * válido, deja el id del usuario en {@link ContextoUsuario}.
 *
 * 📘 Es un ADAPTADOR DE ENTRADA: traduce "un pedido HTTP con un encabezado" a "este usuario
 *    está haciendo esto", que es lo único que entienden los casos de uso.
 *
 * 💡 El filtro NO rechaza los pedidos sin token: solo anota quién es si lo hay. Quien decide
 *    si hace falta estar autenticado es el caso de uso, con {@code usuarioActual.idODenegar()}.
 *    ¿Por qué así? Porque la autorización real de este sistema no es "estar logueado" sino
 *    "ser miembro de ESTE equipo", y esa pregunta solo se puede responder adentro, donde se
 *    sabe qué objeto se está tocando.
 *
 * ⏳ ENTREGA 2: al sumar Spring Security, este filtro se reemplaza por su cadena de filtros.
 */
@Component
public class FiltroAutenticacion extends OncePerRequestFilter {

    private static final String PREFIJO = "Bearer ";

    private final GeneradorToken tokens;

    public FiltroAutenticacion(GeneradorToken tokens) {
        this.tokens = tokens;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        try {
            String encabezado = pedido.getHeader("Authorization");
            if (encabezado != null && encabezado.startsWith(PREFIJO)) {
                tokens.validar(encabezado.substring(PREFIJO.length()))
                        .ifPresent(ContextoUsuario::establecer);
            }
            cadena.doFilter(pedido, respuesta);
        } finally {
            // 🔒 Siempre, incluso si el pedido falló: ver la advertencia en ContextoUsuario.
            ContextoUsuario.limpiar();
        }
    }
}
