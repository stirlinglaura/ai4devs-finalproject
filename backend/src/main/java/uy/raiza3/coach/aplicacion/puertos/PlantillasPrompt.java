package uy.raiza3.coach.aplicacion.puertos;

import uy.raiza3.informes.Seccion;

/**
 * Puerto de salida: las plantillas de prompt, versionadas (ADR-006).
 *
 * 📘 Los prompts son ARCHIVOS del repositorio (resources/prompts/situacion-actual.v1.st), no
 *    filas de una base. Así se revisan en un PR, quedan en el historial de git y se puede ver
 *    qué cambió entre la v1 y la v2.
 *
 * ⚠️ Cambiar un prompt = crear una VERSIÓN NUEVA (v2), pasar el set de evaluación y abrir un
 *    PR. No se edita una versión existente: hay revisiones guardadas que dicen que usaron la
 *    v1, y si la v1 cambia, esos registros pasan a mentir.
 */
public interface PlantillasPrompt {

    /** @return la plantilla vigente para esa sección, con su versión */
    Plantilla vigentePara(Seccion seccion);

    record Plantilla(String version, String instruccionesDelMetodo) {
    }
}
