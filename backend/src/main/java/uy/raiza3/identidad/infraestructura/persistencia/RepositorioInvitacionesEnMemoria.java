package uy.raiza3.identidad.infraestructura.persistencia;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioInvitaciones;
import uy.raiza3.identidad.dominio.Invitacion;

/** Adaptador en memoria del puerto {@link RepositorioInvitaciones}. Provisorio: ver package-info. */
@Repository
public class RepositorioInvitacionesEnMemoria implements RepositorioInvitaciones {

    private final Map<String, Invitacion> porCodigo = new ConcurrentHashMap<>();

    @Override
    public void guardar(Invitacion invitacion) {
        porCodigo.put(invitacion.codigo(), invitacion);
    }

    @Override
    public Optional<Invitacion> buscarPorCodigo(String codigo) {
        return Optional.ofNullable(porCodigo.get(codigo));
    }
}
