package uy.raiza3.informes.dominio;

import java.math.BigDecimal;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una métrica del A3: cómo se mide el problema y cuánto se quiere mejorar.
 *
 * 📘 Es una entidad HIJA del agregado: existe solo dentro de un informe y se guarda y borra
 *    con él. No tiene repositorio propio; se llega a ella a través del informe.
 *
 * 💡 {@code resultado} queda en null hasta la etapa de SEGUIMIENTO: recién ahí se sabe
 *    qué pasó de verdad. Un A3 sin resultado medido no se puede cerrar.
 */
public class Metrica extends Entidad {

    private final String nombre;
    private final String unidad;
    private final SentidoMetrica sentido;
    private final BigDecimal lineaBase;
    private final BigDecimal valorObjetivo;
    private BigDecimal resultado;

    public Metrica(String nombre, String unidad, SentidoMetrica sentido,
                   BigDecimal lineaBase, BigDecimal valorObjetivo, BigDecimal resultado) {
        this.nombre = Limites.obligatorio(nombre, Limites.CORTO, "Nombre de la métrica");
        this.unidad = Limites.obligatorio(unidad, 20, "Unidad");
        if (sentido == null) {
            throw new ReglaA3Incumplida("La métrica «" + this.nombre + "» necesita un sentido "
                    + "(¿mejorar es que el número baje o que suba?).");
        }
        this.sentido = sentido;
        if (lineaBase == null || valorObjetivo == null) {
            throw new ReglaA3Incumplida("La métrica «" + this.nombre
                    + "» necesita línea base y valor objetivo: sin punto de partida no hay mejora que medir.");
        }
        this.lineaBase = lineaBase;
        this.valorObjetivo = valorObjetivo;
        this.resultado = resultado;
    }

    /** Reconstrucción desde la base de datos. */
    public Metrica(UUID id, String nombre, String unidad, SentidoMetrica sentido,
                   BigDecimal lineaBase, BigDecimal valorObjetivo, BigDecimal resultado) {
        super(id);
        this.nombre = nombre;
        this.unidad = unidad;
        this.sentido = sentido;
        this.lineaBase = lineaBase;
        this.valorObjetivo = valorObjetivo;
        this.resultado = resultado;
    }

    /** ¿Se midió el resultado? Es lo que habilita el cierre. */
    public boolean tieneResultado() {
        return resultado != null;
    }

    /**
     * ¿Se alcanzó el objetivo? Depende del sentido de la métrica.
     * @return vacío si todavía no se midió el resultado
     */
    public java.util.Optional<Boolean> seAlcanzoElObjetivo() {
        if (resultado == null) {
            return java.util.Optional.empty();
        }
        boolean alcanzado = sentido == SentidoMetrica.MENOR_ES_MEJOR
                ? resultado.compareTo(valorObjetivo) <= 0
                : resultado.compareTo(valorObjetivo) >= 0;
        return java.util.Optional.of(alcanzado);
    }

    public String nombre() {
        return nombre;
    }

    public String unidad() {
        return unidad;
    }

    public SentidoMetrica sentido() {
        return sentido;
    }

    public BigDecimal lineaBase() {
        return lineaBase;
    }

    public BigDecimal valorObjetivo() {
        return valorObjetivo;
    }

    public BigDecimal resultado() {
        return resultado;
    }
}
