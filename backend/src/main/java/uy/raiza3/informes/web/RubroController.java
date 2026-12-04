package uy.raiza3.informes.web;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros.PresetRubro;

/**
 * GET /api/rubros — los presets con sus categorías de Ishikawa y plantillas (HU-02, HU-08).
 *
 * 💡 El frontend necesita estos datos para armar el diagrama de Ishikawa con las categorías
 *    del rubro correcto. Vienen de los .yml, así que agregar un rubro los hace aparecer solos.
 */
@RestController
@RequestMapping("/api/rubros")
public class RubroController {

    private final CatalogoRubros rubros;

    public RubroController(CatalogoRubros rubros) {
        this.rubros = rubros;
    }

    @GetMapping
    public List<PresetRubro> listar() {
        return rubros.todos();
    }
}
