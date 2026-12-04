package uy.raiza3.informes.aplicacion;

import java.util.List;
import java.util.UUID;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.AccionSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.CadenaSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.CambioEstadoSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.CausaIshikawaSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.CausaRaizSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.ContramedidaSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.MetricaSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.NoConformidadSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PorqueSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.ResumenInforme;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.VerificacionSalida;
import uy.raiza3.informes.dominio.InformeA3;

/**
 * Traduce el agregado del dominio a los DTO que salen por la API.
 *
 * 📘 ¿Por qué un traductor y no devolver el InformeA3? Porque el modelo de dominio y el JSON
 *    de la API cambian por razones distintas: el dominio cambia cuando cambia una regla del
 *    método A3, y la API cambia cuando el frontend necesita otra forma. Si fueran el mismo
 *    objeto, cada refactor del dominio rompería el frontend, y cada capricho de la pantalla
 *    presionaría al dominio.
 *
 * 💡 Es tedioso y está bien que lo sea: es la frontera, y una frontera explícita es la que
 *    evita que se filtren datos sin querer.
 */
public final class MapeadorInformes {

    private MapeadorInformes() {
    }

    public static ResumenInforme aResumen(InformeA3 i) {
        return new ResumenInforme(i.id(), i.titulo(), i.tipo(), i.estado(),
                i.autorId(), i.facilitadorId(), i.actualizadoEn());
    }

    public static RespuestaInforme aRespuesta(InformeA3 i, UUID usuarioQuePregunta) {
        return new RespuestaInforme(
                i.id(), i.equipoId(), i.autorId(), i.facilitadorId(), i.titulo(), i.tipo(), i.rubro(), i.estado(),
                i.antecedentes(), i.situacionActual(), i.objetivoDescripcion(), i.objetivoFecha(),
                i.conclusion(), i.decisionCierre(),
                i.metricas().stream()
                        .map(m -> new MetricaSalida(m.id(), m.nombre(), m.unidad(), m.sentido(),
                                m.lineaBase(), m.valorObjetivo(), m.resultado(),
                                m.seAlcanzoElObjetivo().orElse(null)))
                        .toList(),
                i.cadenasPorques().stream()
                        .map(c -> new CadenaSalida(c.id(), c.orden(), c.problemaInicial(),
                                c.porques().stream()
                                        .map(p -> new PorqueSalida(p.id(), p.nivel(), p.texto()))
                                        .toList()))
                        .toList(),
                i.causasIshikawa().stream()
                        .map(c -> new CausaIshikawaSalida(c.id(), c.categoria(), c.texto()))
                        .toList(),
                i.causasRaiz().stream()
                        .map(c -> new CausaRaizSalida(c.id(), c.porqueId(), c.causaIshikawaId(), c.descripcion()))
                        .toList(),
                i.contramedidas().stream()
                        .map(c -> new ContramedidaSalida(c.id(), c.titulo(), c.descripcion(), c.causasVinculadas(),
                                c.acciones().stream()
                                        .map(a -> new AccionSalida(a.id(), a.descripcion(), a.responsableId(),
                                                a.fechaLimite(), a.estado(), a.completadaEn()))
                                        .toList()))
                        .toList(),
                i.datosNoConformidad() == null ? null : new NoConformidadSalida(
                        i.datosNoConformidad().origen(), i.datosNoConformidad().norma(),
                        i.datosNoConformidad().requisito(), i.datosNoConformidad().correccionInmediata(),
                        i.datosNoConformidad().correccionFecha()),
                i.verificacionEficacia() == null ? null : new VerificacionSalida(
                        i.verificacionEficacia().verificadaPorId(), i.verificacionEficacia().fecha(),
                        i.verificacionEficacia().evidencia()),
                i.advertenciasDeLenguaje(),
                i.faltantesParaAvanzar(usuarioQuePregunta),
                i.version(), i.creadoEn(), i.actualizadoEn(), i.cerradoEn());
    }

    public static List<CambioEstadoSalida> aHistorial(InformeA3 i) {
        return i.historial().stream()
                .map(h -> new CambioEstadoSalida(h.estadoAnterior(), h.estadoNuevo(), h.usuarioId(), h.ocurridoEn()))
                .toList();
    }
}
