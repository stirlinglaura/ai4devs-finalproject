package uy.raiza3.informes.aplicacion.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.informes.dominio.DecisionCierre;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.EstadoAccion;
import uy.raiza3.informes.dominio.SentidoMetrica;
import uy.raiza3.informes.dominio.TipoA3;

/**
 * DTO de entrada y salida de los casos de uso de informes (ver DtosIdentidad para qué es un DTO).
 *
 * 📘 Fijate un detalle importante: los DTO de ENTRADA no tienen ids de entidades hijas nuevas.
 *    Los ids los genera el dominio. Si el cliente pudiera mandar el id de una contramedida
 *    nueva, podría pisar la de otro informe.
 *
 * 💡 Casi todos los endpoints de edición son "reemplazar la lista completa" y no "agregar uno".
 *    Es deliberado: la pantalla del A3 es un formulario que se guarda solo, y reemplazar la
 *    lista entera evita toda una familia de errores de sincronización (agregué dos veces,
 *    borré algo que ya no estaba) sin necesidad de operaciones de parcheo finas.
 */
public final class DtosInformes {

    private DtosInformes() {
    }

    // ── Entrada ─────────────────────────────────────────────────────────────────────────────

    public record PedidoCrearInforme(String titulo, TipoA3 tipo, String plantillaOrigen) {
    }

    public record PedidoSecciones(
            String antecedentes,
            String situacionActual,
            String objetivoDescripcion,
            LocalDate objetivoFecha,
            long version) {
    }

    public record PedidoMetrica(
            String nombre,
            String unidad,
            SentidoMetrica sentido,
            BigDecimal lineaBase,
            BigDecimal valorObjetivo,
            BigDecimal resultado) {
    }

    public record PedidoPorque(int nivel, String texto) {
    }

    public record PedidoCadenaPorques(int orden, String problemaInicial, List<PedidoPorque> porques) {
    }

    public record PedidoCausaIshikawa(String categoria, String texto) {
    }

    /** Las causas raíz se marcan sobre lo que YA existe: por eso van ids y no textos nuevos. */
    public record PedidoCausaRaiz(UUID porqueId, UUID causaIshikawaId, String descripcion) {
    }

    public record PedidoAccion(String descripcion, UUID responsableId, LocalDate fechaLimite, EstadoAccion estado) {
    }

    public record PedidoContramedida(
            String titulo,
            String descripcion,
            Set<UUID> causasVinculadas,
            List<PedidoAccion> acciones) {
    }

    public record PedidoNoConformidad(
            String origen,
            String norma,
            String requisito,
            String correccionInmediata,
            LocalDate correccionFecha,
            long version) {
    }

    public record PedidoVerificacionEficacia(LocalDate fecha, String evidencia, long version) {
    }

    public record PedidoTransicion(EstadoA3 destino, long version) {
    }

    public record PedidoCierre(DecisionCierre decision, String conclusion, long version) {
    }

    /** Envoltorio de las listas que se reemplazan, para poder mandar la versión leída. */
    public record PedidoLista<T>(List<T> items, long version) {
    }

    // ── Salida ──────────────────────────────────────────────────────────────────────────────

    /** Lo que se ve en el listado de A3 de un equipo: lo mínimo para una tarjeta. */
    public record ResumenInforme(
            UUID id,
            String titulo,
            TipoA3 tipo,
            EstadoA3 estado,
            UUID autorId,
            UUID facilitadorId,
            Instant actualizadoEn) {
    }

    /** El A3 completo, para la pantalla del editor. */
    public record RespuestaInforme(
            UUID id,
            UUID equipoId,
            UUID autorId,
            UUID facilitadorId,
            String titulo,
            TipoA3 tipo,
            Rubro rubro,
            EstadoA3 estado,
            String antecedentes,
            String situacionActual,
            String objetivoDescripcion,
            LocalDate objetivoFecha,
            String conclusion,
            DecisionCierre decisionCierre,
            List<MetricaSalida> metricas,
            List<CadenaSalida> cadenasPorques,
            List<CausaIshikawaSalida> causasIshikawa,
            List<CausaRaizSalida> causasRaiz,
            List<ContramedidaSalida> contramedidas,
            NoConformidadSalida noConformidad,
            VerificacionSalida verificacionEficacia,
            /** Sugerencias de lenguaje "sin culpables": avisos, no errores. */
            List<String> advertenciasDeLenguaje,
            /** Qué falta para poder avanzar al estado siguiente (vacío = se puede avanzar). */
            List<String> faltantesParaAvanzar,
            long version,
            Instant creadoEn,
            Instant actualizadoEn,
            Instant cerradoEn) {
    }

    public record MetricaSalida(
            UUID id, String nombre, String unidad, SentidoMetrica sentido,
            BigDecimal lineaBase, BigDecimal valorObjetivo, BigDecimal resultado, Boolean objetivoAlcanzado) {
    }

    public record PorqueSalida(UUID id, int nivel, String texto) {
    }

    public record CadenaSalida(UUID id, int orden, String problemaInicial, List<PorqueSalida> porques) {
    }

    public record CausaIshikawaSalida(UUID id, String categoria, String texto) {
    }

    public record CausaRaizSalida(UUID id, UUID porqueId, UUID causaIshikawaId, String descripcion) {
    }

    public record AccionSalida(
            UUID id, String descripcion, UUID responsableId, LocalDate fechaLimite,
            EstadoAccion estado, Instant completadaEn) {
    }

    public record ContramedidaSalida(
            UUID id, String titulo, String descripcion, Set<UUID> causasVinculadas, List<AccionSalida> acciones) {
    }

    public record NoConformidadSalida(
            String origen, String norma, String requisito, String correccionInmediata, LocalDate correccionFecha) {
    }

    public record VerificacionSalida(UUID verificadaPorId, LocalDate fecha, String evidencia) {
    }

    public record CambioEstadoSalida(
            EstadoA3 estadoAnterior, EstadoA3 estadoNuevo, UUID usuarioId, Instant ocurridoEn) {
    }
}
