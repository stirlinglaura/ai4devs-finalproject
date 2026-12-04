package uy.raiza3.coach.aplicacion.puertos;

import java.util.List;
import uy.raiza3.coach.dominio.Observacion;

/**
 * Puerto de salida: valida el JSON del modelo contra el esquema y lo convierte en observaciones
 * (ADR-005).
 *
 * 🔒 Nada de lo que devuelve un modelo entra al sistema sin validar. Un modelo puede devolver
 *    un campo de más, un tipo cambiado, texto cortado a la mitad o directamente algo que no es
 *    JSON. Validar contra un esquema fijo es lo que permite mostrarlo sin miedo en la pantalla.
 *
 * 💡 Política ante JSON inválido: UN reintento, y si vuelve a fallar se descarta y se le avisa
 *    a la persona. No se intenta "arreglar" el JSON a mano: eso termina en un parser casero
 *    lleno de casos especiales.
 */
public interface ValidadorObservaciones {

    /**
     * @return las observaciones, o vacío si el JSON no cumple el esquema
     */
    java.util.Optional<List<Observacion>> validarYConvertir(String json);
}
