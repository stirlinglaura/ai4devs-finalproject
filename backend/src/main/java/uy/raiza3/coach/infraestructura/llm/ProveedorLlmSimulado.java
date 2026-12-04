package uy.raiza3.coach.infraestructura.llm;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;
import uy.raiza3.coach.aplicacion.puertos.ProveedorLlm;
import uy.raiza3.coach.dominio.PromptCoach;

/**
 * Adaptador del puerto {@link ProveedorLlm} que NO llama a ningún modelo: detecta señales con
 * reglas simples y devuelve el mismo JSON que devolvería un modelo real.
 *
 * 📘 ADR-003: el modo demo no se recorta, y no es un parche. Garantiza tres cosas:
 *      • la DEMO funciona sin API key, sin red y sin tarjeta;
 *      • los TESTS corren rápido, siempre igual, sin costo (un modelo real da respuestas
 *        distintas cada vez: no se puede escribir un test contra eso);
 *      • el CI no necesita secretos.
 *
 * 💡 Fijate que implementa el MISMO puerto que el proveedor real, así que el caso de uso no
 *    se entera de la diferencia. Es la demostración más clara de para qué sirve un puerto.
 *
 * ⚠️ Sus heurísticas son deliberadamente obvias (busca palabras). No pretende ser un coach: es
 *    un doble de prueba que produce observaciones plausibles y reproducibles.
 */
@Component
@ConditionalOnMissingBean(name = "proveedorLlmSpringAi")
public class ProveedorLlmSimulado implements ProveedorLlm {

    private static final String MODELO = "simulado-v1";

    @Override
    public RespuestaLlm completar(PromptCoach prompt) {
        long inicio = System.nanoTime();
        String contenido = prompt.contenidoDelA3().toLowerCase(Locale.ROOT);

        List<String> observaciones = new ArrayList<>();

        if (contenido.length() < 120) {
            observaciones.add(json("FALTA_DATO", "MEDIA",
                    "La sección es muy breve para analizarla.",
                    "¿Qué dato o evidencia concreta podrías agregar para que alguien de afuera entienda el problema?"));
        }
        if (!contenido.matches(".*\\d.*")) {
            observaciones.add(json("OBJETIVO_NO_MEDIBLE", "ALTA",
                    "No aparece ningún número en la sección.",
                    "¿Cuánto es el problema hoy, en números? ¿Y cuánto querés que sea?"));
        }
        if (contieneAlguna(contenido, "siempre", "nunca", "todos", "nadie")) {
            observaciones.add(json("HIPOTESIS_SIN_VERIFICAR", "MEDIA",
                    "Hay afirmaciones absolutas (siempre, nunca, todos).",
                    "¿Con qué medición sabés que pasa siempre y no, por ejemplo, en el 30% de los casos?"));
        }
        if (contieneAlguna(contenido, "culpa", "se olvidó", "se olvido", "descuido", "negligen")) {
            observaciones.add(json("ATRIBUYE_A_PERSONAS", "ALTA",
                    "El texto apunta a personas en vez de al proceso.",
                    "¿Qué parte del sistema permitió que esto pasara, incluso haciendo todos bien su trabajo?"));
        }
        if (contieneAlguna(contenido, "lento", "lenta", "malo", "mala", "poca calidad")) {
            observaciones.add(json("CONFUNDE_SINTOMA_CON_CAUSA", "ALTA",
                    "Hay una descripción que parece un síntoma presentado como causa.",
                    "Eso que describís, ¿es lo que se observa, o ya es una explicación de por qué pasa?"));
        }

        // Si no detectó nada, igual devuelve una observación: un coach que calla no enseña nada.
        if (observaciones.isEmpty()) {
            observaciones.add(json("HIPOTESIS_SIN_VERIFICAR", "BAJA",
                    "La sección está razonablemente planteada.",
                    "¿Qué dato te haría cambiar de opinión sobre lo que escribiste?"));
        }

        String salida = "{\"observaciones\":[" + String.join(",", observaciones) + "]}";
        long latenciaMs = (System.nanoTime() - inicio) / 1_000_000;

        // Tokens estimados a ojo (4 caracteres por token es la regla gruesa habitual):
        // los metadatos tienen que estar aunque sean aproximados, o el panel de costos miente.
        return new RespuestaLlm(salida, MODELO,
                prompt.texto().length() / 4, salida.length() / 4, latenciaMs);
    }

    private static boolean contieneAlguna(String texto, String... palabras) {
        for (String palabra : palabras) {
            if (texto.contains(palabra)) {
                return true;
            }
        }
        return false;
    }

    private static String json(String tipo, String severidad, String mensaje, String pregunta) {
        return "{\"tipo\":\"" + tipo + "\",\"severidad\":\"" + severidad
                + "\",\"mensaje\":\"" + escapar(mensaje) + "\",\"pregunta\":\"" + escapar(pregunta) + "\"}";
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
