package uy.raiza3.compartido.configuracion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Permite que el frontend de desarrollo (Vite, en otro puerto) hable con esta API.
 *
 * 📘 ¿QUÉ ES CORS? El navegador, por seguridad, no deja que una página servida por
 *    localhost:5173 haga pedidos a localhost:8080: son orígenes distintos. CORS es la forma en
 *    que el servidor declara "de estos orígenes sí acepto pedidos".
 *
 * 💡 En PRODUCCIÓN esto no se usa: ADR-009 dice que Spring Boot sirve el frontend ya compilado,
 *    así que el origen es el mismo y no hay CORS de por medio. Esta configuración existe solo
 *    para el desarrollo, donde conviene tener el servidor de Vite aparte (recarga en caliente).
 *
 * 🔒 Los orígenes se listan explícitamente, nunca con comodín. Un {@code *} junto con
 *    credenciales es, además de peligroso, algo que el navegador rechaza.
 */
@Configuration
public class ConfiguracionCors implements WebMvcConfigurer {

    private final String[] origenesPermitidos;

    public ConfiguracionCors(
            @Value("${raiza3.cors.origenes:http://localhost:5173,http://127.0.0.1:5173}") String origenes) {
        this.origenesPermitidos = origenes.split(",");
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**")
                .allowedOrigins(origenesPermitidos)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .maxAge(3600);
    }
}
