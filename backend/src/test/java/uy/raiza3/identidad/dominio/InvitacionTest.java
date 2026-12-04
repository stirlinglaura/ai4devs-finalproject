package uy.raiza3.identidad.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/** Tests del dominio de identidad. Java puro: sin Spring, sin base de datos. */
class InvitacionTest {

    private static final UUID EQUIPO = UUID.randomUUID();
    private static final UUID ADMIN = UUID.randomUUID();

    @Test
    void el_codigo_es_legible_y_se_puede_dictar_en_voz_alta() {
        String codigo = Invitacion.generar(EQUIPO, ADMIN, 5).codigo();

        assertThat(codigo).startsWith("RA3-");
        // Sin vocales ni caracteres que se confundan al dictarlo (0/O, 1/I/L).
        assertThat(codigo).doesNotContainAnyWhitespaces();
        assertThat(codigo.replace("-", "")).doesNotContainPattern("[OIL01BSU]");
    }

    @Test
    void dos_invitaciones_no_comparten_codigo() {
        // Con SecureRandom y 27^6 combinaciones, repetirse es prácticamente imposible;
        // el test cuida que nadie lo cambie por un contador o por Random con semilla fija.
        assertThat(Invitacion.generar(EQUIPO, ADMIN, 1).codigo())
                .isNotEqualTo(Invitacion.generar(EQUIPO, ADMIN, 1).codigo());
    }

    @Test
    void se_agota_al_llegar_al_tope_de_usos() {
        Invitacion invitacion = Invitacion.generar(EQUIPO, ADMIN, 2);

        invitacion.usar();
        invitacion.usar();

        assertThat(invitacion.estaVigente()).isFalse();
        assertThatThrownBy(invitacion::usar)
                .isInstanceOf(ReglaA3Incumplida.class)
                .hasMessageContaining("ya se usó todas las veces permitidas");
    }

    @Test
    void una_invitacion_vencida_no_se_puede_usar() {
        // Se reconstruye como vendría de la base, con fecha de ayer.
        Invitacion vencida = new Invitacion(UUID.randomUUID(), EQUIPO, "RA3-ABC-DEF", ADMIN,
                Instant.now().minusSeconds(60), 10, 0);

        assertThat(vencida.estaVigente()).isFalse();
        assertThatThrownBy(vencida::usar)
                .isInstanceOf(ReglaA3Incumplida.class)
                .hasMessageContaining("venció");
    }

    @Test
    void no_tiene_sentido_una_invitacion_de_cero_usos() {
        assertThatThrownBy(() -> Invitacion.generar(EQUIPO, ADMIN, 0))
                .isInstanceOf(ReglaA3Incumplida.class);
    }
}
