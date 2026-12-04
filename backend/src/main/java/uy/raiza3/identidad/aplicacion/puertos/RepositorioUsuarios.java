package uy.raiza3.identidad.aplicacion.puertos;

import java.util.Optional;
import java.util.UUID;
import uy.raiza3.identidad.dominio.Usuario;

/** Puerto de salida: guardar y recuperar usuarios. */
public interface RepositorioUsuarios {

    void guardar(Usuario usuario);

    Optional<Usuario> buscarPorId(UUID id);

    /** El email ya viene normalizado a minúsculas por el dominio. */
    Optional<Usuario> buscarPorEmail(String email);

    boolean existeEmail(String email);
}
