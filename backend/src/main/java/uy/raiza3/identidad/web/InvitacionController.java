package uy.raiza3.identidad.web;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.identidad.aplicacion.casosdeuso.AceptarInvitacion;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaEquipo;

/** POST /api/invitaciones/{codigo}/aceptar — HU-03. */
@RestController
@RequestMapping("/api/invitaciones")
public class InvitacionController {

    private final AceptarInvitacion aceptarInvitacion;

    public InvitacionController(AceptarInvitacion aceptarInvitacion) {
        this.aceptarInvitacion = aceptarInvitacion;
    }

    @PostMapping("/{codigo}/aceptar")
    public RespuestaEquipo aceptar(@PathVariable String codigo) {
        return aceptarInvitacion.ejecutar(codigo);
    }
}
