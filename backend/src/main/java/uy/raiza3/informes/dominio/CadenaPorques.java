package uy.raiza3.informes.dominio;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una cadena de porqués: se parte de un problema y se pregunta "¿por qué?" hacia abajo.
 *
 * 📘 ¿Por qué puede haber varias cadenas (orden 1 a 3) y no una sola? Porque un problema real
 *    casi nunca tiene una única línea causal. Permitir hasta tres cadenas evita la trampa de
 *    elegir la primera explicación que suena bien.
 *
 * 💡 Los porqués se guardan ORDENADOS por nivel: la cadena se lee de arriba hacia abajo y
 *    cada eslabón tiene que responder al anterior.
 */
public class CadenaPorques extends Entidad {

    public static final int ORDEN_MINIMO = 1;
    public static final int ORDEN_MAXIMO = 3;
    /** Mínimo de porqués para que la cadena sea un análisis y no un síntoma repetido. */
    public static final int PORQUES_MINIMOS = 3;

    private final int orden;
    private final String problemaInicial;
    private final List<Porque> porques;

    public CadenaPorques(int orden, String problemaInicial, List<Porque> porques) {
        if (orden < ORDEN_MINIMO || orden > ORDEN_MAXIMO) {
            throw new ReglaA3Incumplida("El orden de una cadena va de " + ORDEN_MINIMO
                    + " a " + ORDEN_MAXIMO + " (llegó " + orden + ").");
        }
        this.orden = orden;
        this.problemaInicial = Limites.obligatorio(problemaInicial, Limites.LARGO, "Problema inicial de la cadena " + orden);
        if (porques == null || porques.isEmpty()) {
            throw new ReglaA3Incumplida("La cadena " + orden + " no tiene ningún porqué.");
        }
        // Niveles repetidos querrían decir dos respuestas al mismo porqué: la cadena dejaría de ser una cadena.
        long nivelesDistintos = porques.stream().map(Porque::nivel).distinct().count();
        if (nivelesDistintos != porques.size()) {
            throw new ReglaA3Incumplida("La cadena " + orden + " tiene dos porqués en el mismo nivel.");
        }
        this.porques = porques.stream().sorted(Comparator.comparingInt(Porque::nivel)).toList();
    }

    public CadenaPorques(UUID id, int orden, String problemaInicial, List<Porque> porques) {
        super(id);
        this.orden = orden;
        this.problemaInicial = problemaInicial;
        this.porques = List.copyOf(porques);
    }

    /** ¿Bajó lo suficiente como para ser un análisis? (ver PORQUES_MINIMOS) */
    public boolean esProfunda() {
        return porques.size() >= PORQUES_MINIMOS;
    }

    public int orden() {
        return orden;
    }

    public String problemaInicial() {
        return problemaInicial;
    }

    public List<Porque> porques() {
        return porques;
    }
}
