package uy.raiza3.informes.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;

/**
 * Tests del agregado InformeA3: las reglas del método A3.
 *
 * 📘 Fijate que NO hay @SpringBootTest, ni base de datos, ni mocks. Se construye un objeto y se
 *    le piden cosas. Eso es posible porque el dominio es Java puro (sin Spring ni JPA), y es la
 *    razón principal por la que vale la pena mantenerlo así: estos tests corren en milisegundos
 *    y se pueden escribir de a montones.
 *
 * 💡 Los nombres de los tests describen la REGLA, no el método que se llama. Cuando uno falla,
 *    el nombre ya dice qué regla del método A3 se rompió.
 */
class InformeA3Test {

    private static final UUID EQUIPO = UUID.randomUUID();
    private static final UUID AUTOR = UUID.randomUUID();
    private static final UUID FACILITADOR = UUID.randomUUID();
    private static final List<String> CATEGORIAS = List.of("METODO", "MAQUINA", "MATERIAL");

    private InformeA3 informeDeMejora() {
        return InformeA3.crear(EQUIPO, AUTOR, "Scrap en la línea de envasado",
                TipoA3.MEJORA, Rubro.INDUSTRIA_AGRO, null);
    }

    private InformeA3 informeDeNoConformidad() {
        return InformeA3.crear(EQUIPO, AUTOR, "Desvío en control de peso",
                TipoA3.NO_CONFORMIDAD, Rubro.INDUSTRIA_AGRO, null);
    }

    /** Completa lo mínimo para que el A3 pueda pasar de BORRADOR a ANALISIS. */
    private void completarPlanificacion(InformeA3 informe) {
        informe.actualizarSecciones(
                "El scrap viene creciendo desde marzo y ya afecta la entrega.",
                "En marzo el scrap fue del 8% de las unidades envasadas, medido en la línea 2.",
                "Bajar el scrap de la línea 2 al 3%.",
                LocalDate.of(2027, 6, 30));
        informe.reemplazarMetricas(List.of(new Metrica("Scrap línea 2", "%",
                SentidoMetrica.MENOR_ES_MEJOR, new BigDecimal("8.0"), new BigDecimal("3.0"), null)));
    }

    @Nested
    @DisplayName("Creación")
    class Creacion {

        @Test
        void nace_en_borrador_y_con_el_rubro_del_equipo() {
            InformeA3 informe = informeDeMejora();

            assertThat(informe.estado()).isEqualTo(EstadoA3.BORRADOR);
            assertThat(informe.rubro()).isEqualTo(Rubro.INDUSTRIA_AGRO);
            assertThat(informe.autorId()).isEqualTo(AUTOR);
            assertThat(informe.facilitadorId()).isNull();
        }

        @Test
        void no_acepta_titulo_vacio() {
            assertThatThrownBy(() -> InformeA3.crear(EQUIPO, AUTOR, "  ",
                    TipoA3.MEJORA, Rubro.SOFTWARE, null))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .hasMessageContaining("Título");
        }

        @Test
        void un_a3_de_no_conformidad_nace_con_sus_datos_vacios_pero_presentes() {
            assertThat(informeDeNoConformidad().datosNoConformidad()).isNotNull();
            // Un A3 de Mejora no tiene esos datos: son nulos, no vacíos.
            assertThat(informeDeMejora().datosNoConformidad()).isNull();
        }
    }

    @Nested
    @DisplayName("Transición a ANALISIS")
    class HaciaAnalisis {

        @Test
        void informa_TODOS_los_faltantes_juntos_y_no_solo_el_primero() {
            InformeA3 informe = informeDeMejora();   // recién creado: le falta todo

            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.ANALISIS, AUTOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .satisfies(e -> {
                        List<String> faltantes = ((ReglaA3Incumplida) e).faltantes();
                        // Antecedentes, situación actual, objetivo, fecha y métrica: cinco.
                        assertThat(faltantes).hasSize(5);
                    });
        }

        @Test
        void avanza_cuando_el_problema_esta_planteado_y_medido() {
            InformeA3 informe = informeDeMejora();
            completarPlanificacion(informe);

            informe.avanzarA(EstadoA3.ANALISIS, AUTOR);

            assertThat(informe.estado()).isEqualTo(EstadoA3.ANALISIS);
            assertThat(informe.historial()).hasSize(1);
            assertThat(informe.historial().get(0).estadoAnterior()).isEqualTo(EstadoA3.BORRADOR);
        }

        @Test
        void no_saltea_etapas() {
            InformeA3 informe = informeDeMejora();
            completarPlanificacion(informe);

            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.IMPLEMENTACION, AUTOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .hasMessageContaining("no saltea etapas");
        }

        @Test
        void una_no_conformidad_no_se_analiza_sin_correccion_inmediata() {
            InformeA3 informe = informeDeNoConformidad();
            completarPlanificacion(informe);

            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.ANALISIS, AUTOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .satisfies(e -> assertThat(((ReglaA3Incumplida) e).faltantes())
                            .anyMatch(f -> f.contains("corrección inmediata")));
        }

        @Test
        void una_no_conformidad_con_su_correccion_registrada_si_avanza() {
            InformeA3 informe = informeDeNoConformidad();
            completarPlanificacion(informe);
            informe.actualizarNoConformidad(new DatosNoConformidad(
                    "Auditoría interna", "ISO 9001:2015", "8.5.1",
                    "Se retuvo el lote y se recalibró la balanza.", LocalDate.of(2027, 3, 15)));

            informe.avanzarA(EstadoA3.ANALISIS, AUTOR);

            assertThat(informe.estado()).isEqualTo(EstadoA3.ANALISIS);
        }
    }

    @Nested
    @DisplayName("Transición a IMPLEMENTACION: la contramedida huérfana")
    class HaciaImplementacion {

        private InformeA3 enAnalisisConCausaRaiz() {
            InformeA3 informe = informeDeMejora();
            completarPlanificacion(informe);
            informe.avanzarA(EstadoA3.ANALISIS, AUTOR);

            Porque p1 = new Porque(1, "Porque el sellado no cierra bien.");
            Porque p2 = new Porque(2, "Porque la temperatura de la selladora varía.");
            Porque p3 = new Porque(3, "Porque no hay control de temperatura en el arranque.");
            informe.reemplazarCadenasPorques(List.of(
                    new CadenaPorques(1, "El 8% de las unidades sale con scrap.", List.of(p1, p2, p3))));
            informe.marcarCausasRaiz(List.of(
                    new CausaRaiz(p3.id(), null, "No existe control de temperatura al arrancar la línea.")));
            return informe;
        }

        @Test
        void una_contramedida_que_no_ataca_ninguna_causa_raiz_bloquea_el_avance() {
            InformeA3 informe = enAnalisisConCausaRaiz();

            // Contramedida sin vínculos: es la "huérfana" que el método prohíbe.
            informe.reemplazarContramedidas(List.of(new Contramedida(
                    "Comprar una selladora nueva", "", Set.of(),
                    List.of(new AccionPlan("Pedir cotizaciones", UUID.randomUUID(),
                            LocalDate.of(2027, 4, 1), EstadoAccion.PENDIENTE)))));

            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.IMPLEMENTACION, AUTOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .satisfies(e -> assertThat(((ReglaA3Incumplida) e).faltantes())
                            .anyMatch(f -> f.contains("no se vincula a ninguna causa raíz")));
        }

        @Test
        void una_accion_sin_responsable_o_sin_fecha_bloquea_el_avance() {
            InformeA3 informe = enAnalisisConCausaRaiz();
            UUID causaId = informe.causasRaiz().get(0).id();

            informe.reemplazarContramedidas(List.of(new Contramedida(
                    "Control de temperatura en el arranque", "", Set.of(causaId),
                    List.of(new AccionPlan("Agregar el chequeo al checklist", null, null,
                            EstadoAccion.PENDIENTE)))));

            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.IMPLEMENTACION, AUTOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .satisfies(e -> assertThat(((ReglaA3Incumplida) e).faltantes())
                            .anyMatch(f -> f.contains("no tiene responsable o fecha")));
        }

        @Test
        void con_la_contramedida_vinculada_y_el_plan_completo_avanza() {
            InformeA3 informe = enAnalisisConCausaRaiz();
            UUID causaId = informe.causasRaiz().get(0).id();

            informe.reemplazarContramedidas(List.of(new Contramedida(
                    "Control de temperatura en el arranque", "", Set.of(causaId),
                    List.of(new AccionPlan("Agregar el chequeo al checklist", UUID.randomUUID(),
                            LocalDate.of(2027, 4, 1), EstadoAccion.PENDIENTE)))));

            informe.avanzarA(EstadoA3.IMPLEMENTACION, AUTOR);

            assertThat(informe.estado()).isEqualTo(EstadoA3.IMPLEMENTACION);
        }

        @Test
        void una_causa_raiz_tiene_que_venir_de_un_porque_o_de_una_causa_de_este_informe() {
            InformeA3 informe = enAnalisisConCausaRaiz();

            assertThatThrownBy(() -> informe.marcarCausasRaiz(List.of(
                    new CausaRaiz(UUID.randomUUID(), null, "Una causa inventada."))))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .satisfies(e -> assertThat(((ReglaA3Incumplida) e).faltantes())
                            .anyMatch(f -> f.contains("no está en este informe")));
        }
    }

    @Nested
    @DisplayName("Facilitador y cierre")
    class FacilitadorYCierre {

        @Test
        void nadie_facilita_su_propio_a3() {
            InformeA3 informe = informeDeMejora();

            assertThatThrownBy(() -> informe.asignarFacilitador(AUTOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .hasMessageContaining("Nadie puede facilitar su propio A3");
        }

        @Test
        void solo_el_facilitador_puede_cerrar() {
            InformeA3 informe = enSeguimientoListoParaCerrar();

            // El autor intenta cerrar: es un problema de PERMISOS (403), no de datos faltantes.
            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.CERRADO, AUTOR))
                    .isInstanceOf(AccesoDenegado.class)
                    .hasMessageContaining("Solo el facilitador");
        }

        @Test
        void el_facilitador_cierra_y_queda_registrado() {
            InformeA3 informe = enSeguimientoListoParaCerrar();

            informe.avanzarA(EstadoA3.CERRADO, FACILITADOR);

            assertThat(informe.estado()).isEqualTo(EstadoA3.CERRADO);
            assertThat(informe.cerradoEn()).isNotNull();
            assertThat(informe.historial()).last()
                    .satisfies(h -> assertThat(h.usuarioId()).isEqualTo(FACILITADOR));
        }

        @Test
        void un_a3_cerrado_no_se_modifica_mas() {
            InformeA3 informe = enSeguimientoListoParaCerrar();
            informe.avanzarA(EstadoA3.CERRADO, FACILITADOR);

            assertThatThrownBy(() -> informe.renombrar("Otro título"))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .hasMessageContaining("está cerrado");
        }

        @Test
        void no_se_cierra_sin_el_resultado_medido_de_las_metricas() {
            InformeA3 informe = enSeguimiento();
            informe.asignarFacilitador(FACILITADOR);
            informe.decidirCierre(DecisionCierre.ESTANDARIZAR, "El control de temperatura funcionó.");
            // Falta cargar el resultado de la métrica.

            assertThatThrownBy(() -> informe.avanzarA(EstadoA3.CERRADO, FACILITADOR))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .satisfies(e -> assertThat(((ReglaA3Incumplida) e).faltantes())
                            .anyMatch(f -> f.contains("resultado medido")));
        }

        /** Un A3 de Mejora en SEGUIMIENTO, con las acciones completadas. */
        private InformeA3 enSeguimiento() {
            InformeA3 informe = informeDeMejora();
            completarPlanificacion(informe);
            informe.avanzarA(EstadoA3.ANALISIS, AUTOR);

            Porque p1 = new Porque(1, "Porque el sellado no cierra bien.");
            Porque p2 = new Porque(2, "Porque la temperatura varía.");
            Porque p3 = new Porque(3, "Porque no hay control de temperatura en el arranque.");
            informe.reemplazarCadenasPorques(List.of(
                    new CadenaPorques(1, "El 8% sale con scrap.", List.of(p1, p2, p3))));
            informe.marcarCausasRaiz(List.of(
                    new CausaRaiz(p3.id(), null, "No hay control de temperatura al arrancar.")));

            UUID causaId = informe.causasRaiz().get(0).id();
            informe.reemplazarContramedidas(List.of(new Contramedida(
                    "Control de temperatura en el arranque", "", Set.of(causaId),
                    List.of(new AccionPlan("Agregar el chequeo al checklist", UUID.randomUUID(),
                            LocalDate.of(2027, 4, 1), EstadoAccion.PENDIENTE)))));
            informe.avanzarA(EstadoA3.IMPLEMENTACION, AUTOR);

            UUID accionId = informe.todasLasAcciones().get(0).id();
            informe.cambiarEstadoAccion(accionId, EstadoAccion.COMPLETADA);
            informe.avanzarA(EstadoA3.SEGUIMIENTO, AUTOR);
            return informe;
        }

        private InformeA3 enSeguimientoListoParaCerrar() {
            InformeA3 informe = enSeguimiento();
            informe.asignarFacilitador(FACILITADOR);
            informe.registrarResultadoDeMetrica(informe.metricas().get(0).id(), new BigDecimal("2.5"));
            informe.decidirCierre(DecisionCierre.ESTANDARIZAR, "El control de temperatura funcionó.");
            return informe;
        }
    }

    @Nested
    @DisplayName("Otras reglas")
    class OtrasReglas {

        @Test
        void las_categorias_de_ishikawa_las_define_el_rubro() {
            assertThatThrownBy(() -> new CausaIshikawa("TELEPATIA", "Algo raro", CATEGORIAS))
                    .isInstanceOf(ReglaA3Incumplida.class)
                    .hasMessageContaining("no existe en el rubro");
        }

        @Test
        void avisa_cuando_el_texto_culpa_a_personas_pero_no_lo_bloquea() {
            InformeA3 informe = informeDeMejora();

            informe.actualizarSecciones("", "La culpa es del operario del turno noche.", "", null);

            // Se guardó igual: es una sugerencia, no un error.
            assertThat(informe.situacionActual()).contains("culpa");
            assertThat(informe.advertenciasDeLenguaje()).isNotEmpty();
        }

        @Test
        void el_bloqueo_optimista_detecta_el_cambio_concurrente() {
            InformeA3 informe = informeDeMejora();
            informe.incrementarVersion();   // alguien más guardó: ahora está en la versión 1

            assertThatThrownBy(() -> informe.verificarVersion(0))
                    .isInstanceOf(uy.raiza3.compartido.dominio.excepciones.ConflictoDeVersion.class);
        }

        @Test
        void faltantesParaAvanzar_dice_lo_mismo_que_avanzarA_sin_cambiar_el_estado() {
            InformeA3 informe = informeDeMejora();

            List<String> faltantes = informe.faltantesParaAvanzar(AUTOR);

            assertThat(faltantes).hasSize(5);
            assertThat(informe.estado()).isEqualTo(EstadoA3.BORRADOR);
        }
    }
}
