package uy.raiza3.identidad;

import java.util.UUID;
import uy.raiza3.compartido.dominio.Rubro;

/**
 * Lo mínimo que otros módulos necesitan saber de un equipo.
 *
 * 💡 Fijate que NO incluye la lista de miembros ni las invitaciones: el módulo informes no
 *    tiene por qué verlas. Un DTO chico es una frontera chica, y una frontera chica es fácil
 *    de mantener.
 */
public record DatosEquipo(UUID id, String nombre, Rubro rubro) {
}
