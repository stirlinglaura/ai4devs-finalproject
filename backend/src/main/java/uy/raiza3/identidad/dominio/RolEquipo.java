package uy.raiza3.identidad.dominio;

/**
 * Rol de una persona dentro de un equipo.
 *
 * 💡 Son solo dos a propósito. Un sistema de permisos con diez roles es una pantalla de
 *    administración que nadie usa: en un MVP, lo único que cambia entre roles es quién puede
 *    invitar gente. Los permisos del método A3 (facilitador, autor) NO son roles del equipo,
 *    son papeles dentro de CADA informe, y viven en el módulo informes.
 */
public enum RolEquipo {
    ADMIN,
    MIEMBRO
}
