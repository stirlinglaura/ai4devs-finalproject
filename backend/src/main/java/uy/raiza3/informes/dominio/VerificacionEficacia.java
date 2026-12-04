package uy.raiza3.informes.dominio;

import java.time.LocalDate;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * La verificación de eficacia de un A3 de No conformidad: alguien comprobó, con evidencia,
 * que lo que se hizo funcionó.
 *
 * 📘 Es un VALUE OBJECT inmutable (ver DatosNoConformidad para la explicación del concepto).
 *
 * 💡 Sin esto no se cierra una No conformidad, y es a propósito: cerrar sin verificar es
 *    exactamente lo que una auditoría va a encontrar. "Hicimos las acciones" no es lo mismo
 *    que "el problema no volvió".
 */
public record VerificacionEficacia(
        UUID verificadaPorId,
        LocalDate fecha,
        String evidencia) {

    public VerificacionEficacia {
        if (verificadaPorId == null) {
            throw new ReglaA3Incumplida("Falta quién verificó la eficacia.");
        }
        if (fecha == null) {
            throw new ReglaA3Incumplida("Falta la fecha de la verificación de eficacia.");
        }
        evidencia = Limites.obligatorio(evidencia, Limites.LARGO,
                "Evidencia de la verificación (¿qué se miró para saber que funcionó?)");
    }
}
