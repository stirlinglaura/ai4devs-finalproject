package uy.raiza3.compartido.dominio;

import java.util.List;

/**
 * Error de regla del método A3.
 *
 * 📘 LO IMPORTANTE DE ESTA CLASE: lleva una LISTA de faltantes, no un solo mensaje.
 *    Si alguien quiere pasar de ANALISIS a IMPLEMENTACION y le faltan tres cosas, tiene que
 *    enterarse de las tres de una vez. Mostrar un error por vez obliga a reintentar a ciegas
 *    y vuelve el método A3 una pelea contra el formulario.
 *
 * La capa web la traduce a 422 Unprocessable Entity con un problem+json que lleva el arreglo
 * completo en el campo {@code faltantes} (ver ManejadorErroresGlobal).
 */
public class ReglaA3Incumplida extends RuntimeException {

    private final List<String> faltantes;

    public ReglaA3Incumplida(List<String> faltantes) {
        super(String.join(" ", faltantes));
        this.faltantes = List.copyOf(faltantes);
    }

    public ReglaA3Incumplida(String faltante) {
        this(List.of(faltante));
    }

    public List<String> faltantes() {
        return faltantes;
    }
}
