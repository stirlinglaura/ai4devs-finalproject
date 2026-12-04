package uy.raiza3.conocimiento.aplicacion.puertos;

/**
 * Puerto de salida: convierte un texto en un vector.
 *
 * ⏳ ENTREGA 3 (P3): el adaptador real usa el modelo de embeddings a través de Spring AI, y el
 *    simulado (para demo y tests) puede devolver un vector derivado del hash del texto: no sirve
 *    para buscar de verdad, pero permite probar todo el camino sin red ni costo, igual que
 *    ProveedorLlmSimulado.
 */
public interface GeneradorEmbeddings {

    float[] generar(String texto);

    String modelo();
}
