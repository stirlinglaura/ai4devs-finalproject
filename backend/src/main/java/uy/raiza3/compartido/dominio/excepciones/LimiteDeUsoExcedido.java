package uy.raiza3.compartido.dominio.excepciones;

/**
 * El equipo agotó su cupo de revisiones del coach. La web lo traduce a 429 Too Many Requests.
 *
 * 💡 Lleva {@code reintentarEn} para que la respuesta pueda incluir el encabezado
 *    {@code Retry-After}: así el frontend sabe cuándo volver a habilitar el botón, en vez de
 *    dejar a la persona probando.
 */
public class LimiteDeUsoExcedido extends RuntimeException {

    private final long reintentarEnSegundos;

    public LimiteDeUsoExcedido(String mensaje, long reintentarEnSegundos) {
        super(mensaje);
        this.reintentarEnSegundos = reintentarEnSegundos;
    }

    public long reintentarEnSegundos() {
        return reintentarEnSegundos;
    }
}
