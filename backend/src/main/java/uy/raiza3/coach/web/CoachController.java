package uy.raiza3.coach.web;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.coach.aplicacion.casosdeuso.RevisarSeccion;
import uy.raiza3.coach.aplicacion.dto.DtosCoach.RespuestaRevision;
import uy.raiza3.informes.Seccion;

/**
 * POST /api/informes/{id}/secciones/{seccion}/revisiones — pedir una revisión al coach (HU-12).
 *
 * 📘 Es un POST y crea un RECURSO (una revisión), no un "endpoint de acción". Por eso devuelve
 *    201 Created: la revisión queda guardada, con sus observaciones, su versión de prompt y sus
 *    metadatos, y se puede volver a consultar. Pensarlo como recurso es lo que hace que quede
 *    traza de cada vez que se usó la IA, en vez de respuestas que se muestran y se pierden.
 *
 * ⚠️ Puede responder 429 si el equipo agotó su cupo diario, y 422 si el coach no logró producir
 *    una revisión válida después del reintento.
 */
@RestController
@RequestMapping("/api/informes/{informeId}/secciones/{seccion}/revisiones")
public class CoachController {

    private final RevisarSeccion revisarSeccion;

    public CoachController(RevisarSeccion revisarSeccion) {
        this.revisarSeccion = revisarSeccion;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaRevision revisar(@PathVariable UUID informeId, @PathVariable Seccion seccion) {
        return revisarSeccion.ejecutar(informeId, seccion);
    }
}
