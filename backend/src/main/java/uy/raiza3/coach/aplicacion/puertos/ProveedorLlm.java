package uy.raiza3.coach.aplicacion.puertos;

import uy.raiza3.coach.dominio.PromptCoach;

/**
 * Puerto de salida hacia cualquier modelo de lenguaje (ADR-003).
 *
 * 📘 El caso de uso RevisarSeccion no sabe si del otro lado hay un modelo real o el simulador.
 *    Por eso se puede testear sin red y sin costo, y por eso cambiar de proveedor no toca el
 *    dominio ni los casos de uso.
 *
 * 💡 Devuelve el JSON CRUDO, sin interpretar. Quien llama lo valida contra
 *    resources/schemas/observaciones.schema.json. ¿Por qué no devolver ya las observaciones?
 *    Porque entonces el adaptador tendría que validar, y cada adaptador nuevo repetiría esa
 *    validación (y alguno la haría distinto). Validar una vez, en el caso de uso, es lo que
 *    garantiza que lo que entra al sistema tenga la forma esperada venga del modelo que venga.
 */
public interface ProveedorLlm {

    /**
     * Manda un prompt ya armado (con los datos personales enmascarados).
     *
     * @return el JSON crudo que devolvió el modelo, más los metadatos de la llamada
     */
    RespuestaLlm completar(PromptCoach prompt);

    /**
     * @param json          lo que devolvió el modelo, sin tocar
     * @param modelo        qué modelo respondió (queda guardado en la revisión)
     * @param tokensEntrada cuántos tokens costó el prompt
     * @param tokensSalida  cuántos tokens costó la respuesta
     * @param latenciaMs    cuánto tardó
     */
    record RespuestaLlm(String json, String modelo, int tokensEntrada, int tokensSalida, long latenciaMs) {
    }
}
