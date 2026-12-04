package uy.raiza3.informes.dominio;

import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una causa raíz: la causa que el equipo decidió atacar.
 *
 * 📘 Una causa raíz no se escribe de cero: NACE de un porqué o de una causa de Ishikawa ya
 *    anotada. Por eso tiene {@code porqueId} o {@code causaIshikawaId} (exactamente uno de
 *    los dos). Esa trazabilidad es lo que distingue una causa verificada de una hipótesis
 *    suelta, y es la invariante que hace que el A3 cuente una historia coherente.
 */
public class CausaRaiz extends Entidad {

    private final UUID porqueId;
    private final UUID causaIshikawaId;
    private final String descripcion;

    public CausaRaiz(UUID porqueId, UUID causaIshikawaId, String descripcion) {
        boolean vieneDeUnPorque = porqueId != null;
        boolean vieneDeIshikawa = causaIshikawaId != null;
        if (vieneDeUnPorque == vieneDeIshikawa) {
            throw new ReglaA3Incumplida("Cada causa raíz tiene que venir de un porqué O de una "
                    + "causa de Ishikawa (no de las dos, ni de ninguna): así se puede rastrear de dónde salió.");
        }
        this.porqueId = porqueId;
        this.causaIshikawaId = causaIshikawaId;
        this.descripcion = Limites.obligatorio(descripcion, Limites.LARGO, "Descripción de la causa raíz");
    }

    public CausaRaiz(UUID id, UUID porqueId, UUID causaIshikawaId, String descripcion) {
        super(id);
        this.porqueId = porqueId;
        this.causaIshikawaId = causaIshikawaId;
        this.descripcion = descripcion;
    }

    public UUID porqueId() {
        return porqueId;
    }

    public UUID causaIshikawaId() {
        return causaIshikawaId;
    }

    public String descripcion() {
        return descripcion;
    }
}
