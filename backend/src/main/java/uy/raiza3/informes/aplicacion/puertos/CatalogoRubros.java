package uy.raiza3.informes.aplicacion.puertos;

import java.util.List;
import java.util.Optional;
import uy.raiza3.compartido.dominio.Rubro;

/**
 * Puerto de salida: el preset de cada rubro (categorías de Ishikawa, plantillas, contexto para
 * el coach).
 *
 * 📘 ADR-010: los rubros son DATOS, no código. El adaptador lee los .yml de resources/rubros/.
 *    Agregar un rubro nuevo = agregar un archivo. Está detrás de un puerto para que, el día
 *    que los presets se editen por pantalla y vivan en la base, solo cambie el adaptador.
 */
public interface CatalogoRubros {

    /** El preset de un rubro. */
    Optional<PresetRubro> buscar(Rubro rubro);

    /** Todos los presets (GET /api/rubros). */
    List<PresetRubro> todos();

    /**
     * Un preset de rubro, tal como viene del .yml.
     *
     * @param categoriasIshikawa códigos y nombres de las categorías válidas para ese rubro
     * @param plantillasSugeridas códigos de las plantillas de ejemplo
     * @param contextoCoach párrafo que se inserta en el prompt DESPUÉS de las instrucciones
     *                      fijas del método: adapta el vocabulario, nunca las reglas
     */
    record PresetRubro(
            Rubro codigo,
            String nombre,
            List<CategoriaIshikawa> categoriasIshikawa,
            List<String> plantillasSugeridas,
            String contextoCoach) {

        /** Solo los códigos, que es lo que el dominio valida al guardar una causa. */
        public List<String> codigosDeCategorias() {
            return categoriasIshikawa.stream().map(CategoriaIshikawa::codigo).toList();
        }
    }

    record CategoriaIshikawa(String codigo, String nombre) {
    }
}
