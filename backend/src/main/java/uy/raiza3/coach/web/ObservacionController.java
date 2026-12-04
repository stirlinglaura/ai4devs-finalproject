package uy.raiza3.coach.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.coach.aplicacion.casosdeuso.ResolverObservacion;
import uy.raiza3.coach.aplicacion.dto.DtosCoach.ObservacionSalida;
import uy.raiza3.coach.dominio.EstadoObservacion;

/**
 * PATCH /api/observaciones/{id} — aceptar o descartar una observación (HU-13).
 *
 * 💡 Aceptar NO modifica el A3 (ADR-004): solo registra que el equipo está de acuerdo. El cambio
 *    lo escribe la persona, en la sección, con sus palabras.
 */
@RestController
@RequestMapping("/api/observaciones")
public class ObservacionController {

    private final ResolverObservacion resolverObservacion;

    public ObservacionController(ResolverObservacion resolverObservacion) {
        this.resolverObservacion = resolverObservacion;
    }

    public record CuerpoResolver(
            @NotNull(message = "Indicá si la aceptás o la descartás.") EstadoObservacion estado) {
    }

    @PatchMapping("/{observacionId}")
    public ObservacionSalida resolver(@PathVariable UUID observacionId, @Valid @RequestBody CuerpoResolver cuerpo) {
        return resolverObservacion.ejecutar(observacionId, cuerpo.estado());
    }
}
