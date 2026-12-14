package uy.raiza3.informes.aplicacion.casosdeuso;

import java.util.UUID;
import org.springframework.stereotype.Service;

import uy.raiza3.compartido.dominio.excepciones.AccesoDenegado;
import uy.raiza3.compartido.dominio.excepciones.NoEncontrado;
import uy.raiza3.identidad.ApiIdentidad;
import uy.raiza3.identidad.DatosEquipo;
import uy.raiza3.compartido.seguridad.UsuarioActual;
import uy.raiza3.informes.aplicacion.MapeadorInformes;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCrearInforme;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;
import uy.raiza3.informes.aplicacion.puertos.PublicadorEventos;
import uy.raiza3.informes.aplicacion.puertos.RepositorioInformes;
import uy.raiza3.informes.dominio.InformeA3;
import uy.raiza3.informes.dominio.eventos.InformeGuardado;

/**
 * Caso de uso: crear un A3 de Mejora o de No conformidad (HU-04, HU-17).
 *
 * 💡 El RUBRO se copia del equipo al informe acá, en el momento de crear. Es la única vez que
 *    se lee el rubro del equipo: después, el A3 tiene el suyo y es inmutable. Así, si el equipo
 *    cambia de rubro, los A3 viejos siguen contando su historia con el vocabulario con el que
 *    se escribieron.
 */
@Service
public class CrearInforme {

    private final RepositorioInformes informes;
    private final ApiIdentidad identidad;
    private final PublicadorEventos eventos;
    private final UsuarioActual usuarioActual;

    public CrearInforme(RepositorioInformes informes, ApiIdentidad identidad,
                        PublicadorEventos eventos, UsuarioActual usuarioActual) {
        this.informes = informes;
        this.identidad = identidad;
        this.eventos = eventos;
        this.usuarioActual = usuarioActual;
    }

    public RespuestaInforme ejecutar(UUID equipoId, PedidoCrearInforme pedido) {
        UUID autorId = usuarioActual.idODenegar();

        // 🔒 Autorización por objeto: solo se crean A3 en equipos de los que sos miembro.
        if (!identidad.esMiembro(equipoId, autorId)) {
            throw new AccesoDenegado("No sos miembro de este equipo.");
        }
        DatosEquipo equipo = identidad.buscarEquipo(equipoId)
                .orElseThrow(() -> new NoEncontrado("el equipo", equipoId));

        InformeA3 informe = InformeA3.crear(
                equipoId, autorId, pedido.titulo(), pedido.tipo(), equipo.rubro(), pedido.plantillaOrigen());

        informes.guardar(informe);
        eventos.publicar(new InformeGuardado(informe.id(), equipoId));

        return MapeadorInformes.aRespuesta(informe, autorId);
    }
}
