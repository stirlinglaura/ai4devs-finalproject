package uy.raiza3.identidad.aplicacion.puertos;

import java.util.Optional;
import uy.raiza3.identidad.dominio.Invitacion;

/** Puerto de salida: invitaciones por código. */
public interface RepositorioInvitaciones {

    void guardar(Invitacion invitacion);

    Optional<Invitacion> buscarPorCodigo(String codigo);
}
