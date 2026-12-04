package uy.raiza3.informes.aplicacion.casosdeuso;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.aplicacion.AccesoAInformes;
import uy.raiza3.informes.aplicacion.MapeadorInformes;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.CambioEstadoSalida;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;

/** Caso de uso: ver un A3 completo (HU-05) y su historial de estados (HU-10). */
@Service
public class ObtenerInforme {

    private final AccesoAInformes acceso;
    private final UsuarioActual usuarioActual;

    public ObtenerInforme(AccesoAInformes acceso, UsuarioActual usuarioActual) {
        this.acceso = acceso;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaInforme ejecutar(UUID informeId) {
        UUID usuarioId = usuarioActual.idODenegar();
        return MapeadorInformes.aRespuesta(acceso.cargarParaLeer(informeId, usuarioId), usuarioId);
    }

    public List<CambioEstadoSalida> historial(UUID informeId) {
        UUID usuarioId = usuarioActual.idODenegar();
        return MapeadorInformes.aHistorial(acceso.cargarParaLeer(informeId, usuarioId));
    }
}
