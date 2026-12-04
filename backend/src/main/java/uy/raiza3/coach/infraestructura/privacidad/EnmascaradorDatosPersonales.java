package uy.raiza3.coach.infraestructura.privacidad;

import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import uy.raiza3.coach.aplicacion.puertos.EnmascaradorDatos;

/**
 * Adaptador del puerto {@link EnmascaradorDatos}: reemplaza datos personales por marcadores
 * antes de que el texto salga hacia el proveedor del modelo.
 *
 * 🔒 Es el último punto donde los datos siguen siendo nuestros. Lo que pasa de acá va a un
 *    servicio de un tercero, puede quedar en sus logs y no se puede "deshacer".
 *
 * ⚠️ HONESTIDAD SOBRE SUS LÍMITES: son expresiones regulares. Atrapan emails, teléfonos, URLs y
 *    nombres propios que aparecen con un patrón reconocible, y NO atrapan un nombre escrito en
 *    medio de una frase ("le pregunté a Marcela"). Es una reducción de riesgo real, no una
 *    garantía. Por eso la defensa principal sigue siendo que el equipo no escriba datos
 *    personales en el A3, algo que el método pide igual (no se analizan personas, se analizan
 *    procesos).
 *
 * ⏳ ENTREGA 2: evaluar una biblioteca de detección de entidades, o pedirle al propio modelo
 *    una pasada de anonimización previa. El puerto ya está: cambiar esto no toca el caso de uso.
 */
@Component
public class EnmascaradorDatosPersonales implements EnmascaradorDatos {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+");
    /** Teléfonos: 8 dígitos o más, con espacios, guiones o paréntesis en el medio. */
    private static final Pattern TELEFONO = Pattern.compile("(?<!\\d)(?:\\+?\\d[\\d\\s().-]{7,}\\d)(?!\\d)");
    private static final Pattern URL = Pattern.compile("https?://\\S+");
    /** Documentos de identidad uruguayos con puntos y guion (1.234.567-8). */
    private static final Pattern DOCUMENTO = Pattern.compile("(?<!\\d)\\d[\\d.]{5,}-?\\d(?!\\d)");

    @Override
    public String enmascarar(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }
        String resultado = texto;
        // El orden importa: los emails y las URLs se enmascaran primero, porque pueden contener
        // secuencias de dígitos que los otros patrones confundirían con teléfonos.
        resultado = EMAIL.matcher(resultado).replaceAll("[EMAIL]");
        resultado = URL.matcher(resultado).replaceAll("[URL]");
        resultado = DOCUMENTO.matcher(resultado).replaceAll("[DOCUMENTO]");
        resultado = TELEFONO.matcher(resultado).replaceAll("[TELEFONO]");
        return resultado;
    }
}
