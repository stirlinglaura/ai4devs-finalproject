package uy.raiza3.conocimiento.aplicacion.puertos;

import java.util.List;
import java.util.UUID;
import uy.raiza3.conocimiento.dominio.EmbeddingInforme;

/**
 * Puerto de salida: guardar embeddings y buscar los A3 más parecidos.
 *
 * 🔒 Fijate que {@code equipoId} es un parámetro OBLIGATORIO de la búsqueda, no un filtro
 *    opcional. Está así para que sea imposible escribir por accidente una búsqueda que cruce
 *    equipos. El adaptador lo pone en el WHERE de la consulta con pgvector, no después.
 */
public interface RepositorioEmbeddings {

    void guardar(EmbeddingInforme embedding);

    /**
     * Los A3 del MISMO equipo más parecidos al dado.
     *
     * @param excluirInformeId el propio A3, que siempre es el más parecido a sí mismo
     * @param cuantos          tope de resultados
     */
    List<UUID> buscarSimilares(UUID equipoId, UUID excluirInformeId, float[] vector, int cuantos);
}
