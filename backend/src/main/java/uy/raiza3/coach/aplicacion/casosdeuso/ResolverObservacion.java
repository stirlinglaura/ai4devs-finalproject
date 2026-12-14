package uy.raiza3.coach.aplicacion.casosdeuso;

import java.util.UUID;
import org.springframework.stereotype.Service;
import uy.raiza3.coach.aplicacion.dto.DtosCoach.ObservacionSalida;
import uy.raiza3.coach.aplicacion.puertos.RepositorioRevisiones;
import uy.raiza3.coach.dominio.EstadoObservacion;
import uy.raiza3.coach.dominio.Observacion;
import uy.raiza3.coach.dominio.RevisionCoach;
import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.dominio.excepciones.NoEncontrado;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.ApiInformes;

/**
 * Caso de uso: aceptar o descartar una observación del coach (HU-13).
 *
 * 📘 Acá se ve ADR-004 en acción: aceptar una observación NO modifica el A3. Solo registra que
 *    el equipo está de acuerdo. Los cambios los hace la persona, en la sección, con sus palabras.
 *    Si aceptar aplicara el cambio automáticamente, el coach habría pasado de sugerir a escribir.
 *
 * 💡 Descartar también se registra: saber qué observaciones el equipo rechaza seguido es la
 *    única forma de darse cuenta de que un prompt está mal calibrado.
 */
@Service
public class ResolverObservacion {

    private final RepositorioRevisiones revisiones;
    private final ApiInformes informes;
    private final UsuarioActual usuarioActual;

    public ResolverObservacion(RepositorioRevisiones revisiones, ApiInformes informes,
                               UsuarioActual usuarioActual) {
        this.revisiones = revisiones;
        this.informes = informes;
        this.usuarioActual = usuarioActual;
    }

    public ObservacionSalida ejecutar(UUID observacionId, EstadoObservacion estado) {
        UUID usuarioId = usuarioActual.idODenegar();

        // La observación es una entidad hija: se la alcanza a través de su revisión.
        RevisionCoach revision = revisiones.buscarPorObservacion(observacionId)
                .orElseThrow(() -> new NoEncontrado("la observación", observacionId));

        // 🔒 Autorización por objeto: hay que poder ver el informe al que pertenece.
        if (!informes.puedeVerlo(revision.informeId(), usuarioId)) {
            throw new AccesoDenegado("No tenés acceso a este informe.");
        }

        Observacion observacion = revision.buscarObservacion(observacionId).orElseThrow();
        observacion.resolver(estado, usuarioId);
        revisiones.guardar(revision);

        return new ObservacionSalida(observacion.id(), observacion.tipo(), observacion.severidad(),
                observacion.mensaje(), observacion.pregunta(), observacion.estado(),
                observacion.resueltaPorId(), observacion.resueltaEn());
    }
}
