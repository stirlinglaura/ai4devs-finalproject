package uy.raiza3.coach.infraestructura.persistencia;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
import uy.raiza3.coach.aplicacion.puertos.RepositorioRevisiones;
import uy.raiza3.coach.dominio.RevisionCoach;
import uy.raiza3.informes.Seccion;

/**
 * Adaptador en memoria del puerto {@link RepositorioRevisiones}.
 *
 * ⚠️ PROVISORIO (entrega 1): ver informes/infraestructura/persistencia para el plan de la
 *    entrega 2. El esquema de revision_coach y observacion ya está en la migración V1.
 */
@Repository
public class RepositorioRevisionesEnMemoria implements RepositorioRevisiones {

    private final Map<UUID, RevisionCoach> porId = new ConcurrentHashMap<>();

    @Override
    public void guardar(RevisionCoach revision) {
        revision.incrementarVersion();
        porId.put(revision.id(), revision);
    }

    @Override
    public Optional<RevisionCoach> buscarPorId(UUID id) {
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public Optional<RevisionCoach> buscarPorContenido(UUID informeId, Seccion seccion, String hashContenido) {
        return porId.values().stream()
                .filter(r -> r.informeId().equals(informeId)
                        && r.seccion() == seccion
                        && r.hashContenido().equals(hashContenido))
                // Si hubiera varias con el mismo contenido, la más reciente.
                .max(Comparator.comparing(RevisionCoach::creadaEn));
    }

    @Override
    public List<RevisionCoach> listarDeInforme(UUID informeId) {
        return porId.values().stream()
                .filter(r -> r.informeId().equals(informeId))
                .sorted(Comparator.comparing(RevisionCoach::creadaEn).reversed())
                .toList();
    }

    @Override
    public Optional<RevisionCoach> buscarPorObservacion(UUID observacionId) {
        return porId.values().stream()
                .filter(r -> r.buscarObservacion(observacionId).isPresent())
                .findFirst();
    }

    @Override
    public int contarDesde(UUID equipoId, Instant desde) {
        // ⚠️ La revisión no guarda el equipo (lo tiene el informe), así que en memoria no se
        //    puede contar por equipo sin preguntarle a informes. Hoy el cupo lo lleva
        //    LimitadorUsoEnMemoria; en la entrega 2 esto es un COUNT con JOIN a informe_a3.
        return 0;
    }
}
