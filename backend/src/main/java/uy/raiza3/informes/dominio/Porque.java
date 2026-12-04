package uy.raiza3.informes.dominio;

import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Un eslabón de una cadena de porqués.
 *
 * 💡 {@code nivel} va de 1 a 5. El tope es 5 porque es la convención del método ("5 porqués"),
 *    pero NO se obliga a llegar a cinco: si la causa raíz aparece en el tercero, forzar dos
 *    más produce relleno, no análisis.
 */
public class Porque extends Entidad {

    public static final int NIVEL_MINIMO = 1;
    public static final int NIVEL_MAXIMO = 5;

    private final int nivel;
    private final String texto;

    public Porque(int nivel, String texto) {
        if (nivel < NIVEL_MINIMO || nivel > NIVEL_MAXIMO) {
            throw new ReglaA3Incumplida(
                    "El nivel de un porqué va de " + NIVEL_MINIMO + " a " + NIVEL_MAXIMO + " (llegó " + nivel + ").");
        }
        this.nivel = nivel;
        this.texto = Limites.obligatorio(texto, Limites.LARGO, "Texto del porqué " + nivel);
    }

    public Porque(UUID id, int nivel, String texto) {
        super(id);
        this.nivel = nivel;
        this.texto = texto;
    }

    public int nivel() {
        return nivel;
    }

    public String texto() {
        return texto;
    }
}
