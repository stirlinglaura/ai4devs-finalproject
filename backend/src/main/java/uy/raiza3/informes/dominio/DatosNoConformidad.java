package uy.raiza3.informes.dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import uy.raiza3.compartido.dominio.Limites;

/**
 * Los datos que solo tiene un A3 de No conformidad (ISO).
 *
 * 📘 CONCEPTO DDD: VALUE OBJECT (objeto de valor).
 *    Es inmutable y no tiene identidad propia: no existe "la no conformidad número 7", existe
 *    "los datos de no conformidad DE ESTE informe". Si cambia un dato, se reemplaza el objeto
 *    entero. Por eso es un {@code record} y no una entidad.
 *
 * 📘 ADR-011: esto es lo que agrega la No conformidad, en vez de un agregado paralelo.
 *
 * 💡 La corrección inmediata es la que CONTIENE el problema (parar la línea, retirar el lote).
 *    No es la contramedida: la contramedida ataca la causa para que no vuelva a pasar.
 *    Confundirlas es el error clásico: se apaga el incendio y nunca se arregla la instalación.
 */
public record DatosNoConformidad(
        String origen,
        String norma,
        String requisito,
        String correccionInmediata,
        LocalDate correccionFecha) {

    public DatosNoConformidad {
        origen = Limites.texto(origen, Limites.CORTO, "Origen de la no conformidad");
        norma = Limites.texto(norma, Limites.CORTO, "Norma");
        requisito = Limites.texto(requisito, Limites.CORTO, "Requisito");
        correccionInmediata = Limites.texto(correccionInmediata, Limites.LARGO, "Corrección inmediata");
    }

    /** Value object vacío, para un A3 de No conformidad recién creado. */
    public static DatosNoConformidad vacio() {
        return new DatosNoConformidad("", "", "", "", null);
    }

    /**
     * Regla extra de la No conformidad: antes de analizar causas tiene que estar registrado
     * qué se hizo para contener el problema.
     *
     * @return la lista de lo que falta (vacía si está completo)
     */
    public List<String> faltantesParaAnalisis() {
        List<String> faltantes = new ArrayList<>();
        if (origen == null || origen.isBlank()) {
            faltantes.add("Indicá el origen de la no conformidad (auditoría, reclamo, control interno...).");
        }
        if (norma == null || norma.isBlank()) {
            faltantes.add("Indicá la norma y el requisito que se incumplió.");
        }
        if (correccionInmediata == null || correccionInmediata.isBlank()) {
            faltantes.add("Registrá la corrección inmediata: ¿qué se hizo para contener el problema?");
        }
        if (correccionFecha == null) {
            faltantes.add("Indicá la fecha de la corrección inmediata.");
        }
        return faltantes;
    }
}
