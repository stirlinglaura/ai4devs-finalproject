package uy.raiza3.informes.aplicacion.casosdeuso;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.dominio.excepciones.NoEncontrado;
import uy.raiza3.identidad.ApiIdentidad;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.aplicacion.AccesoAInformes;
import uy.raiza3.informes.aplicacion.MapeadorInformes;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCadenaPorques;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCausaIshikawa;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCausaRaiz;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCierre;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoContramedida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoLista;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoMetrica;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoNoConformidad;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoSecciones;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoVerificacionEficacia;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros;
import uy.raiza3.informes.dominio.AccionPlan;
import uy.raiza3.informes.dominio.CadenaPorques;
import uy.raiza3.informes.dominio.CausaIshikawa;
import uy.raiza3.informes.dominio.CausaRaiz;
import uy.raiza3.informes.dominio.Contramedida;
import uy.raiza3.informes.dominio.DatosNoConformidad;
import uy.raiza3.informes.dominio.EstadoAccion;
import uy.raiza3.informes.dominio.InformeA3;
import uy.raiza3.informes.dominio.Metrica;
import uy.raiza3.informes.dominio.Porque;
import uy.raiza3.informes.dominio.VerificacionEficacia;

/**
 * Los casos de uso de EDICIÓN de un A3 (HU-05 a HU-09, HU-11, HU-17, HU-18).
 *
 * 📘 ¿Por qué once casos de uso en una sola clase, en vez de once clases?
 *    Porque los once hacen literalmente el mismo ritual —cargar, autorizar, verificar versión,
 *    pedirle el cambio al dominio, guardar y publicar— y solo cambia la línea del medio. Once
 *    clases de 20 líneas con 18 iguales esconderían esa única línea que importa.
 *
 *    Lo que NO se puede mezclar es el dominio: cada método le pide al agregado UN cambio con
 *    nombre de negocio, y las reglas siguen estando todas allá.
 *
 * ⚠️ Si alguno de estos métodos empieza a crecer (porque suma pasos propios, o llama a otros
 *    módulos), se saca a su propia clase. La señal es que deje de ser "una línea en el medio".
 */
@Service
public class EditarInforme {

    private final AccesoAInformes acceso;
    private final CatalogoRubros rubros;
    private final ApiIdentidad identidad;
    private final UsuarioActual usuarioActual;

    public EditarInforme(AccesoAInformes acceso, CatalogoRubros rubros,
                         ApiIdentidad identidad, UsuarioActual usuarioActual) {
        this.acceso = acceso;
        this.rubros = rubros;
        this.identidad = identidad;
        this.usuarioActual = usuarioActual;
    }

    /** PATCH /api/informes/{id} — guardado automático de las secciones de texto (HU-05). */
    public RespuestaInforme actualizarSecciones(UUID informeId, PedidoSecciones pedido) {
        return editar(informeId, pedido.version(), informe -> informe.actualizarSecciones(
                pedido.antecedentes(), pedido.situacionActual(),
                pedido.objetivoDescripcion(), pedido.objetivoFecha()));
    }

    /** PUT /api/informes/{id}/metricas (HU-06). */
    public RespuestaInforme reemplazarMetricas(UUID informeId, PedidoLista<PedidoMetrica> pedido) {
        List<Metrica> metricas = pedido.items().stream()
                .map(m -> new Metrica(m.nombre(), m.unidad(), m.sentido(),
                        m.lineaBase(), m.valorObjetivo(), m.resultado()))
                .toList();
        return editar(informeId, pedido.version(), informe -> informe.reemplazarMetricas(metricas));
    }

    /** PUT /api/informes/{id}/cadenas-porques (HU-07). */
    public RespuestaInforme reemplazarCadenasPorques(UUID informeId, PedidoLista<PedidoCadenaPorques> pedido) {
        List<CadenaPorques> cadenas = pedido.items().stream()
                .map(c -> new CadenaPorques(c.orden(), c.problemaInicial(),
                        c.porques().stream().map(p -> new Porque(p.nivel(), p.texto())).toList()))
                .toList();
        return editar(informeId, pedido.version(), informe -> informe.reemplazarCadenasPorques(cadenas));
    }

    /**
     * PUT /api/informes/{id}/causas-ishikawa (HU-08).
     *
     * 💡 Acá se ve cómo colaboran configuración y dominio: el caso de uso busca las categorías
     *    válidas en el .yml del rubro y se las PASA al dominio, que es el que valida. El dominio
     *    no lee archivos (seguiría siendo Java puro) y la configuración no decide reglas.
     */
    public RespuestaInforme reemplazarCausasIshikawa(UUID informeId, PedidoLista<PedidoCausaIshikawa> pedido) {
        UUID usuarioId = usuarioActual.idODenegar();
        InformeA3 informe = acceso.cargarParaEditar(informeId, usuarioId, pedido.version());

        List<String> categoriasValidas = rubros.buscar(informe.rubro())
                .orElseThrow(() -> new NoEncontrado("el preset del rubro " + informe.rubro()))
                .codigosDeCategorias();

        List<CausaIshikawa> causas = pedido.items().stream()
                .map(c -> new CausaIshikawa(c.categoria(), c.texto(), categoriasValidas))
                .toList();

        informe.reemplazarCausasIshikawa(causas);
        acceso.guardarYPublicar(informe);
        return MapeadorInformes.aRespuesta(informe, usuarioId);
    }

    /** PUT /api/informes/{id}/causas-raiz — marcar qué porqués o causas son raíz (HU-07, HU-08). */
    public RespuestaInforme marcarCausasRaiz(UUID informeId, PedidoLista<PedidoCausaRaiz> pedido) {
        List<CausaRaiz> causas = pedido.items().stream()
                .map(c -> new CausaRaiz(c.porqueId(), c.causaIshikawaId(), c.descripcion()))
                .toList();
        return editar(informeId, pedido.version(), informe -> informe.marcarCausasRaiz(causas));
    }

    /** PUT /api/informes/{id}/contramedidas — contramedidas, vínculos y plan (HU-09). */
    public RespuestaInforme reemplazarContramedidas(UUID informeId, PedidoLista<PedidoContramedida> pedido) {
        List<Contramedida> contramedidas = pedido.items().stream()
                .map(c -> new Contramedida(c.titulo(), c.descripcion(), c.causasVinculadas(),
                        c.acciones().stream()
                                .map(a -> new AccionPlan(a.descripcion(), a.responsableId(),
                                        a.fechaLimite(), a.estado()))
                                .toList()))
                .toList();
        return editar(informeId, pedido.version(), informe -> informe.reemplazarContramedidas(contramedidas));
    }

    /** PATCH /api/informes/{id}/acciones/{accionId} (HU-09). */
    public RespuestaInforme cambiarEstadoAccion(UUID informeId, UUID accionId, EstadoAccion estado, long version) {
        return editar(informeId, version, informe -> informe.cambiarEstadoAccion(accionId, estado));
    }

    /**
     * PUT /api/informes/{id}/facilitador (HU-11).
     *
     * 🔒 Dos controles distintos y los dos necesarios: el facilitador tiene que ser miembro del
     *    equipo (lo verifica este caso de uso, porque es el único que puede preguntarle a
     *    identidad) y no puede ser el autor (lo verifica el dominio, porque es una regla del
     *    método A3).
     */
    public RespuestaInforme asignarFacilitador(UUID informeId, UUID facilitadorId, long version) {
        UUID usuarioId = usuarioActual.idODenegar();
        InformeA3 informe = acceso.cargarParaEditar(informeId, usuarioId, version);

        if (!identidad.esMiembro(informe.equipoId(), facilitadorId)) {
            throw new ReglaA3Incumplida("Quien facilita tiene que ser miembro del equipo dueño del A3.");
        }

        informe.asignarFacilitador(facilitadorId);
        acceso.guardarYPublicar(informe);
        return MapeadorInformes.aRespuesta(informe, usuarioId);
    }

    /** PUT /api/informes/{id}/no-conformidad — solo A3 de No conformidad (HU-17). */
    public RespuestaInforme actualizarNoConformidad(UUID informeId, PedidoNoConformidad pedido) {
        DatosNoConformidad datos = new DatosNoConformidad(pedido.origen(), pedido.norma(),
                pedido.requisito(), pedido.correccionInmediata(), pedido.correccionFecha());
        return editar(informeId, pedido.version(), informe -> informe.actualizarNoConformidad(datos));
    }

    /** PUT /api/informes/{id}/verificacion-eficacia — solo No conformidad, en Seguimiento (HU-18). */
    public RespuestaInforme registrarVerificacionEficacia(UUID informeId, PedidoVerificacionEficacia pedido) {
        UUID usuarioId = usuarioActual.idODenegar();
        // Quien verifica es quien hace el pedido: la evidencia queda a su nombre.
        VerificacionEficacia verificacion = new VerificacionEficacia(usuarioId, pedido.fecha(), pedido.evidencia());
        return editar(informeId, pedido.version(), informe -> informe.registrarVerificacionEficacia(verificacion));
    }

    /** Decisión de cierre y conclusión, antes de la transición a CERRADO (HU-10). */
    public RespuestaInforme decidirCierre(UUID informeId, PedidoCierre pedido) {
        return editar(informeId, pedido.version(),
                informe -> informe.decidirCierre(pedido.decision(), pedido.conclusion()));
    }

    /**
     * El ritual compartido. {@code cambio} es la única línea que varía entre un caso y otro.
     *
     * 📘 {@code Consumer<InformeA3>} es "una función que recibe un informe y no devuelve nada":
     *    cada método de arriba le pasa qué cambio pedirle al dominio.
     */
    private RespuestaInforme editar(UUID informeId, long version, java.util.function.Consumer<InformeA3> cambio) {
        UUID usuarioId = usuarioActual.idODenegar();
        InformeA3 informe = acceso.cargarParaEditar(informeId, usuarioId, version);
        cambio.accept(informe);
        acceso.guardarYPublicar(informe);
        return MapeadorInformes.aRespuesta(informe, usuarioId);
    }
}
