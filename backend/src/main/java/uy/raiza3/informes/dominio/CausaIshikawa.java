package uy.raiza3.informes.dominio;

import java.util.Collection;
import java.util.UUID;
import uy.raiza3.compartido.dominio.Entidad;
import uy.raiza3.compartido.dominio.Limites;
import uy.raiza3.compartido.dominio.ReglaA3Incumplida;

/**
 * Una causa posible, clasificada en una categoría del diagrama de Ishikawa (espina de pescado).
 *
 * 📘 {@code categoria} es un String, no un enum, a propósito (ADR-010): las categorías las
 *    define el .yml del rubro. En industria son las 6M (Método, Mano de obra, Máquina,
 *    Material, Medición, Medio ambiente); en software son otras (Requisitos, Diseño, Código,
 *    Datos de prueba, Entorno, Integraciones, Herramientas, Personas y comunicación).
 *    Agregar un rubro no debe requerir recompilar.
 *
 * 💡 Aun así el dominio NO acepta cualquier cosa: el caso de uso le pasa las categorías
 *    válidas del rubro y acá se verifica que la categoría sea una de ellas.
 */
public class CausaIshikawa extends Entidad {

    private final String categoria;
    private final String texto;

    public CausaIshikawa(String categoria, String texto, Collection<String> categoriasValidasDelRubro) {
        this.categoria = Limites.obligatorio(categoria, 40, "Categoría de la causa");
        if (!categoriasValidasDelRubro.contains(this.categoria)) {
            throw new ReglaA3Incumplida("La categoría «" + this.categoria
                    + "» no existe en el rubro de este equipo. Válidas: " + String.join(", ", categoriasValidasDelRubro) + ".");
        }
        this.texto = Limites.obligatorio(texto, Limites.LARGO, "Texto de la causa");
    }

    public CausaIshikawa(UUID id, String categoria, String texto) {
        super(id);
        this.categoria = categoria;
        this.texto = texto;
    }

    public String categoria() {
        return categoria;
    }

    public String texto() {
        return texto;
    }
}
