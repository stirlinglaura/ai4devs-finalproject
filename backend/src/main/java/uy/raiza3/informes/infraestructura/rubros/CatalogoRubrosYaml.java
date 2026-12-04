package uy.raiza3.informes.infraestructura.rubros;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros;

/**
 * Adaptador del puerto {@link CatalogoRubros}: lee los presets de los .yml de
 * {@code resources/rubros/}.
 *
 * 📘 ADR-010: LOS RUBROS SON DATOS, NO CÓDIGO. Agregar un rubro es agregar un archivo .yml
 *    (más su valor en el enum Rubro y el CHECK de la migración). No hay que programar
 *    categorías, ni plantillas, ni el contexto del coach.
 *
 *    ¿Por qué así y no en tablas editables por pantalla? Porque en archivos los presets se
 *    versionan con el código, se revisan en un PR y no hace falta construir una pantalla de
 *    administración que, en un MVP, usaría una sola persona dos veces.
 *
 * 💡 Se cargan UNA vez, al arrancar, y quedan en memoria: son datos chicos que no cambian
 *    mientras la app corre. Si falta un archivo, la app no arranca, y eso es lo correcto:
 *    es mejor fallar al inicio que descubrirlo cuando alguien intenta crear un A3.
 */
@Component
public class CatalogoRubrosYaml implements CatalogoRubros {

    private static final String PATRON = "classpath:rubros/*.yml";

    private final Map<Rubro, PresetRubro> presets = new EnumMap<>(Rubro.class);

    public CatalogoRubrosYaml() throws IOException {
        var resolutor = new PathMatchingResourcePatternResolver();
        for (Resource recurso : resolutor.getResources(PATRON)) {
            PresetRubro preset = leer(recurso);
            presets.put(preset.codigo(), preset);
        }
        // Todo rubro del enum necesita su archivo: si no, crear un A3 de ese rubro fallaría.
        for (Rubro rubro : Rubro.values()) {
            if (!presets.containsKey(rubro)) {
                throw new IllegalStateException("Falta el preset de " + rubro
                        + ": agregá resources/rubros/" + rubro.name().toLowerCase().replace('_', '-') + ".yml");
            }
        }
    }

    @SuppressWarnings("unchecked")
    private PresetRubro leer(Resource recurso) throws IOException {
        try (InputStream entrada = recurso.getInputStream()) {
            Map<String, Object> datos = new Yaml().load(entrada);

            List<CategoriaIshikawa> categorias = new ArrayList<>();
            for (Map<String, String> c : (List<Map<String, String>>) datos.get("categoriasIshikawa")) {
                categorias.add(new CategoriaIshikawa(c.get("codigo"), c.get("nombre")));
            }

            return new PresetRubro(
                    Rubro.valueOf((String) datos.get("codigo")),
                    (String) datos.get("nombre"),
                    categorias,
                    (List<String>) datos.getOrDefault("plantillasSugeridas", List.of()),
                    (String) datos.getOrDefault("contextoCoach", ""));
        }
    }

    @Override
    public Optional<PresetRubro> buscar(Rubro rubro) {
        return Optional.ofNullable(presets.get(rubro));
    }

    @Override
    public List<PresetRubro> todos() {
        return List.copyOf(presets.values());
    }
}
