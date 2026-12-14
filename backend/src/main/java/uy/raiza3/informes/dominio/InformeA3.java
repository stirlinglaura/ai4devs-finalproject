package uy.raiza3.informes.dominio;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.RaizAgregado;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.informes.Seccion;

/**
 * 📘 AGREGADO RAÍZ: el informe A3. Es la clase más importante del proyecto.
 *
 * <b>Es la ÚNICA puerta para modificar un A3.</b> No hay setters públicos: cada cambio pasa por
 * un método con nombre de negocio ({@code marcarCausasRaiz}, {@code avanzarA}). Eso se llama
 * "modelo de dominio rico"; lo contrario —clases con getters y setters y la lógica desparramada
 * en servicios— se llama "modelo anémico" y es un antipatrón en DDD: las reglas terminan
 * duplicadas en cada servicio que toca el objeto, y basta que una copia se olvide para que el
 * A3 quede inválido.
 *
 * <b>Java puro: sin Spring y sin JPA.</b> Ni una anotación. Así las reglas del método A3 se
 * testean en milisegundos, sin levantar un contexto ni una base de datos, y se pueden leer sin
 * saber nada de frameworks. Las anotaciones de persistencia van en infraestructura, sobre otras
 * clases que mapean a esta.
 *
 * <b>Un solo agregado para los dos tipos de A3</b> (ADR-011): {@code tipo} distingue MEJORA de
 * NO_CONFORMIDAD, y la No conformidad agrega value objects y reglas extra DENTRO de los mismos
 * métodos de validación, no un modelo paralelo.
 *
 * 💡 Las validaciones devuelven una LISTA de faltantes y no lanzan en el primer error: ver
 *    {@link #avanzarA(EstadoA3, UUID)}.
 */
public class InformeA3 extends RaizAgregado {

    // ── Identidad y contexto ────────────────────────────────────────────────────────────────
    private final UUID equipoId;
    private final UUID autorId;
    private UUID facilitadorId;
    private String titulo;
    private final TipoA3 tipo;
    /** Se COPIA del equipo al crear el A3: si el equipo cambia de rubro, los A3 viejos no se alteran. */
    private final Rubro rubro;
    private EstadoA3 estado;
    private final String plantillaOrigen;

    // ── Secciones de texto ──────────────────────────────────────────────────────────────────
    private String antecedentes = "";
    private String situacionActual = "";
    private String objetivoDescripcion = "";
    private LocalDate objetivoFecha;
    private String conclusion = "";
    private DecisionCierre decisionCierre;

    // ── Colecciones privadas: la raíz es la única que las modifica ───────────────────────────
    private final List<Metrica> metricas = new ArrayList<>();
    private final List<CadenaPorques> cadenasPorques = new ArrayList<>();
    private final List<CausaIshikawa> causasIshikawa = new ArrayList<>();
    private final List<CausaRaiz> causasRaiz = new ArrayList<>();
    private final List<Contramedida> contramedidas = new ArrayList<>();
    private final List<CambioEstado> historial = new ArrayList<>();

    // ── Solo para A3 de No conformidad ──────────────────────────────────────────────────────
    private DatosNoConformidad datosNoConformidad;
    private VerificacionEficacia verificacionEficacia;

    // ── Marcas de tiempo ────────────────────────────────────────────────────────────────────
    private final Instant creadoEn;
    private Instant actualizadoEn;
    private Instant cerradoEn;

    private InformeA3(UUID equipoId, UUID autorId, String titulo, TipoA3 tipo, Rubro rubro, String plantillaOrigen) {
        this.equipoId = java.util.Objects.requireNonNull(equipoId, "equipoId");
        this.autorId = java.util.Objects.requireNonNull(autorId, "autorId");
        this.titulo = Limites.obligatorio(titulo, Limites.TITULO, "Título del A3");
        this.tipo = java.util.Objects.requireNonNull(tipo, "tipo");
        this.rubro = java.util.Objects.requireNonNull(rubro, "rubro");
        this.plantillaOrigen = plantillaOrigen;
        this.estado = EstadoA3.BORRADOR;
        this.datosNoConformidad = tipo == TipoA3.NO_CONFORMIDAD ? DatosNoConformidad.vacio() : null;
        this.creadoEn = Instant.now();
        this.actualizadoEn = this.creadoEn;
    }

    /**
     * Crea un A3 nuevo, en estado BORRADOR.
     *
     * 📘 El constructor es privado y se entra por un método con nombre ("factory method"):
     *    se lee mejor en el caso de uso y deja lugar para validar antes de construir.
     *
     * @param plantillaOrigen código de la plantilla de la que se partió, o null si es desde cero
     */
    public static InformeA3 crear(UUID equipoId, UUID autorId, String titulo, TipoA3 tipo,
                                  Rubro rubro, String plantillaOrigen) {
        return new InformeA3(equipoId, autorId, titulo, tipo, rubro, plantillaOrigen);
    }

    // TODO entrega 2: agregar un constructor de reconstrucción (id, version y todos los campos)
    //      cuando exista el mapeador JPA en infraestructura/persistencia. Hoy no hace falta:
    //      el repositorio en memoria guarda la misma instancia.

    // ════════════════════════════════════════════════════════════════════════════════════════
    //  CAMBIOS DE CONTENIDO
    //  Todos empiezan verificando que el A3 se pueda editar y terminan marcando la fecha.
    // ════════════════════════════════════════════════════════════════════════════════════════

    public void renombrar(String nuevoTitulo) {
        verificarEditable();
        this.titulo = Limites.obligatorio(nuevoTitulo, Limites.TITULO, "Título del A3");
        marcarModificado();
    }

    /**
     * Guarda las secciones de texto (es el guardado automático de la pantalla).
     *
     * 💡 Acepta secciones a medio escribir a propósito: el A3 se completa de a poco, en varias
     *    sesiones. Lo que NO se puede dejar a medias es AVANZAR de estado; ahí se exige todo.
     */
    public void actualizarSecciones(String antecedentes, String situacionActual,
                                    String objetivoDescripcion, LocalDate objetivoFecha) {
        verificarEditable();
        this.antecedentes = Limites.texto(antecedentes, Limites.MAXIMO, "Antecedentes");
        this.situacionActual = Limites.texto(situacionActual, Limites.MAXIMO, "Situación actual");
        this.objetivoDescripcion = Limites.texto(objetivoDescripcion, Limites.MAXIMO, "Objetivo");
        this.objetivoFecha = objetivoFecha;
        marcarModificado();
    }

    public void reemplazarMetricas(List<Metrica> nuevas) {
        verificarEditable();
        metricas.clear();
        metricas.addAll(nuevas);
        marcarModificado();
    }

    public void reemplazarCadenasPorques(List<CadenaPorques> nuevas) {
        verificarEditable();
        long ordenesDistintos = nuevas.stream().map(CadenaPorques::orden).distinct().count();
        if (ordenesDistintos != nuevas.size()) {
            throw new ReglaA3Incumplida("Hay dos cadenas de porqués con el mismo orden.");
        }
        cadenasPorques.clear();
        cadenasPorques.addAll(nuevas);
        // Las causas raíz apuntan a porqués; si los porqués cambiaron, las que quedaron colgadas se van.
        descartarCausasRaizHuerfanas();
        marcarModificado();
    }

    public void reemplazarCausasIshikawa(List<CausaIshikawa> nuevas) {
        verificarEditable();
        causasIshikawa.clear();
        causasIshikawa.addAll(nuevas);
        descartarCausasRaizHuerfanas();
        marcarModificado();
    }

    /**
     * Marca qué porqués o causas de Ishikawa son causa raíz.
     *
     * 📘 Invariante: cada causa raíz tiene que apuntar a un porqué o a una causa de Ishikawa
     *    QUE EXISTA en este informe. Si no, el A3 perdería la trazabilidad de dónde salió la
     *    causa, que es justamente lo que lo hace valioso.
     */
    public void marcarCausasRaiz(List<CausaRaiz> nuevas) {
        verificarEditable();
        Set<UUID> idsDePorques = cadenasPorques.stream()
                .flatMap(c -> c.porques().stream())
                .map(Porque::id)
                .collect(Collectors.toSet());
        Set<UUID> idsDeIshikawa = causasIshikawa.stream().map(CausaIshikawa::id).collect(Collectors.toSet());

        List<String> faltantes = new ArrayList<>();
        for (CausaRaiz c : nuevas) {
            boolean apuntaBien = (c.porqueId() != null && idsDePorques.contains(c.porqueId()))
                    || (c.causaIshikawaId() != null && idsDeIshikawa.contains(c.causaIshikawaId()));
            if (!apuntaBien) {
                faltantes.add("La causa raíz «" + c.descripcion()
                        + "» apunta a un porqué o a una causa que no está en este informe.");
            }
        }
        if (!faltantes.isEmpty()) {
            throw new ReglaA3Incumplida(faltantes);
        }

        causasRaiz.clear();
        causasRaiz.addAll(nuevas);
        marcarModificado();
    }

    /** Reemplaza contramedidas, sus vínculos con las causas raíz y el plan de acciones. */
    public void reemplazarContramedidas(List<Contramedida> nuevas) {
        verificarEditable();
        Set<UUID> idsDeCausasRaiz = causasRaiz.stream().map(CausaRaiz::id).collect(Collectors.toSet());
        nuevas.forEach(c -> c.verificarQueLasCausasExistan(idsDeCausasRaiz));
        contramedidas.clear();
        contramedidas.addAll(nuevas);
        marcarModificado();
    }

    /**
     * Cambia el estado de una acción del plan.
     *
     * 💡 Fijate que se entra por el informe y no por la acción: así nadie puede completar una
     *    acción de un A3 ya cerrado, ni saltearse el control de permisos del caso de uso.
     */
    public void cambiarEstadoAccion(UUID accionId, EstadoAccion nuevoEstado) {
        verificarEditable();
        AccionPlan accion = contramedidas.stream()
                .map(c -> c.buscarAccion(accionId))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new ReglaA3Incumplida("Esa acción no pertenece a este informe."));
        accion.cambiarEstado(nuevoEstado);
        marcarModificado();
    }

    /**
     * Asigna el facilitador del A3.
     *
     * 📘 REGLA NO NEGOCIABLE: nadie facilita su propio A3. El facilitador es quien cuestiona el
     *    análisis y, al final, el único que puede cerrarlo. Si fuera el mismo autor, el control
     *    sería decorativo: nadie se audita a sí mismo con rigor.
     */
    public void asignarFacilitador(UUID nuevoFacilitadorId) {
        verificarEditable();
        if (nuevoFacilitadorId == null) {
            throw new ReglaA3Incumplida("Falta indicar quién va a facilitar el A3.");
        }
        if (nuevoFacilitadorId.equals(autorId)) {
            throw new ReglaA3Incumplida("Nadie puede facilitar su propio A3: "
                    + "el facilitador es quien cuestiona el análisis y el único que puede cerrarlo.");
        }
        this.facilitadorId = nuevoFacilitadorId;
        marcarModificado();
    }

    /** Solo para A3 de No conformidad: origen, norma, requisito y corrección inmediata. */
    public void actualizarNoConformidad(DatosNoConformidad datos) {
        verificarEditable();
        verificarQueSeaNoConformidad("los datos de no conformidad");
        this.datosNoConformidad = java.util.Objects.requireNonNull(datos, "datos");
        marcarModificado();
    }

    /**
     * Solo para No conformidad, y solo en SEGUIMIENTO: registra que alguien comprobó con
     * evidencia que lo hecho funcionó.
     */
    public void registrarVerificacionEficacia(VerificacionEficacia verificacion) {
        verificarEditable();
        verificarQueSeaNoConformidad("la verificación de eficacia");
        if (estado != EstadoA3.SEGUIMIENTO) {
            throw new ReglaA3Incumplida("La verificación de eficacia se registra en Seguimiento, "
                    + "cuando ya pasó tiempo suficiente para saber si el problema volvió. "
                    + "Este A3 está en " + estado.legible() + ".");
        }
        this.verificacionEficacia = java.util.Objects.requireNonNull(verificacion, "verificacion");
        marcarModificado();
    }

    /** Qué se hace con lo aprendido: estandarizar o iterar, más la conclusión escrita. */
    public void decidirCierre(DecisionCierre decision, String conclusion) {
        verificarEditable();
        this.decisionCierre = java.util.Objects.requireNonNull(decision, "decision");
        this.conclusion = Limites.obligatorio(conclusion, Limites.MAXIMO, "Conclusión");
        marcarModificado();
    }

    /** Carga el resultado medido de una métrica (etapa de Seguimiento). */
    public void registrarResultadoDeMetrica(UUID metricaId, java.math.BigDecimal resultado) {
        verificarEditable();
        Metrica metrica = metricas.stream()
                .filter(m -> m.id().equals(metricaId))
                .findFirst()
                .orElseThrow(() -> new ReglaA3Incumplida("Esa métrica no pertenece a este informe."));
        reemplazarMetrica(metrica, resultado);
        marcarModificado();
    }

    private void reemplazarMetrica(Metrica vieja, java.math.BigDecimal resultado) {
        int i = metricas.indexOf(vieja);
        metricas.set(i, new Metrica(vieja.id(), vieja.nombre(), vieja.unidad(), vieja.sentido(),
                vieja.lineaBase(), vieja.valorObjetivo(), resultado));
    }

    // ════════════════════════════════════════════════════════════════════════════════════════
    //  TRANSICIONES DE ESTADO (el corazón de las reglas del método)
    // ════════════════════════════════════════════════════════════════════════════════════════

    /**
     * Avanza el A3 al siguiente estado del ciclo PDCA.
     *
     * 📘 DEVUELVE TODOS LOS FALTANTES DE UNA VEZ. Si faltan tres cosas, {@link ReglaA3Incumplida}
     *    las lleva a las tres. Mostrar un error por vez obliga a la persona a reintentar a ciegas
     *    y convierte el método A3 en una pelea contra el formulario.
     *
     * @param destino   el estado que sigue (no se saltean etapas ni se vuelve atrás)
     * @param usuarioId quién pide avanzar (importa al cerrar: solo el facilitador puede)
     * @throws ReglaA3Incumplida con la lista completa de lo que falta
     */
    public void avanzarA(EstadoA3 destino, UUID usuarioId) {
        if (estado == EstadoA3.CERRADO) {
            throw new ReglaA3Incumplida("Este A3 ya está cerrado. Si hay que seguir trabajando, "
                    + "abrí uno nuevo: así queda la historia de los dos.");
        }
        if (!estado.esSiguiente(destino)) {
            throw new ReglaA3Incumplida("Desde " + estado.legible() + " el único paso posible es "
                    + estado.siguiente().map(EstadoA3::legible).orElse("ninguno")
                    + ", y se pidió " + destino.legible() + ". El A3 no saltea etapas ni vuelve atrás.");
        }

        List<String> faltantes = validarPara(destino, usuarioId);
        if (!faltantes.isEmpty()) {
            throw new ReglaA3Incumplida(faltantes);
        }

        historial.add(new CambioEstado(estado, destino, usuarioId, Instant.now()));
        this.estado = destino;
        if (destino == EstadoA3.CERRADO) {
            this.cerradoEn = Instant.now();
        }
        marcarModificado();
    }

    /**
     * Qué falta para pasar al estado siguiente, SIN intentar pasar.
     *
     * 💡 Lo usa la pantalla para mostrar la lista de pendientes mientras la persona trabaja,
     *    en vez de que se entere recién al apretar "Avanzar". Es la misma validación que corre
     *    {@link #avanzarA(EstadoA3, UUID)}: una sola fuente de verdad, así la pantalla no puede
     *    decir una cosa y el servidor otra.
     *
     * @return la lista de faltantes (vacía si ya se puede avanzar, o si el A3 está cerrado)
     */
    public List<String> faltantesParaAvanzar(UUID usuarioId) {
        Optional<EstadoA3> destino = estado.siguiente();
        if (destino.isEmpty()) {
            return List.of();
        }
        try {
            return validarPara(destino.get(), usuarioId);
        } catch (AccesoDenegado e) {
            // "Solo el facilitador puede cerrar" es un permiso, no un dato faltante. Como acá
            // solo se está mostrando información, se lo cuenta como un pendiente más.
            return List.of(e.getMessage());
        }
    }

    private List<String> validarPara(EstadoA3 destino, UUID usuarioId) {
        return switch (destino) {
            case ANALISIS -> validarListoParaAnalisis();
            case IMPLEMENTACION -> validarListoParaImplementacion();
            case SEGUIMIENTO -> validarListoParaSeguimiento();
            case CERRADO -> validarListoParaCierre(usuarioId);
            case BORRADOR -> List.of("No se puede volver a Borrador.");
        };
    }

    /** BORRADOR → ANALISIS: el problema tiene que estar bien planteado y medido. */
    private List<String> validarListoParaAnalisis() {
        List<String> faltantes = new ArrayList<>();

        if (antecedentes.isBlank()) {
            faltantes.add("Escribí los antecedentes: ¿por qué este problema importa ahora?");
        }
        if (situacionActual.isBlank()) {
            faltantes.add("Describí la situación actual con hechos observados, no con hipótesis.");
        }
        if (objetivoDescripcion.isBlank()) {
            faltantes.add("Escribí el objetivo: qué querés lograr.");
        }
        if (objetivoFecha == null) {
            faltantes.add("Ponele fecha al objetivo: un objetivo sin fecha no se puede verificar.");
        }
        if (metricas.isEmpty()) {
            faltantes.add("Agregá al menos una métrica con línea base y valor objetivo: "
                    + "sin medición no se sabe si el problema mejoró.");
        }

        // Regla extra de la No conformidad: sin contención registrada no se analiza.
        if (tipo == TipoA3.NO_CONFORMIDAD) {
            faltantes.addAll(datosNoConformidad.faltantesParaAnalisis());
        }
        return faltantes;
    }

    /**
     * ANALISIS → IMPLEMENTACION: el análisis tiene que haberse hecho, y el plan tiene que ser
     * ejecutable.
     *
     * Acá vive la regla de la contramedida huérfana, que es la que más cuida este método.
     */
    private List<String> validarListoParaImplementacion() {
        List<String> faltantes = new ArrayList<>();

        boolean hizoAlgunAnalisis = cadenasPorques.stream().anyMatch(CadenaPorques::esProfunda)
                || !causasIshikawa.isEmpty();
        if (!hizoAlgunAnalisis) {
            faltantes.add("Analizá el problema antes de proponer soluciones: completá una cadena de "
                    + "al menos " + CadenaPorques.PORQUES_MINIMOS + " porqués, o clasificá causas en el Ishikawa.");
        }
        if (causasRaiz.isEmpty()) {
            faltantes.add("Marcá al menos una causa raíz (en los porqués o en el Ishikawa).");
        }
        if (contramedidas.isEmpty()) {
            faltantes.add("Proponé al menos una contramedida.");
        }

        // Ninguna contramedida huérfana: toda contramedida ataca al menos una causa raíz.
        contramedidas.stream()
                .filter(Contramedida::esHuerfana)
                .forEach(c -> faltantes.add("La contramedida «" + c.titulo()
                        + "» no se vincula a ninguna causa raíz: o ataca una causa, o no va en este A3."));

        // Cada acción del plan necesita responsable y fecha para poder ejecutarse.
        todasLasAcciones().stream()
                .filter(a -> !a.esEjecutable())
                .forEach(a -> faltantes.add("La acción «" + a.descripcion() + "» no tiene responsable o fecha."));

        if (todasLasAcciones().isEmpty()) {
            faltantes.add("Las contramedidas necesitan al menos una acción en el plan: "
                    + "qué se hace, quién lo hace y para cuándo.");
        }
        return faltantes;
    }

    /** IMPLEMENTACION → SEGUIMIENTO: no se verifica lo que todavía no se hizo. */
    private List<String> validarListoParaSeguimiento() {
        List<String> faltantes = new ArrayList<>();
        List<AccionPlan> pendientes = todasLasAcciones().stream()
                .filter(a -> !a.estaCompletada())
                .toList();
        pendientes.forEach(a -> faltantes.add("La acción «" + a.descripcion() + "» todavía no está completada."));
        if (!pendientes.isEmpty()) {
            faltantes.add("No se puede verificar el resultado de acciones que todavía no se ejecutaron.");
        }
        return faltantes;
    }

    /** SEGUIMIENTO → CERRADO: resultados medidos, decisión tomada, y cierra el facilitador. */
    private List<String> validarListoParaCierre(UUID usuarioId) {
        List<String> faltantes = new ArrayList<>();

        if (facilitadorId == null) {
            faltantes.add("Este A3 no tiene facilitador asignado, y solo el facilitador puede cerrarlo.");
        } else if (!facilitadorId.equals(usuarioId)) {
            // Es un problema de permisos, no de datos faltantes: se responde 403 y no 422.
            throw new AccesoDenegado("Solo el facilitador del A3 puede cerrarlo.");
        }

        metricas.stream()
                .filter(m -> !m.tieneResultado())
                .forEach(m -> faltantes.add("Falta el resultado medido de la métrica «" + m.nombre() + "»."));

        if (decisionCierre == null) {
            faltantes.add("Falta la decisión de cierre: ¿se estandariza lo que funcionó o se itera?");
        }
        if (conclusion.isBlank()) {
            faltantes.add("Escribí la conclusión: qué aprendió el equipo.");
        }

        // Regla extra de la No conformidad: no se cierra sin verificación de eficacia.
        if (tipo == TipoA3.NO_CONFORMIDAD && verificacionEficacia == null) {
            faltantes.add("Una No conformidad no se cierra sin verificación de eficacia: "
                    + "hace falta que alguien compruebe, con evidencia, que el problema no volvió.");
        }
        return faltantes;
    }

    // ════════════════════════════════════════════════════════════════════════════════════════
    //  CONSULTAS
    // ════════════════════════════════════════════════════════════════════════════════════════

    /**
     * Devuelve el texto de una sección, aplanado, para que el coach la revise.
     *
     * 💡 El coach recibe TEXTO, no el objeto: no hay forma de que modifique el A3 (ADR-004).
     */
    public String textoDeSeccion(Seccion seccion) {
        return switch (seccion) {
            case ANTECEDENTES -> antecedentes;
            case SITUACION_ACTUAL -> situacionActual;
            case OBJETIVO -> objetivoDescripcion
                    + (objetivoFecha != null ? "\nFecha objetivo: " + objetivoFecha : "")
                    + "\n" + metricas.stream()
                            .map(m -> "- " + m.nombre() + " (" + m.unidad() + "): de " + m.lineaBase()
                                    + " a " + m.valorObjetivo() + " [" + m.sentido() + "]")
                            .collect(Collectors.joining("\n"));
            case CAUSA_RAIZ -> textoDelAnalisis();
            case CONTRAMEDIDAS -> contramedidas.stream()
                    .map(c -> "- " + c.titulo() + ": " + c.descripcion())
                    .collect(Collectors.joining("\n"));
            case PLAN -> todasLasAcciones().stream()
                    .map(a -> "- " + a.descripcion() + " [" + a.estado() + "]")
                    .collect(Collectors.joining("\n"));
            case SEGUIMIENTO -> metricas.stream()
                    .map(m -> "- " + m.nombre() + ": objetivo " + m.valorObjetivo()
                            + ", resultado " + (m.tieneResultado() ? m.resultado() : "sin medir"))
                    .collect(Collectors.joining("\n")) + "\n" + conclusion;
        };
    }

    private String textoDelAnalisis() {
        StringBuilder sb = new StringBuilder();
        for (CadenaPorques cadena : cadenasPorques) {
            sb.append("Cadena ").append(cadena.orden()).append(" — ").append(cadena.problemaInicial()).append("\n");
            cadena.porques().forEach(p -> sb.append("  ").append(p.nivel()).append(". ").append(p.texto()).append("\n"));
        }
        if (!causasIshikawa.isEmpty()) {
            sb.append("Causas por categoría:\n");
            causasIshikawa.forEach(c -> sb.append("  [").append(c.categoria()).append("] ").append(c.texto()).append("\n"));
        }
        if (!causasRaiz.isEmpty()) {
            sb.append("Causas raíz marcadas:\n");
            causasRaiz.forEach(c -> sb.append("  - ").append(c.descripcion()).append("\n"));
        }
        return sb.toString();
    }

    /**
     * Revisa los textos del análisis buscando lenguaje que culpe a personas.
     *
     * 💡 Devuelve SUGERENCIAS, no errores: el A3 se guarda igual. El objetivo del método no es
     *    buscar culpables sino mejorar el sistema, pero quien escribe decide cómo lo escribe.
     */
    public List<String> advertenciasDeLenguaje() {
        List<String> avisos = new ArrayList<>();
        if (LenguajeSinCulpables.pareceCulpar(situacionActual)) {
            avisos.add(LenguajeSinCulpables.sugerencia("Situación actual"));
        }
        cadenasPorques.stream()
                .flatMap(c -> c.porques().stream())
                .filter(p -> LenguajeSinCulpables.pareceCulpar(p.texto()))
                .forEach(p -> avisos.add(LenguajeSinCulpables.sugerencia("Porqué " + p.nivel())));
        causasRaiz.stream()
                .filter(c -> LenguajeSinCulpables.pareceCulpar(c.descripcion()))
                .forEach(c -> avisos.add(LenguajeSinCulpables.sugerencia("Causa raíz")));
        return avisos;
    }

    /**
     * 🔒 AUTORIZACIÓN POR OBJETO: ¿este A3 es del equipo indicado?
     * Lo usa cada caso de uso antes de devolver o modificar el informe.
     */
    public boolean perteneceAlEquipo(UUID unEquipoId) {
        return equipoId.equals(unEquipoId);
    }

    public List<AccionPlan> todasLasAcciones() {
        return contramedidas.stream().flatMap(c -> c.acciones().stream()).toList();
    }

    /** Las categorías de Ishikawa válidas las decide el rubro; el dominio solo las aplica. */
    public void verificarCategoriasDelRubro(Collection<String> categoriasValidas) {
        causasIshikawa.stream()
                .filter(c -> !categoriasValidas.contains(c.categoria()))
                .findFirst()
                .ifPresent(c -> {
                    throw new ReglaA3Incumplida("La categoría «" + c.categoria() + "» no existe en el rubro de este A3.");
                });
    }

    // ── Guardas internas ────────────────────────────────────────────────────────────────────

    private void verificarEditable() {
        if (estado == EstadoA3.CERRADO) {
            throw new ReglaA3Incumplida("Este A3 está cerrado y no se puede modificar: "
                    + "su historia queda como quedó. Para seguir trabajando, abrí uno nuevo.");
        }
    }

    private void verificarQueSeaNoConformidad(String que) {
        if (tipo != TipoA3.NO_CONFORMIDAD) {
            throw new ReglaA3Incumplida("Solo un A3 de No conformidad tiene " + que + ".");
        }
    }

    /** Si cambiaron los porqués o las causas, las causas raíz que quedaron sin origen se descartan. */
    private void descartarCausasRaizHuerfanas() {
        Set<UUID> idsDePorques = cadenasPorques.stream()
                .flatMap(c -> c.porques().stream())
                .map(Porque::id)
                .collect(Collectors.toSet());
        Set<UUID> idsDeIshikawa = causasIshikawa.stream().map(CausaIshikawa::id).collect(Collectors.toSet());
        causasRaiz.removeIf(c -> !(idsDePorques.contains(c.porqueId()) || idsDeIshikawa.contains(c.causaIshikawaId())));
    }

    private void marcarModificado() {
        this.actualizadoEn = Instant.now();
    }

    // ── Lectura (sin setters: la única forma de cambiar algo son los métodos de arriba) ──────

    public UUID equipoId() {
        return equipoId;
    }

    public UUID autorId() {
        return autorId;
    }

    public UUID facilitadorId() {
        return facilitadorId;
    }

    public String titulo() {
        return titulo;
    }

    public TipoA3 tipo() {
        return tipo;
    }

    public Rubro rubro() {
        return rubro;
    }

    public EstadoA3 estado() {
        return estado;
    }

    public String plantillaOrigen() {
        return plantillaOrigen;
    }

    public String antecedentes() {
        return antecedentes;
    }

    public String situacionActual() {
        return situacionActual;
    }

    public String objetivoDescripcion() {
        return objetivoDescripcion;
    }

    public LocalDate objetivoFecha() {
        return objetivoFecha;
    }

    public String conclusion() {
        return conclusion;
    }

    public DecisionCierre decisionCierre() {
        return decisionCierre;
    }

    public List<Metrica> metricas() {
        return List.copyOf(metricas);
    }

    public List<CadenaPorques> cadenasPorques() {
        return List.copyOf(cadenasPorques);
    }

    public List<CausaIshikawa> causasIshikawa() {
        return List.copyOf(causasIshikawa);
    }

    public List<CausaRaiz> causasRaiz() {
        return List.copyOf(causasRaiz);
    }

    public List<Contramedida> contramedidas() {
        return List.copyOf(contramedidas);
    }

    public List<CambioEstado> historial() {
        return List.copyOf(historial);
    }

    public DatosNoConformidad datosNoConformidad() {
        return datosNoConformidad;
    }

    public VerificacionEficacia verificacionEficacia() {
        return verificacionEficacia;
    }

    public Instant creadoEn() {
        return creadoEn;
    }

    public Instant actualizadoEn() {
        return actualizadoEn;
    }

    public Instant cerradoEn() {
        return cerradoEn;
    }
}
