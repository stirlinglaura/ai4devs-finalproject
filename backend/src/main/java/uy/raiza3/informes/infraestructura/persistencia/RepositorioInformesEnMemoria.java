package uy.raiza3.informes.infraestructura.persistencia;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
import uy.raiza3.informes.aplicacion.puertos.RepositorioInformes;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.InformeA3;
import uy.raiza3.informes.dominio.TipoA3;

/**
 * Adaptador en memoria del puerto {@link RepositorioInformes}.
 *
 * ⚠️ PROVISORIO (entrega 1): los datos se pierden al reiniciar. Permite que la app arranque y
 *    se pueda demostrar sin base de datos.
 *
 * ⏳ ENTREGA 2: en esta misma carpeta van los @Entity de JPA (InformeA3Jpa, MetricaJpa, ...),
 *    sus mapeadores hacia el dominio y un RepositorioInformesJpa que implemente este mismo
 *    puerto. El esquema ya está escrito en resources/db/migration/V1__esquema_inicial.sql.
 *    Cuando eso exista, se borra esta clase y NO cambia nada más: ni el dominio, ni los casos
 *    de uso, ni los controladores. Ese es el punto de la arquitectura hexagonal.
 */
@Repository
public class RepositorioInformesEnMemoria implements RepositorioInformes {

    private final Map<UUID, InformeA3> porId = new ConcurrentHashMap<>();

    @Override
    public void guardar(InformeA3 informe) {
        // La versión sube en cada guardado: es lo que hace funcionar el bloqueo optimista.
        // Con JPA esto lo hace @Version solo; acá hay que hacerlo a mano.
        informe.incrementarVersion();
        porId.put(informe.id(), informe);
    }

    @Override
    public Optional<InformeA3> buscarPorId(UUID id) {
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public List<InformeA3> listarDeEquipo(UUID equipoId, EstadoA3 estado, TipoA3 tipo) {
        // 🔒 El filtro por equipo va PRIMERO y no es opcional. En la versión SQL es un
        //    WHERE equipo_id = ? y nunca un filtro aplicado después, en memoria.
        return porId.values().stream()
                .filter(i -> i.perteneceAlEquipo(equipoId))
                .filter(i -> estado == null || i.estado() == estado)
                .filter(i -> tipo == null || i.tipo() == tipo)
                .sorted(Comparator.comparing(InformeA3::actualizadoEn).reversed())
                .toList();
    }
}
