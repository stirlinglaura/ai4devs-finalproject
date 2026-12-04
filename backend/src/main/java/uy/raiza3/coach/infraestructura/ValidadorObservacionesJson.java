package uy.raiza3.coach.infraestructura;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import uy.raiza3.coach.aplicacion.puertos.ValidadorObservaciones;
import uy.raiza3.coach.dominio.Observacion;
import uy.raiza3.coach.dominio.Severidad;
import uy.raiza3.coach.dominio.TipoObservacion;

/**
 * Adaptador del puerto {@link ValidadorObservaciones}: valida el JSON del modelo y lo convierte
 * en observaciones del dominio (ADR-005).
 *
 * 🔒 LA REGLA ES "DESCONFIAR POR DEFECTO": si algo no encaja —no es JSON, falta un campo, el
 *    tipo no es uno de los conocidos, el mensaje viene vacío— se devuelve vacío y el caso de
 *    uso reintenta una vez y después desiste. NUNCA se intenta reparar el JSON ni se completan
 *    campos faltantes con valores inventados: eso haría que una respuesta mala del modelo se
 *    convierta en una observación que parece legítima.
 *
 * 💡 Una observación mal formada se DESCARTA sola, sin tirar abajo las demás: si el modelo
 *    devolvió cuatro y una vino rota, se muestran las tres buenas.
 *
 * ⚠️ Esta clase valida el contrato de resources/schemas/observaciones.schema.json a mano, en
 *    código, para no agregar una dependencia en la entrega 1. El archivo del esquema es la
 *    fuente de verdad del contrato (y lo que se le muestra al modelo en el prompt).
 *    ⏳ ENTREGA 2: reemplazar por un validador de JSON Schema de verdad
 *    (networknt/json-schema-validator) y dejar que el esquema sea lo único que define las
 *    reglas. Al estar detrás del puerto, ese cambio no toca RevisarSeccion.
 */
@Component
public class ValidadorObservacionesJson implements ValidadorObservaciones {

    /** Tope de observaciones por revisión: un panel con 30 avisos no se lee, abruma. */
    private static final int MAXIMO_OBSERVACIONES = 8;

    private final ObjectMapper json = new ObjectMapper();

    @Override
    public Optional<List<Observacion>> validarYConvertir(String textoJson) {
        try {
            JsonNode raiz = json.readTree(textoJson);
            JsonNode arreglo = raiz.get("observaciones");
            if (arreglo == null || !arreglo.isArray() || arreglo.isEmpty()) {
                return Optional.empty();
            }

            List<Observacion> observaciones = new ArrayList<>();
            for (JsonNode nodo : arreglo) {
                convertir(nodo).ifPresent(observaciones::add);
                if (observaciones.size() == MAXIMO_OBSERVACIONES) {
                    break;
                }
            }

            // Si ninguna sobrevivió a la validación, es como si el modelo no hubiera respondido.
            return observaciones.isEmpty() ? Optional.empty() : Optional.of(observaciones);
        } catch (Exception e) {
            // No era JSON, o la estructura era otra cosa: se descarta sin ruido.
            return Optional.empty();
        }
    }

    private Optional<Observacion> convertir(JsonNode nodo) {
        try {
            String tipo = texto(nodo, "tipo");
            String severidad = texto(nodo, "severidad");
            String mensaje = texto(nodo, "mensaje");
            String pregunta = texto(nodo, "pregunta");

            if (tipo == null || severidad == null || mensaje == null || pregunta == null) {
                return Optional.empty();
            }

            // valueOf tira si el modelo inventó un tipo: se descarta la observación, no se
            // mapea "a lo más parecido" (eso sería ponerle palabras en la boca al modelo).
            return Optional.of(new Observacion(
                    TipoObservacion.valueOf(tipo),
                    Severidad.valueOf(severidad),
                    mensaje,
                    pregunta));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private String texto(JsonNode nodo, String campo) {
        JsonNode valor = nodo.get(campo);
        if (valor == null || !valor.isTextual() || valor.asText().isBlank()) {
            return null;
        }
        return valor.asText().trim();
    }
}
