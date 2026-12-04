package uy.raiza3.conocimiento.dominio;

import java.time.Instant;
import java.util.UUID;

/**
 * La representación vectorial de un A3, para poder buscar los parecidos.
 *
 * 📘 ¿QUÉ ES UN EMBEDDING? Un texto convertido en una lista de números (un vector) de forma que
 *    textos que significan cosas parecidas quedan cerca en ese espacio. Así se puede preguntar
 *    "¿qué A3 se parece a este?" aunque no compartan ni una palabra: "scrap en envasado" y
 *    "desperdicio en la línea de llenado" caen cerca.
 *
 * 🔒 Guarda el {@code equipoId} DUPLICADO (ya está en el informe) a propósito: así la consulta
 *    de similares puede filtrar por equipo sin hacer un JOIN. Un filtro que necesita un JOIN es
 *    un filtro que alguien va a olvidar.
 *
 * 💡 Guarda también el {@code modelo}: los vectores de modelos distintos no son comparables
 *    entre sí. Sin este dato, cambiar de modelo de embeddings produciría resultados
 *    silenciosamente absurdos.
 */
public record EmbeddingInforme(
        UUID informeId,
        UUID equipoId,
        float[] vector,
        String modelo,
        Instant generadoEn) {
}
