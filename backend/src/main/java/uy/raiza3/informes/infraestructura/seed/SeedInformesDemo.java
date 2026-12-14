package uy.raiza3.informes.infraestructura.seed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import uy.raiza3.compartido.dominio.auxiliares.DatosDemo;
import uy.raiza3.identidad.ApiIdentidad;
import uy.raiza3.informes.aplicacion.puertos.RepositorioInformes;
import uy.raiza3.informes.dominio.AccionPlan;
import uy.raiza3.informes.dominio.CadenaPorques;
import uy.raiza3.informes.dominio.CausaIshikawa;
import uy.raiza3.informes.dominio.CausaRaiz;
import uy.raiza3.informes.dominio.Contramedida;
import uy.raiza3.informes.dominio.DatosNoConformidad;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.EstadoAccion;
import uy.raiza3.informes.dominio.InformeA3;
import uy.raiza3.informes.dominio.Metrica;
import uy.raiza3.informes.dominio.Porque;
import uy.raiza3.informes.dominio.SentidoMetrica;
import uy.raiza3.informes.dominio.TipoA3;

/**
 * Crea A3 de ejemplo al arrancar con el perfil {@code demo}.
 *
 * 📘 Carga TRES A3 en estados distintos a propósito, porque cada uno muestra algo que el otro no:
 *      • uno en BORRADOR, vacío → se ve la lista de faltantes desde cero;
 *      • uno en ANALISIS, con los porqués hechos → se ve la regla de la contramedida huérfana
 *        y el panel del coach con contenido real que revisar;
 *      • uno de NO CONFORMIDAD → se ven las reglas extra de ISO (corrección inmediata y
 *        verificación de eficacia).
 *
 * 💡 Ninguno viene con la causa raíz "resuelta" de antemano más allá de lo necesario: el valor
 *    del A3 está en hacer el análisis, no en leerlo hecho (ADR-004).
 */
@Component
@Profile("demo")
@Order(2)
public class SeedInformesDemo implements ApplicationRunner {

    private final RepositorioInformes informes;
    private final ApiIdentidad identidad;

    public SeedInformesDemo(RepositorioInformes informes, ApiIdentidad identidad) {
        this.informes = informes;
        this.identidad = identidad;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Si el seed de identidad no corrió, no hay equipo al que colgar los A3.
        if (identidad.buscarEquipo(DatosDemo.EQUIPO_PLANTA).isEmpty()) {
            return;
        }
        if (!informes.listarDeEquipo(DatosDemo.EQUIPO_PLANTA, null, null).isEmpty()) {
            return;   // ya está cargado
        }

        informes.guardar(enBorrador());
        informes.guardar(enAnalisis());
        informes.guardar(noConformidad());
    }

    /** Un A3 recién empezado: sirve para ver qué pide el sistema para poder avanzar. */
    private InformeA3 enBorrador() {
        return InformeA3.crear(DatosDemo.EQUIPO_PLANTA, DatosDemo.ANA,
                "Paradas de la línea 3 por atascos", TipoA3.MEJORA,
                identidad.buscarEquipo(DatosDemo.EQUIPO_PLANTA).orElseThrow().rubro(), null);
    }

    /** Un A3 con el análisis hecho, listo para trabajar las contramedidas. */
    private InformeA3 enAnalisis() {
        var rubro = identidad.buscarEquipo(DatosDemo.EQUIPO_PLANTA).orElseThrow().rubro();
        InformeA3 informe = InformeA3.crear(DatosDemo.EQUIPO_PLANTA, DatosDemo.ANA,
                "Scrap en la línea de envasado", TipoA3.MEJORA, rubro, "scrap-envasado");

        informe.actualizarSecciones(
                "El scrap de la línea 2 viene creciendo desde marzo y ya está afectando los plazos "
                        + "de entrega al cliente principal.",
                "En marzo el scrap fue del 8,2% de las unidades envasadas (3.280 de 40.000), medido "
                        + "con el conteo de rechazo al final de la línea 2. En enero era del 3,1%.",
                "Bajar el scrap de la línea 2 al 3% sostenido durante dos meses.",
                LocalDate.now().plusMonths(4));

        informe.reemplazarMetricas(List.of(
                new Metrica("Scrap línea 2", "%", SentidoMetrica.MENOR_ES_MEJOR,
                        new BigDecimal("8.2"), new BigDecimal("3.0"), null),
                new Metrica("Unidades rechazadas por turno", "u", SentidoMetrica.MENOR_ES_MEJOR,
                        new BigDecimal("110"), new BigDecimal("40"), null)));

        informe.asignarFacilitador(DatosDemo.BRUNO);
        informe.avanzarA(EstadoA3.ANALISIS, DatosDemo.ANA);

        // El análisis: una cadena de porqués que baja hasta algo sobre lo que se puede actuar.
        Porque p1 = new Porque(1, "Porque el sellado del envase no cierra de forma uniforme.");
        Porque p2 = new Porque(2, "Porque la temperatura de la selladora varía durante el turno.");
        Porque p3 = new Porque(3, "Porque no se verifica la temperatura al arrancar la línea.");
        informe.reemplazarCadenasPorques(List.of(new CadenaPorques(1,
                "El 8,2% de las unidades de la línea 2 sale con scrap.", List.of(p1, p2, p3))));

        informe.reemplazarCausasIshikawa(List.of(
                new CausaIshikawa("MAQUINA", "La selladora no tiene registro de temperatura.",
                        List.of("METODO", "MANO_DE_OBRA", "MAQUINA", "MATERIAL", "MEDICION", "MEDIO_AMBIENTE")),
                new CausaIshikawa("METODO", "El checklist de arranque no incluye la temperatura.",
                        List.of("METODO", "MANO_DE_OBRA", "MAQUINA", "MATERIAL", "MEDICION", "MEDIO_AMBIENTE"))));

        informe.marcarCausasRaiz(List.of(new CausaRaiz(p3.id(), null,
                "El procedimiento de arranque no contempla verificar la temperatura de sellado.")));

        var causaId = informe.causasRaiz().get(0).id();
        informe.reemplazarContramedidas(List.of(new Contramedida(
                "Verificación de temperatura en el arranque",
                "Agregar el control de temperatura al checklist y registrar el valor por turno.",
                Set.of(causaId),
                List.of(
                        new AccionPlan("Agregar el ítem al checklist de arranque de la línea 2",
                                DatosDemo.CARLA, LocalDate.now().plusWeeks(2), EstadoAccion.EN_CURSO),
                        new AccionPlan("Capacitar a los tres turnos en el nuevo checklist",
                                DatosDemo.BRUNO, LocalDate.now().plusWeeks(4), EstadoAccion.PENDIENTE)))));

        return informe;
    }

    /** Un A3 de No conformidad, para ver las reglas extra de ISO. */
    private InformeA3 noConformidad() {
        var rubro = identidad.buscarEquipo(DatosDemo.EQUIPO_PLANTA).orElseThrow().rubro();
        InformeA3 informe = InformeA3.crear(DatosDemo.EQUIPO_PLANTA, DatosDemo.BRUNO,
                "Desvío en el control de peso del lote 4471", TipoA3.NO_CONFORMIDAD, rubro, null);

        informe.actualizarSecciones(
                "Una auditoría interna detectó envases por debajo del peso declarado en el lote 4471.",
                "De 200 envases muestreados del lote 4471, 14 estaban entre 2% y 4% por debajo del "
                        + "peso declarado. La balanza de control no registraba datos desde el 3 de marzo.",
                "Cero envases fuera de tolerancia de peso en los próximos tres lotes auditados.",
                LocalDate.now().plusMonths(2));

        informe.reemplazarMetricas(List.of(new Metrica("Envases fuera de tolerancia", "u",
                SentidoMetrica.MENOR_ES_MEJOR, new BigDecimal("14"), new BigDecimal("0"), null)));

        // La corrección inmediata es lo que CONTIENE el problema; sin esto el A3 no puede
        // pasar a análisis (regla de la No conformidad).
        informe.actualizarNoConformidad(new DatosNoConformidad(
                "Auditoría interna", "ISO 9001:2015", "8.5.1 Control de la producción",
                "Se retuvo el lote 4471, se recalibró la balanza y se reprocesaron los envases fuera de peso.",
                LocalDate.now().minusDays(10)));

        informe.asignarFacilitador(DatosDemo.ANA);
        return informe;
    }
}
