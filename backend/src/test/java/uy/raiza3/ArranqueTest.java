package uy.raiza3;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import uy.raiza3.coach.aplicacion.puertos.PlantillasPrompt;
import uy.raiza3.coach.aplicacion.puertos.ProveedorLlm;
import uy.raiza3.informes.Seccion;
import uy.raiza3.informes.aplicacion.puertos.CatalogoRubros;

/**
 * Verifica que la aplicación ARRANQUE: que todos los beans se puedan construir y que los
 * archivos de configuración (rubros, prompts) estén donde tienen que estar.
 *
 * 📘 Parece un test trivial y es uno de los más útiles que hay. Levanta el contexto entero, así
 *    que falla si: falta una dependencia, hay dos beans compitiendo por el mismo puerto, falta
 *    un .yml de rubro, falta un prompt, o el secreto del JWT es demasiado corto. Son
 *    exactamente los errores que, sin este test, se descubren al desplegar.
 *
 * 💡 Corre con el perfil demo, que es el que no necesita ni red ni API key ni base de datos.
 */
@SpringBootTest
@ActiveProfiles("demo")
class ArranqueTest {

    @Autowired
    private CatalogoRubros rubros;

    @Autowired
    private PlantillasPrompt plantillas;

    @Autowired
    private ProveedorLlm llm;

    @Test
    void el_contexto_arranca_y_los_tres_rubros_tienen_su_preset() {
        assertThat(rubros.todos()).hasSize(3);
        // Cada rubro tiene que traer sus categorías de Ishikawa: sin eso no se puede
        // guardar ninguna causa de ese rubro.
        assertThat(rubros.todos()).allSatisfy(preset ->
                assertThat(preset.codigosDeCategorias()).isNotEmpty());
    }

    @Test
    void las_tres_secciones_revisables_tienen_su_prompt_versionado() {
        for (Seccion seccion : Seccion.values()) {
            if (seccion.esRevisablePorElCoach()) {
                var plantilla = plantillas.vigentePara(seccion);
                assertThat(plantilla.version()).isNotBlank();
                // El prompt tiene que incluir el contrato de salida, o el modelo no sabe
                // qué formato devolver.
                assertThat(plantilla.instruccionesDelMetodo()).contains("observaciones");
            }
        }
    }

    @Test
    void sin_api_key_el_proveedor_de_llm_que_se_usa_es_el_simulado() {
        // 📘 ADR-003: la demo y los tests andan sin red ni costo. Si algún día este test
        //    empieza a fallar, es porque alguien hizo que el proveedor real sea el obligatorio.
        assertThat(llm.getClass().getSimpleName()).isEqualTo("ProveedorLlmSimulado");
    }
}
