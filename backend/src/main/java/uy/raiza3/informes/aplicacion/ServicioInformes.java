package uy.raiza3.informes.aplicacion;

import java.util.UUID;
import org.springframework.stereotype.Service;
import uy.raiza3.informes.ApiInformes;
import uy.raiza3.informes.ContenidoSeccion;
import uy.raiza3.informes.Seccion;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros;
import uy.raiza3.informes.dominio.InformeA3;

/**
 * Implementación de la API pública del módulo informes ({@link ApiInformes}).
 *
 * 📘 Esto es lo que el módulo coach puede ver de informes: dos métodos de LECTURA. El coach
 *    recibe el texto de una sección y nada más, así que no tiene forma de modificar el A3
 *    (ADR-004: el coach solo sugiere). La restricción está en el tipo, no en un acuerdo verbal.
 */
@Service
public class ServicioInformes implements ApiInformes {

    private final AccesoAInformes acceso;
    private final CatalogoRubros rubros;

    public ServicioInformes(AccesoAInformes acceso, CatalogoRubros rubros) {
        this.acceso = acceso;
        this.rubros = rubros;
    }

    @Override
    public ContenidoSeccion leerSeccion(UUID informeId, Seccion seccion, UUID usuarioId) {
        // cargarParaLeer ya verifica que exista y que el usuario sea del equipo.
        InformeA3 informe = acceso.cargarParaLeer(informeId, usuarioId);
        return new ContenidoSeccion(informe.id(), informe.equipoId(), informe.rubro(),
                seccion, informe.textoDeSeccion(seccion));
    }

    @Override
    public String contextoCoachDelRubro(uy.raiza3.compartido.dominio.Rubro rubro) {
        // Si faltara el preset, el coach funciona igual pero sin vocabulario del rubro:
        // perder el contexto es peor que no poder revisar, asi que no se corta el servicio.
        return rubros.buscar(rubro).map(CatalogoRubros.PresetRubro::contextoCoach).orElse("");
    }

    @Override
    public boolean puedeVerlo(UUID informeId, UUID usuarioId) {
        try {
            acceso.cargarParaLeer(informeId, usuarioId);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
