package uy.raiza3.informes.dominio;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 🛡️ MODO "SIN CULPABLES".
 *
 * El método A3 no busca culpables, busca mejorar el sistema que permitió que el problema
 * apareciera. Esta clase detecta lenguaje que apunta a personas en vez de a procesos, para
 * que la interfaz sugiera reformular (no bloquea: sugiere).
 *
 * 📘 ¿Por qué es un "servicio de dominio" y no un método del informe? Porque es una regla
 *    pura, sin estado, que no pertenece a ninguna entidad concreta y se usa desde varios
 *    lugares (los porqués, las causas de Ishikawa y la causa raíz).
 *
 * 💡 El patrón exige que la palabra EMPIECE donde empieza la coincidencia: así "culpa" detecta
 *    "la culpa es de Juan" pero no "disculpa". Las raíces ("negligen", "incompeten") siguen
 *    cubriendo sus derivados.
 *
 * ⚠️ Es una heurística de lista de palabras, portada del prototipo A3 Root Cause Agent.
 *    Está aislada acá a propósito: cambiarla por algo mejor (un LLM que entienda el contexto)
 *    no toca nada más del sistema.
 */
public final class LenguajeSinCulpables {

    private static final List<String> SENALES_DE_CULPA = List.of(
            "culpa", "se olvidó", "se olvido", "se olvidaron", "no se fijó", "no se fijo",
            "descuido", "negligen", "incompeten", "irresponsab", "por flojera");

    private static final List<Pattern> PATRONES = SENALES_DE_CULPA.stream()
            .map(s -> Pattern.compile("(?<!\\p{L})" + Pattern.quote(s)))
            .toList();

    private LenguajeSinCulpables() {
    }

    /** @return true si el texto parece culpar a una persona en lugar de describir un proceso. */
    public static boolean pareceCulpar(String texto) {
        if (texto == null || texto.isBlank()) {
            return false;
        }
        String enMinusculas = texto.toLowerCase();
        return PATRONES.stream().anyMatch(p -> p.matcher(enMinusculas).find());
    }

    /** Mensaje de sugerencia (no es un error: el A3 se guarda igual). */
    public static String sugerencia(String donde) {
        return "En «" + donde + "» hay lenguaje que apunta a personas. Probá reformularlo en "
                + "términos del proceso: ¿qué parte del sistema permitió que esto pasara?";
    }
}
