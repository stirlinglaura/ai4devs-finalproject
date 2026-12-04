package uy.raiza3.identidad.infraestructura.persistencia;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioUsuarios;
import uy.raiza3.identidad.dominio.Usuario;

/**
 * Adaptador en memoria del puerto {@link RepositorioUsuarios}.
 *
 * ⚠️ PROVISORIO (entrega 1): los datos se pierden al reiniciar. Alcanza para la demo y los
 *    tests, y permite que la app arranque sin base de datos.
 *
 * 💡 ConcurrentHashMap y no HashMap: un servidor web atiende varios pedidos a la vez y un
 *    HashMap común se corrompe si dos hilos escriben al mismo tiempo.
 */
@Repository
public class RepositorioUsuariosEnMemoria implements RepositorioUsuarios {

    private final Map<UUID, Usuario> porId = new ConcurrentHashMap<>();

    @Override
    public void guardar(Usuario usuario) {
        porId.put(usuario.id(), usuario);
    }

    @Override
    public Optional<Usuario> buscarPorId(UUID id) {
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        // En la versión JPA esto es un WHERE email = ?, con índice único.
        return porId.values().stream().filter(u -> u.email().equals(email)).findFirst();
    }

    @Override
    public boolean existeEmail(String email) {
        return buscarPorEmail(email).isPresent();
    }
}
