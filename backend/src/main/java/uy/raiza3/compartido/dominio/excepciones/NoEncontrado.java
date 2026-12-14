package uy.raiza3.compartido.dominio.excepciones;

import java.util.UUID;

/** No existe el objeto pedido. La web lo traduce a 404 Not Found. */
public class NoEncontrado extends RuntimeException {

    public NoEncontrado(String que, UUID id) {
        super("No se encontró " + que + " con id " + id + ".");
    }

    public NoEncontrado(String mensaje) {
        super(mensaje);
    }
}
