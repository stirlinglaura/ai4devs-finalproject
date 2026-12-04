package uy.raiza3.informes.web;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros;

/**
 * GET /api/plantillas?rubro= — las plantillas de ejemplo, las del rubro primero (HU-04).
 *
 * ⏳ ENTREGA 2: hoy devuelve solo los CÓDIGOS de plantilla que declara cada .yml de rubro.
 *    El contenido de cada plantilla (las secciones ya escritas de un A3 de ejemplo) va en
 *    resources/seed/ y necesita su propio caso de uso para instanciarlo. El endpoint existe
 *    ya para que el frontend pueda armar la pantalla de "crear A3 desde plantilla".
 */
@RestController
@RequestMapping("/api/plantillas")
public class PlantillaController {

    private final CatalogoRubros rubros;

    public PlantillaController(CatalogoRubros rubros) {
        this.rubros = rubros;
    }

    @GetMapping
    public List<String> listar(@RequestParam(required = false) Rubro rubro) {
        if (rubro != null) {
            // Primero las del rubro pedido, después el resto: la lista se usa en un selector.
            List<String> delRubro = rubros.buscar(rubro)
                    .map(CatalogoRubros.PresetRubro::plantillasSugeridas)
                    .orElse(List.of());
            List<String> otras = rubros.todos().stream()
                    .filter(p -> p.codigo() != rubro)
                    .flatMap(p -> p.plantillasSugeridas().stream())
                    .toList();
            return java.util.stream.Stream.concat(delRubro.stream(), otras.stream()).distinct().toList();
        }
        return rubros.todos().stream()
                .flatMap(p -> p.plantillasSugeridas().stream())
                .distinct()
                .toList();
    }
}
