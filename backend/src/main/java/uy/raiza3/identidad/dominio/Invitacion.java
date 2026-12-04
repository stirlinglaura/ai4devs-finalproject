package uy.raiza3.identidad.dominio;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Un código para sumarse a un equipo, sin envío de emails.
 *
 * 📘 ¿Por qué códigos y no invitaciones por email? Porque mandar emails confiables es un
 *    problema entero (servidor, reputación, spam) que no aporta nada al método A3. Un código
 *    que se pasa por el chat del equipo resuelve lo mismo en el MVP.
 *
 * 🔒 Tres defensas, porque un código que circula por un chat es un código que se filtra:
 *      • vence (7 días por defecto);
 *      • tiene un tope de usos;
 *      • se genera con SecureRandom, no con Random (Random es predecible: con unos pocos
 *        valores observados se puede calcular el siguiente).
 */
public class Invitacion extends Entidad {

    private static final SecureRandom AZAR = new SecureRandom();
    /** Sin vocales ni caracteres que se confundan (0/O, 1/I/L): el código se dicta en voz alta. */
    private static final String ALFABETO = "ACDEFGHJKMNPQRTVWXYZ2346789";
    private static final Duration VIGENCIA_POR_DEFECTO = Duration.ofDays(7);

    private final UUID equipoId;
    private final String codigo;
    private final UUID creadaPorId;
    private final Instant expiraEn;
    private final int usosMaximos;
    private int usos;

    private Invitacion(UUID equipoId, UUID creadaPorId, int usosMaximos, Duration vigencia) {
        if (usosMaximos <= 0) {
            throw new ReglaA3Incumplida("Una invitación tiene que admitir al menos un uso.");
        }
        this.equipoId = java.util.Objects.requireNonNull(equipoId, "equipoId");
        this.creadaPorId = java.util.Objects.requireNonNull(creadaPorId, "creadaPorId");
        this.codigo = generarCodigo();
        this.usosMaximos = usosMaximos;
        this.usos = 0;
        this.expiraEn = Instant.now().plus(vigencia);
    }

    public Invitacion(UUID id, UUID equipoId, String codigo, UUID creadaPorId,
                      Instant expiraEn, int usosMaximos, int usos) {
        super(id);
        this.equipoId = equipoId;
        this.codigo = codigo;
        this.creadaPorId = creadaPorId;
        this.expiraEn = expiraEn;
        this.usosMaximos = usosMaximos;
        this.usos = usos;
    }

    public static Invitacion generar(UUID equipoId, UUID creadaPorId, int usosMaximos) {
        return new Invitacion(equipoId, creadaPorId, usosMaximos, VIGENCIA_POR_DEFECTO);
    }

    /** Formato legible tipo RA3-7KQ-M2X: se puede dictar por teléfono sin errores. */
    private static String generarCodigo() {
        StringBuilder sb = new StringBuilder("RA3-");
        for (int i = 0; i < 6; i++) {
            if (i == 3) {
                sb.append('-');
            }
            sb.append(ALFABETO.charAt(AZAR.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    /**
     * Consume un uso de la invitación.
     *
     * @throws ReglaA3Incumplida si venció o si ya se agotaron los usos
     */
    public void usar() {
        if (Instant.now().isAfter(expiraEn)) {
            throw new ReglaA3Incumplida("Esta invitación venció. Pedile al equipo un código nuevo.");
        }
        if (usos >= usosMaximos) {
            throw new ReglaA3Incumplida("Esta invitación ya se usó todas las veces permitidas.");
        }
        usos++;
    }

    public boolean estaVigente() {
        return usos < usosMaximos && Instant.now().isBefore(expiraEn);
    }

    public UUID equipoId() {
        return equipoId;
    }

    public String codigo() {
        return codigo;
    }

    public UUID creadaPorId() {
        return creadaPorId;
    }

    public Instant expiraEn() {
        return expiraEn;
    }

    public int usosMaximos() {
        return usosMaximos;
    }

    public int usos() {
        return usos;
    }
}
