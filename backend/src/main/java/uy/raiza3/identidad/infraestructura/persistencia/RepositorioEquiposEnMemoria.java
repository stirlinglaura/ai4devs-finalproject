package uy.raiza3.identidad.infraestructura.persistencia;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.identidad.dominio.Equipo;
import uy.raiza3.identidad.dominio.Membresia;

/** Adaptador en memoria del puerto {@link RepositorioEquipos}. Provisorio: ver package-info. */
@Repository
public class RepositorioEquiposEnMemoria implements RepositorioEquipos {

    private final Map<UUID, Equipo> equipos = new ConcurrentHashMap<>();
    private final Map<UUID, Membresia> membresias = new ConcurrentHashMap<>();

    @Override
    public void guardar(Equipo equipo) {
        equipos.put(equipo.id(), equipo);
    }

    @Override
    public Optional<Equipo> buscarPorId(UUID id) {
        return Optional.ofNullable(equipos.get(id));
    }

    @Override
    public void guardarMembresia(Membresia membresia) {
        membresias.put(membresia.id(), membresia);
    }

    @Override
    public Optional<Membresia> buscarMembresia(UUID equipoId, UUID usuarioId) {
        return membresias.values().stream()
                .filter(m -> m.equipoId().equals(equipoId) && m.usuarioId().equals(usuarioId))
                .findFirst();
    }

    @Override
    public List<Equipo> listarDeUsuario(UUID usuarioId) {
        return membresias.values().stream()
                .filter(m -> m.usuarioId().equals(usuarioId))
                .map(m -> equipos.get(m.equipoId()))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Override
    public List<Membresia> listarMembresias(UUID equipoId) {
        return membresias.values().stream().filter(m -> m.equipoId().equals(equipoId)).toList();
    }
}
