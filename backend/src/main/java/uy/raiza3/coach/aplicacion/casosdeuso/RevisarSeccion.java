package uy.raiza3.coach.aplicacion.casosdeuso;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uy.raiza3.coach.aplicacion.dto.DtosCoach.ObservacionSalida;
import uy.raiza3.coach.aplicacion.dto.DtosCoach.RespuestaRevision;
import uy.raiza3.coach.aplicacion.puertos.EnmascaradorDatos;
import uy.raiza3.coach.aplicacion.puertos.LimitadorUso;
import uy.raiza3.coach.aplicacion.puertos.PlantillasPrompt;
import uy.raiza3.coach.aplicacion.puertos.ProveedorLlm;
import uy.raiza3.coach.aplicacion.puertos.RepositorioRevisiones;
import uy.raiza3.coach.aplicacion.puertos.ValidadorObservaciones;
import uy.raiza3.coach.dominio.Observacion;
import uy.raiza3.coach.dominio.PromptCoach;
import uy.raiza3.coach.dominio.RevisionCoach;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.ApiInformes;
import uy.raiza3.informes.ContenidoSeccion;
import uy.raiza3.informes.Seccion;

/**
 * Caso de uso: pedirle al coach una revisión de una sección (HU-12).
 *
 * 📘 ES EL CASO DE USO MÁS COMPLEJO DEL SISTEMA, y vale leerlo como ejemplo de qué hace un
 *    caso de uso: ORQUESTA ocho pasos usando puertos, y no decide ninguna regla por sí mismo.
 *
 *    1. 🔒 pedirle el contenido a informes (que de paso verifica el permiso);
 *    2. ¿la sección es revisable? (solo tres lo son);
 *    3. ¿el equipo tiene cupo? (si no, 429);
 *    4. ¿ya existe una revisión para este mismo contenido? (caché por hash → no se paga de nuevo);
 *    5. 🔒 enmascarar los datos personales ANTES de que el texto salga de la organización;
 *    6. armar el prompt en el orden fijo (método → rubro → contenido como datos);
 *    7. llamar al modelo y VALIDAR el JSON contra el esquema, con un reintento;
 *    8. guardar la revisión con sus metadatos y registrar el uso.
 *
 * 💡 Cada uno de esos pasos está detrás de un puerto, así que este caso de uso se testea
 *    entero sin red, sin base y sin costo. El set de evaluación del coach
 *    (test/coach/evaluacion) usa exactamente este camino.
 */
@Service
public class RevisarSeccion {

    private final ApiInformes informes;
    private final RepositorioRevisiones revisiones;
    private final ProveedorLlm llm;
    private final PlantillasPrompt plantillas;
    private final EnmascaradorDatos enmascarador;
    private final ValidadorObservaciones validador;
    private final LimitadorUso limitador;
    private final UsuarioActual usuarioActual;

    public RevisarSeccion(ApiInformes informes, RepositorioRevisiones revisiones, ProveedorLlm llm,
                          PlantillasPrompt plantillas, EnmascaradorDatos enmascarador,
                          ValidadorObservaciones validador, LimitadorUso limitador,
                          UsuarioActual usuarioActual) {
        this.informes = informes;
        this.revisiones = revisiones;
        this.llm = llm;
        this.plantillas = plantillas;
        this.enmascarador = enmascarador;
        this.validador = validador;
        this.limitador = limitador;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaRevision ejecutar(UUID informeId, Seccion seccion) {
        UUID usuarioId = usuarioActual.idODenegar();

        // 2. Solo tres secciones se revisan: donde el error de método es más caro.
        if (!seccion.esRevisablePorElCoach()) {
            throw new ReglaA3Incumplida("El coach revisa Situación actual, Objetivo y Causa raíz. "
                    + "La sección " + seccion + " se completa sin su ayuda.");
        }

        // 1. 🔒 informes verifica que el informe exista y que el usuario sea del equipo.
        ContenidoSeccion contenido = informes.leerSeccion(informeId, seccion, usuarioId);

        if (contenido.texto() == null || contenido.texto().isBlank()) {
            throw new ReglaA3Incumplida("Escribí algo en la sección antes de pedirle una revisión al coach.");
        }

        // 4. Caché por contenido: si la sección no cambió, no se vuelve a pagar la llamada.
        String hash = RevisionCoach.hashDe(contenido.texto());
        Optional<RevisionCoach> yaRevisada = revisiones.buscarPorContenido(informeId, seccion, hash);
        if (yaRevisada.isPresent()) {
            return aRespuesta(yaRevisada.get(), true, contenido.equipoId());
        }

        // 3. El cupo se controla DESPUÉS del caché: devolver algo ya calculado no cuesta nada,
        //    así que no tiene sentido negarlo por límite de uso.
        if (!limitador.puedeRevisar(contenido.equipoId())) {
            throw new uy.raiza3.compartido.dominio.excepciones.LimiteDeUsoExcedido(
                    "Tu equipo agotó las revisiones del coach por hoy. Mañana se renuevan.", 3600);
        }

        // 5 y 6. Enmascarar y armar el prompt en el orden fijo.
        var plantilla = plantillas.vigentePara(seccion);
        PromptCoach prompt = new PromptCoach(
                plantilla.version(),
                plantilla.instruccionesDelMetodo(),
                informes.contextoCoachDelRubro(contenido.rubro()),
                enmascarador.enmascarar(contenido.texto()));

        // 7. Llamar y validar, con UN reintento (ADR-005).
        var resultado = llamarYValidar(prompt);

        // 8. Guardar con sus metadatos y registrar el uso.
        RevisionCoach revision = new RevisionCoach(informeId, seccion, hash, plantilla.version(),
                resultado.respuesta().modelo(), resultado.respuesta().tokensEntrada(),
                resultado.respuesta().tokensSalida(), resultado.respuesta().latenciaMs(),
                usuarioId, resultado.observaciones());

        revisiones.guardar(revision);
        limitador.registrarUso(contenido.equipoId());

        return aRespuesta(revision, false, contenido.equipoId());
    }

    /**
     * Llama al modelo y valida el JSON. Si no cumple el esquema, reintenta UNA vez.
     *
     * 💡 ¿Por qué un solo reintento y no tres? Porque si el modelo devolvió basura dos veces
     *    seguidas, el problema casi nunca es la suerte: es el prompt o el modelo. Reintentar
     *    más solo multiplica el costo y la espera. Mejor avisar y que la persona siga trabajando.
     */
    private ResultadoLlm llamarYValidar(PromptCoach prompt) {
        for (int intento = 1; intento <= 2; intento++) {
            var respuesta = llm.completar(prompt);
            Optional<List<Observacion>> observaciones = validador.validarYConvertir(respuesta.json());
            if (observaciones.isPresent()) {
                return new ResultadoLlm(respuesta, observaciones.get());
            }
            // TODO entrega 2: loggear el JSON rechazado (enmascarado) para poder mejorar el prompt.
        }
        throw new ReglaA3Incumplida("El coach no pudo generar una revisión válida en este momento. "
                + "Seguí trabajando en el A3 y volvé a intentar más tarde.");
    }

    private record ResultadoLlm(ProveedorLlm.RespuestaLlm respuesta, List<Observacion> observaciones) {
    }

    private RespuestaRevision aRespuesta(RevisionCoach r, boolean desdeCache, UUID equipoId) {
        return new RespuestaRevision(r.id(), r.informeId(), r.seccion(),
                r.observaciones().stream()
                        .map(o -> new ObservacionSalida(o.id(), o.tipo(), o.severidad(), o.mensaje(),
                                o.pregunta(), o.estado(), o.resueltaPorId(), o.resueltaEn()))
                        .toList(),
                r.versionPrompt(), r.modelo(), desdeCache,
                limitador.revisionesRestantes(equipoId), r.creadaEn());
    }
}
