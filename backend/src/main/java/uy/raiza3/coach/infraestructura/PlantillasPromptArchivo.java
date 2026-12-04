package uy.raiza3.coach.infraestructura;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import uy.raiza3.coach.aplicacion.puertos.PlantillasPrompt;
import uy.raiza3.informes.Seccion;

/**
 * Adaptador del puerto {@link PlantillasPrompt}: lee los prompts de {@code resources/prompts/}.
 *
 * 📘 ADR-006: los prompts son archivos versionados del repositorio. El nombre del archivo lleva
 *    la versión ({@code situacion-actual.v1.st}), y cada revisión guarda qué versión usó.
 *
 * 💡 ¿Por qué la versión está en el NOMBRE y no adentro del archivo? Porque así las dos
 *    versiones conviven: la v2 se agrega sin borrar la v1, y las revisiones viejas siguen
 *    apuntando a un archivo que existe y que dice exactamente lo que decía cuando se usó.
 *
 * ⚠️ Cargados al arrancar: si falta un prompt, la app no arranca. Es preferible a enterarse
 *    cuando alguien pide una revisión.
 */
@Component
public class PlantillasPromptArchivo implements PlantillasPrompt {

    /** La versión vigente de cada sección revisable. Subir una versión se hace acá, en un PR. */
    private static final Map<Seccion, String> VERSION_VIGENTE = Map.of(
            Seccion.SITUACION_ACTUAL, "v1",
            Seccion.OBJETIVO, "v1",
            Seccion.CAUSA_RAIZ, "v1");

    private static final Map<Seccion, String> ARCHIVO = Map.of(
            Seccion.SITUACION_ACTUAL, "situacion-actual",
            Seccion.OBJETIVO, "objetivo",
            Seccion.CAUSA_RAIZ, "causa-raiz");

    private final Map<Seccion, Plantilla> plantillas = new HashMap<>();

    public PlantillasPromptArchivo() throws IOException {
        for (var entrada : VERSION_VIGENTE.entrySet()) {
            Seccion seccion = entrada.getKey();
            String version = entrada.getValue();
            String ruta = "prompts/" + ARCHIVO.get(seccion) + "." + version + ".st";

            var recurso = new ClassPathResource(ruta);
            if (!recurso.exists()) {
                throw new IllegalStateException("Falta el prompt " + ruta
                        + ". Cada sección revisable necesita su plantilla.");
            }
            String contenido = new String(recurso.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            plantillas.put(seccion, new Plantilla(version, contenido));
        }
    }

    @Override
    public Plantilla vigentePara(Seccion seccion) {
        Plantilla plantilla = plantillas.get(seccion);
        if (plantilla == null) {
            throw new IllegalStateException("La sección " + seccion + " no tiene prompt: no es revisable.");
        }
        return plantilla;
    }
}
