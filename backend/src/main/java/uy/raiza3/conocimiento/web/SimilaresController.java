package uy.raiza3.conocimiento.web;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/informes/{id}/similares — A3 parecidos del mismo equipo (HU-16, P3).
 *
 * ⏳ ENTREGA 3 (P3): devuelve una lista vacía. El endpoint existe para que el frontend pueda
 *    mostrar el panel (vacío) y para fijar el contrato desde ahora.
 */
@RestController
@RequestMapping("/api/informes/{informeId}/similares")
public class SimilaresController {

    @GetMapping
    public List<UUID> similares(@PathVariable UUID informeId) {
        // TODO entrega 3 (P3): caso de uso BuscarSimilares, filtrando SIEMPRE por equipo.
        return List.of();
    }
}
