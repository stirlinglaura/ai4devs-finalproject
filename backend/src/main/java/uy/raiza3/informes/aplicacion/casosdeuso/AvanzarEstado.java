package uy.raiza3.informes.aplicacion.casosdeuso;

import java.util.UUID;
import org.springframework.stereotype.Service;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.aplicacion.AccesoAInformes;
import uy.raiza3.informes.aplicacion.MapeadorInformes;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoTransicion;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;
import uy.raiza3.informes.dominio.InformeA3;

/**
 * Caso de uso: avanzar el A3 al siguiente estado PDCA (HU-10, HU-11).
 *
 * 📘 Mirá lo CORTO que es, y que es a propósito: el caso de uso no sabe ninguna regla del
 *    método A3. Carga, autoriza, le pide al dominio que avance, guarda. Toda la decisión
 *    —¿hay causa raíz?, ¿alguna contramedida quedó huérfana?, ¿quién puede cerrar?— vive en
 *    {@code InformeA3.avanzarA}.
 *
 *    Esa es la prueba de que la arquitectura está bien puesta: si las reglas estuvieran acá,
 *    habría que levantar Spring para testearlas, y se podrían esquivar llamando al dominio
 *    desde otro lado.
 */
@Service
public class AvanzarEstado {

    private final AccesoAInformes acceso;
    private final UsuarioActual usuarioActual;

    public AvanzarEstado(AccesoAInformes acceso, UsuarioActual usuarioActual) {
        this.acceso = acceso;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaInforme ejecutar(UUID informeId, PedidoTransicion pedido) {
        UUID usuarioId = usuarioActual.idODenegar();

        InformeA3 informe = acceso.cargarParaEditar(informeId, usuarioId, pedido.version());
        informe.avanzarA(pedido.destino(), usuarioId);
        acceso.guardarYPublicar(informe);

        return MapeadorInformes.aRespuesta(informe, usuarioId);
    }
}
