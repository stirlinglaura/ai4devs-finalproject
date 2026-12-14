package uy.raiza3.coach.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uy.raiza3.coach.aplicacion.casosdeuso.RevisarSeccion;
import uy.raiza3.coach.aplicacion.puertos.EnmascaradorDatos;
import uy.raiza3.coach.aplicacion.puertos.LimitadorUso;
import uy.raiza3.coach.aplicacion.puertos.PlantillasPrompt;
import uy.raiza3.coach.aplicacion.puertos.ProveedorLlm;
import uy.raiza3.coach.aplicacion.puertos.RepositorioRevisiones;
import uy.raiza3.coach.dominio.PromptCoach;
import uy.raiza3.coach.infraestructura.ValidadorObservacionesJson;
import uy.raiza3.coach.infraestructura.persistencia.RepositorioRevisionesEnMemoria;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.compartido.dominio.excepciones.LimiteDeUsoExcedido;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.ApiInformes;
import uy.raiza3.informes.ContenidoSeccion;
import uy.raiza3.informes.Seccion;

/**
 * Tests del caso de uso RevisarSeccion.
 *
 * 📘 ESTE TEST ES LA DEMOSTRACIÓN DE PARA QUÉ SIRVEN LOS PUERTOS.
 *    Se prueba el caso de uso más complejo del sistema —el que habla con un modelo de lenguaje—
 *    sin red, sin API key, sin base de datos, sin Spring y en milisegundos. Lo único que hay que
 *    hacer es escribir dobles de prueba de los puertos, que son clases de cinco líneas (abajo).
 *
 *    Si el caso de uso llamara a Spring AI directo, este test necesitaría red, una clave, plata,
 *    y aun así sería inestable: un modelo real contesta distinto cada vez.
 *
 * 💡 Los dobles se escriben a mano en lugar de usar Mockito a propósito: se ve exactamente qué
 *    hace cada uno, y sirven como documentación de lo que el caso de uso espera de cada puerto.
 */
class RevisarSeccionTest {

    private static final UUID INFORME = UUID.randomUUID();
    private static final UUID EQUIPO = UUID.randomUUID();
    private static final UUID USUARIO = UUID.randomUUID();

    private static final String JSON_VALIDO = """
            {"observaciones":[{"tipo":"FALTA_DATO","severidad":"ALTA",
            "mensaje":"No hay ningun numero en la seccion.",
            "pregunta":"Cuanto es el problema hoy, en numeros?"}]}""";

    private LlmFalso llm;
    private ContadorDeUsos limitador;
    private RepositorioRevisiones revisiones;
    private RevisarSeccion revisarSeccion;

    @BeforeEach
    void prepararElCasoDeUso() {
        llm = new LlmFalso(JSON_VALIDO);
        limitador = new ContadorDeUsos(2);
        revisiones = new RepositorioRevisionesEnMemoria();

        revisarSeccion = new RevisarSeccion(
                new InformesFalso("El sellado no cierra bien y el scrap crecio mucho."),
                revisiones,
                llm,
                new PlantillasFalsas(),
                texto -> texto,                          // enmascarador que no toca nada
                new ValidadorObservacionesJson(),        // el validador real: se quiere probar
                limitador,
                () -> USUARIO);
    }

    @Test
    void revisa_una_seccion_y_guarda_la_revision_con_sus_metadatos() {
        var respuesta = revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL);

        assertThat(respuesta.observaciones()).hasSize(1);
        assertThat(respuesta.desdeCache()).isFalse();
        assertThat(respuesta.versionPrompt()).isEqualTo("v1");
        assertThat(revisiones.listarDeInforme(INFORME)).hasSize(1);
        assertThat(llm.llamadas).isEqualTo(1);
    }

    @Test
    void si_la_seccion_no_cambio_NO_vuelve_a_llamar_al_modelo() {
        revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL);
        var segunda = revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL);

        // 💡 El caché es por HASH DEL CONTENIDO, no por tiempo: nunca devuelve algo desactualizado.
        assertThat(segunda.desdeCache()).isTrue();
        assertThat(llm.llamadas).isEqualTo(1);
    }

    @Test
    void el_caché_no_consume_cupo() {
        revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL);   // consume 1 de 2
        revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL);   // desde caché

        // Devolver algo ya calculado no cuesta nada, así que no tiene sentido cobrarlo.
        assertThat(limitador.usos).isEqualTo(1);
    }

    @Test
    void el_coach_solo_revisa_las_tres_secciones_donde_el_metodo_se_juega() {
        assertThatThrownBy(() -> revisarSeccion.ejecutar(INFORME, Seccion.CONTRAMEDIDAS))
                .isInstanceOf(ReglaA3Incumplida.class)
                .hasMessageContaining("Situación actual, Objetivo y Causa raíz");
    }

    @Test
    void si_el_modelo_devuelve_basura_reintenta_una_vez_y_despues_desiste() {
        llm = new LlmFalso("esto no es JSON");
        revisarSeccion = new RevisarSeccion(
                new InformesFalso("Un texto cualquiera para revisar, con suficiente largo."),
                new RepositorioRevisionesEnMemoria(), llm, new PlantillasFalsas(),
                texto -> texto, new ValidadorObservacionesJson(), limitador, () -> USUARIO);

        assertThatThrownBy(() -> revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL))
                .isInstanceOf(ReglaA3Incumplida.class)
                .hasMessageContaining("no pudo generar una revisión válida");

        // ADR-005: UN reintento, no tres. Dos respuestas malas no son mala suerte.
        assertThat(llm.llamadas).isEqualTo(2);
    }

    @Test
    void cuando_se_agota_el_cupo_responde_429() {
        limitador = new ContadorDeUsos(0);
        revisarSeccion = new RevisarSeccion(
                new InformesFalso("Un texto cualquiera para revisar, con suficiente largo."),
                new RepositorioRevisionesEnMemoria(), llm, new PlantillasFalsas(),
                texto -> texto, new ValidadorObservacionesJson(), limitador, () -> USUARIO);

        assertThatThrownBy(() -> revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL))
                .isInstanceOf(LimiteDeUsoExcedido.class);
    }

    @Test
    void no_revisa_una_seccion_vacia() {
        revisarSeccion = new RevisarSeccion(new InformesFalso("   "),
                new RepositorioRevisionesEnMemoria(), llm, new PlantillasFalsas(),
                texto -> texto, new ValidadorObservacionesJson(), limitador, () -> USUARIO);

        assertThatThrownBy(() -> revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL))
                .isInstanceOf(ReglaA3Incumplida.class)
                .hasMessageContaining("Escribí algo en la sección");
    }

    @Test
    void el_contenido_del_a3_va_delimitado_como_datos_en_el_prompt() {
        revisarSeccion.ejecutar(INFORME, Seccion.SITUACION_ACTUAL);

        // 🔒 Defensa contra inyección de prompt: el contenido que escribió una persona va
        //    encerrado y presentado como datos, y las instrucciones van ANTES.
        String texto = llm.ultimoPrompt.texto();
        assertThat(texto).contains("INICIO DEL CONTENIDO").contains("FIN DEL CONTENIDO");
        assertThat(texto.indexOf("instrucciones del método"))
                .isLessThan(texto.indexOf("INICIO DEL CONTENIDO"));
    }

    // ── Dobles de prueba de los puertos ─────────────────────────────────────────────────────

    /** Doble de {@link ApiInformes}: devuelve siempre el mismo contenido. */
    private record InformesFalso(String contenido) implements ApiInformes {

        @Override
        public ContenidoSeccion leerSeccion(UUID informeId, Seccion seccion, UUID usuarioId) {
            return new ContenidoSeccion(informeId, EQUIPO, Rubro.INDUSTRIA_AGRO, seccion, contenido);
        }

        @Override
        public String contextoCoachDelRubro(Rubro rubro) {
            return "Contexto de prueba.";
        }

        @Override
        public boolean puedeVerlo(UUID informeId, UUID usuarioId) {
            return true;
        }
    }

    /** Doble de {@link ProveedorLlm}: devuelve un JSON fijo y cuenta cuántas veces lo llamaron. */
    private static final class LlmFalso implements ProveedorLlm {
        private final String json;
        private int llamadas;
        private PromptCoach ultimoPrompt;

        private LlmFalso(String json) {
            this.json = json;
        }

        @Override
        public RespuestaLlm completar(PromptCoach prompt) {
            llamadas++;
            ultimoPrompt = prompt;
            return new RespuestaLlm(json, "falso-v1", 100, 50, 5);
        }
    }

    private static final class PlantillasFalsas implements PlantillasPrompt {
        @Override
        public Plantilla vigentePara(Seccion seccion) {
            return new Plantilla("v1", "Estas son las instrucciones del método. Devolvé observaciones.");
        }
    }

    /** Doble de {@link LimitadorUso} con un cupo fijo, para probar el 429. */
    private static final class ContadorDeUsos implements LimitadorUso {
        private final int cupo;
        private int usos;

        private ContadorDeUsos(int cupo) {
            this.cupo = cupo;
        }

        @Override
        public boolean puedeRevisar(UUID equipoId) {
            return usos < cupo;
        }

        @Override
        public void registrarUso(UUID equipoId) {
            usos++;
        }

        @Override
        public int revisionesRestantes(UUID equipoId) {
            return Math.max(0, cupo - usos);
        }
    }

    /*
     * Los dos puertos que faltan son de un metodo solo, asi que se pasan como lambdas en
     * prepararElCasoDeUso():
     *   EnmascaradorDatos -> texto -> texto   (no toca nada: enmascarar se prueba aparte)
     *   UsuarioActual     -> () -> USUARIO    (siempre el mismo usuario autenticado)
     */
}
