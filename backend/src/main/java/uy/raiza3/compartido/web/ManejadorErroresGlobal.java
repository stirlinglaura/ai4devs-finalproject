package uy.raiza3.compartido.web;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.dominio.excepciones.ConflictoDeVersion;
import uy.raiza3.compartido.dominio.excepciones.LimiteDeUsoExcedido;
import uy.raiza3.compartido.dominio.excepciones.NoEncontrado;

/**
 * Traduce los errores del dominio a respuestas HTTP con Problem Details (RFC 9457).
 *
 * 📘 ¿Qué es un "problem+json"? Un formato estándar de cuerpo de error, con campos fijos
 *    ({@code type}, {@code title}, {@code status}, {@code detail}) más los que agregue cada
 *    aplicación. El frontend puede entonces tratar los errores de forma uniforme en vez de
 *    adivinar qué viene en cada endpoint.
 *
 * 🔒 Regla dura: NUNCA se devuelve un stack trace. Un stack trace le cuenta a cualquiera qué
 *    librerías y rutas usás; además, a la persona usuaria no le sirve de nada.
 *
 * 💡 Un solo lugar para todos los errores: los controladores quedan limpios, sin try/catch.
 */
@RestControllerAdvice
public class ManejadorErroresGlobal {

    private static final String BASE_TIPOS = "https://raiza3.uy/errores/";

    /**
     * Regla del método A3 incumplida → 422.
     *
     * Devuelve la LISTA COMPLETA de faltantes en el campo {@code faltantes}, para que la
     * pantalla pueda marcar todo lo que falta de una sola vez.
     */
    @ExceptionHandler(ReglaA3Incumplida.class)
    public ProblemDetail reglaIncumplida(ReglaA3Incumplida e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        p.setType(URI.create(BASE_TIPOS + "regla-a3-incumplida"));
        p.setTitle("No se puede avanzar todavía");
        // El singular importa: "Faltan 1 cosas" delata una pantalla descuidada.
        int cuantas = e.faltantes().size();
        p.setDetail(cuantas == 1 ? "Falta 1 cosa por completar." : "Faltan " + cuantas + " cosas por completar.");
        p.setProperty("faltantes", e.faltantes());
        return p;
    }

    /** Cambio concurrente sobre el mismo A3 → 409. */
    @ExceptionHandler(ConflictoDeVersion.class)
    public ProblemDetail conflicto(ConflictoDeVersion e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        p.setType(URI.create(BASE_TIPOS + "conflicto-de-version"));
        p.setTitle("Alguien más guardó cambios");
        p.setDetail(e.getMessage());
        p.setProperty("versionLeida", e.versionLeida());
        p.setProperty("versionActual", e.versionActual());
        return p;
    }

    /** No es miembro del equipo dueño del A3, o no es quien puede hacer eso → 403. */
    @ExceptionHandler(AccesoDenegado.class)
    public ProblemDetail accesoDenegado(AccesoDenegado e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        p.setType(URI.create(BASE_TIPOS + "acceso-denegado"));
        p.setTitle("No tenés permiso para esto");
        p.setDetail(e.getMessage());
        return p;
    }

    /**
     * Se agotó el cupo de revisiones del coach → 429.
     *
     * 💡 Devuelve {@code reintentarEn} en el cuerpo para que la pantalla pueda mostrar cuándo
     *    se habilita de nuevo, en lugar de un botón que falla sin explicación.
     */
    @ExceptionHandler(LimiteDeUsoExcedido.class)
    public ProblemDetail limiteExcedido(LimiteDeUsoExcedido e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.TOO_MANY_REQUESTS);
        p.setType(URI.create(BASE_TIPOS + "limite-de-uso-excedido"));
        p.setTitle("Se agotaron las revisiones del coach");
        p.setDetail(e.getMessage());
        p.setProperty("reintentarEnSegundos", e.reintentarEnSegundos());
        return p;
    }

    @ExceptionHandler(NoEncontrado.class)
    public ProblemDetail noEncontrado(NoEncontrado e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        p.setType(URI.create(BASE_TIPOS + "no-encontrado"));
        p.setTitle("No se encontró lo que buscabas");
        p.setDetail(e.getMessage());
        return p;
    }

    /**
     * Falla la validación de FORMA del DTO de entrada (@Valid) → 400, con el detalle por campo.
     *
     * 💡 Ojo con la diferencia: acá se valida la FORMA (que el título venga, que la fecha sea
     *    una fecha). Las REGLAS del método A3 las valida el dominio y salen por el handler de
     *    ReglaA3Incumplida, más arriba.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail entradaInvalida(MethodArgumentNotValidException e) {
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        p.setType(URI.create(BASE_TIPOS + "entrada-invalida"));
        p.setTitle("Hay datos mal formados");
        p.setDetail("Revisá los campos marcados.");

        List<String> errores = new ArrayList<>();
        for (FieldError fe : e.getBindingResult().getFieldErrors()) {
            errores.add(fe.getField() + ": " + fe.getDefaultMessage());
        }
        p.setProperty("campos", errores);
        return p;
    }

    /**
     * Cualquier otra cosa → 500 genérico.
     *
     * 🔒 El mensaje real NO viaja al cliente (podría filtrar detalles internos): queda en el
     *    log del servidor. Afuera va un texto neutro.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail errorInesperado(Exception e) {
        // TODO entrega 2: loggear con un id de correlación y devolverlo en la respuesta,
        //      así la persona puede reportarlo y se encuentra la traza en el log.
        ProblemDetail p = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        p.setType(URI.create(BASE_TIPOS + "error-inesperado"));
        p.setTitle("Algo falló de nuestro lado");
        p.setDetail("Volvé a intentar en un momento. Si sigue pasando, avisanos.");
        return p;
    }
}
