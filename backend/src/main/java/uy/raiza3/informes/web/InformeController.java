package uy.raiza3.informes.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.informes.aplicacion.casosdeuso.AvanzarEstado;
import uy.raiza3.informes.aplicacion.casosdeuso.EditarInforme;
import uy.raiza3.informes.aplicacion.casosdeuso.ObtenerInforme;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.CambioEstadoSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCadenaPorques;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCausaIshikawa;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCausaRaiz;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCierre;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoContramedida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoLista;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoMetrica;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoNoConformidad;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoSecciones;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoTransicion;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoVerificacionEficacia;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.EstadoAccion;

/**
 * Todo lo que se hace sobre UN A3 ya creado: /api/informes/{id} y sus sub-recursos.
 *
 * 📘 UN DETALLE QUE RECORRE TODOS LOS MÉTODOS DE ESCRITURA: cada cuerpo lleva la
 *    {@code version} que el cliente leyó. Si entre que la leyó y la mandó alguien más guardó,
 *    el dominio tira ConflictoDeVersion y la API responde 409. Se llama "bloqueo optimista":
 *    no se bloquea nada por adelantado (sería lento y molesto), se detecta el choque al
 *    guardar. En una pantalla que se guarda sola y donde dos personas del equipo pueden estar
 *    editando el mismo A3, sin esto se pierde trabajo en silencio.
 *
 * 💡 Cada método devuelve el A3 COMPLETO y no solo lo que cambió. Es más payload, pero el
 *    frontend se queda siempre con el estado real, incluidos la versión nueva y la lista
 *    actualizada de faltantes para avanzar.
 */
@RestController
@RequestMapping("/api/informes/{id}")
public class InformeController {

    private final ObtenerInforme obtenerInforme;
    private final EditarInforme editarInforme;
    private final AvanzarEstado avanzarEstado;

    public InformeController(ObtenerInforme obtenerInforme, EditarInforme editarInforme,
                             AvanzarEstado avanzarEstado) {
        this.obtenerInforme = obtenerInforme;
        this.editarInforme = editarInforme;
        this.avanzarEstado = avanzarEstado;
    }

    // ── Lectura ─────────────────────────────────────────────────────────────────────────────

    /** GET /api/informes/{id} — HU-05. */
    @GetMapping
    public RespuestaInforme obtener(@PathVariable UUID id) {
        return obtenerInforme.ejecutar(id);
    }

    /** GET /api/informes/{id}/historial — quién movió el A3, cuándo y de qué estado a cuál (HU-10). */
    @GetMapping("/historial")
    public List<CambioEstadoSalida> historial(@PathVariable UUID id) {
        return obtenerInforme.historial(id);
    }

    // ── Edición de contenido ────────────────────────────────────────────────────────────────

    /** PATCH /api/informes/{id} — guardado automático de las secciones de texto (HU-05). */
    @PatchMapping
    public RespuestaInforme actualizarSecciones(@PathVariable UUID id, @RequestBody PedidoSecciones cuerpo) {
        return editarInforme.actualizarSecciones(id, cuerpo);
    }

    /** PUT /api/informes/{id}/metricas — HU-06. */
    @PutMapping("/metricas")
    public RespuestaInforme metricas(@PathVariable UUID id, @RequestBody PedidoLista<PedidoMetrica> cuerpo) {
        return editarInforme.reemplazarMetricas(id, cuerpo);
    }

    /** PUT /api/informes/{id}/cadenas-porques — HU-07. */
    @PutMapping("/cadenas-porques")
    public RespuestaInforme cadenasPorques(@PathVariable UUID id,
                                           @RequestBody PedidoLista<PedidoCadenaPorques> cuerpo) {
        return editarInforme.reemplazarCadenasPorques(id, cuerpo);
    }

    /** PUT /api/informes/{id}/causas-ishikawa — HU-08. */
    @PutMapping("/causas-ishikawa")
    public RespuestaInforme causasIshikawa(@PathVariable UUID id,
                                           @RequestBody PedidoLista<PedidoCausaIshikawa> cuerpo) {
        return editarInforme.reemplazarCausasIshikawa(id, cuerpo);
    }

    /** PUT /api/informes/{id}/causas-raiz — marcar qué porqués o causas son raíz (HU-07, HU-08). */
    @PutMapping("/causas-raiz")
    public RespuestaInforme causasRaiz(@PathVariable UUID id, @RequestBody PedidoLista<PedidoCausaRaiz> cuerpo) {
        return editarInforme.marcarCausasRaiz(id, cuerpo);
    }

    /** PUT /api/informes/{id}/contramedidas — contramedidas, vínculos y plan (HU-09). */
    @PutMapping("/contramedidas")
    public RespuestaInforme contramedidas(@PathVariable UUID id,
                                          @RequestBody PedidoLista<PedidoContramedida> cuerpo) {
        return editarInforme.reemplazarContramedidas(id, cuerpo);
    }

    /** PATCH /api/informes/{id}/acciones/{accionId} — mover una acción del plan (HU-09). */
    @PatchMapping("/acciones/{accionId}")
    public RespuestaInforme accion(@PathVariable UUID id, @PathVariable UUID accionId,
                                   @Valid @RequestBody CuerpoEstadoAccion cuerpo) {
        return editarInforme.cambiarEstadoAccion(id, accionId, cuerpo.estado(), cuerpo.version());
    }

    /** PUT /api/informes/{id}/facilitador — HU-11. */
    @PutMapping("/facilitador")
    public RespuestaInforme facilitador(@PathVariable UUID id, @Valid @RequestBody CuerpoFacilitador cuerpo) {
        return editarInforme.asignarFacilitador(id, cuerpo.facilitadorId(), cuerpo.version());
    }

    /** PUT /api/informes/{id}/no-conformidad — solo A3 de No conformidad (HU-17). */
    @PutMapping("/no-conformidad")
    public RespuestaInforme noConformidad(@PathVariable UUID id, @RequestBody PedidoNoConformidad cuerpo) {
        return editarInforme.actualizarNoConformidad(id, cuerpo);
    }

    /** PUT /api/informes/{id}/verificacion-eficacia — solo No conformidad, en Seguimiento (HU-18). */
    @PutMapping("/verificacion-eficacia")
    public RespuestaInforme verificacionEficacia(@PathVariable UUID id,
                                                 @RequestBody PedidoVerificacionEficacia cuerpo) {
        return editarInforme.registrarVerificacionEficacia(id, cuerpo);
    }

    /** PUT /api/informes/{id}/cierre — decisión y conclusión, antes de cerrar (HU-10). */
    @PutMapping("/cierre")
    public RespuestaInforme cierre(@PathVariable UUID id, @RequestBody PedidoCierre cuerpo) {
        return editarInforme.decidirCierre(id, cuerpo);
    }

    // ── Transición de estado ────────────────────────────────────────────────────────────────

    /**
     * POST /api/informes/{id}/transiciones — avanzar al siguiente estado PDCA (HU-10, HU-11).
     *
     * 📘 ¿Por qué POST a "transiciones" y no PATCH del campo estado? Porque avanzar no es
     *    escribir un campo: es un acto con reglas, que puede fallar con una lista de faltantes
     *    y que queda registrado en el historial. Modelarlo como un recurso propio deja eso a la
     *    vista en la propia API.
     *
     * Si falta algo, la respuesta es 422 con TODOS los faltantes en el campo {@code faltantes}.
     */
    @PostMapping("/transiciones")
    public RespuestaInforme avanzar(@PathVariable UUID id, @Valid @RequestBody CuerpoTransicion cuerpo) {
        return avanzarEstado.ejecutar(id, new PedidoTransicion(cuerpo.destino(), cuerpo.version()));
    }

    // ── Cuerpos de entrada (con la validación de forma) ──────────────────────────────────────

    public record CuerpoTransicion(
            @NotNull(message = "Indicá a qué estado querés avanzar.") EstadoA3 destino,
            long version) {
    }

    public record CuerpoEstadoAccion(
            @NotNull(message = "Indicá el estado nuevo de la acción.") EstadoAccion estado,
            long version) {
    }

    public record CuerpoFacilitador(
            @NotNull(message = "Indicá quién va a facilitar el A3.") UUID facilitadorId,
            long version) {
    }
}
