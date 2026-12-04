package uy.raiza3.identidad.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.identidad.aplicacion.casosdeuso.CrearEquipo;
import uy.raiza3.identidad.aplicacion.casosdeuso.GenerarInvitacion;
import uy.raiza3.identidad.aplicacion.casosdeuso.ListarEquipos;
import uy.raiza3.identidad.aplicacion.casosdeuso.ListarMiembros;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.PedidoCrearEquipo;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaEquipo;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaInvitacion;
import uy.raiza3.identidad.aplicacion.dto.DtosIdentidad.RespuestaMiembro;

/**
 * GET/POST /api/equipos y POST /api/equipos/{id}/invitaciones — HU-02.
 *
 * 💡 Tres métodos, tres líneas útiles cada uno: todo el trabajo está en los casos de uso.
 */
@RestController
@RequestMapping("/api/equipos")
public class EquipoController {

    private final CrearEquipo crearEquipo;
    private final ListarEquipos listarEquipos;
    private final GenerarInvitacion generarInvitacion;
    private final ListarMiembros listarMiembros;

    public EquipoController(CrearEquipo crearEquipo, ListarEquipos listarEquipos,
                            GenerarInvitacion generarInvitacion, ListarMiembros listarMiembros) {
        this.crearEquipo = crearEquipo;
        this.listarEquipos = listarEquipos;
        this.generarInvitacion = generarInvitacion;
        this.listarMiembros = listarMiembros;
    }

    public record CuerpoCrearEquipo(
            @NotBlank(message = "Ponele un nombre al equipo.") String nombre,
            @NotNull(message = "Elegí el rubro del equipo.") Rubro rubro) {
    }

    public record CuerpoInvitacion(
            @Min(value = 1, message = "La invitación tiene que admitir al menos un uso.")
            @Max(value = 50, message = "Como máximo 50 usos por invitación.")
            int usosMaximos) {
    }

    @GetMapping
    public List<RespuestaEquipo> listar() {
        return listarEquipos.ejecutar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaEquipo crear(@Valid @RequestBody CuerpoCrearEquipo cuerpo) {
        return crearEquipo.ejecutar(new PedidoCrearEquipo(cuerpo.nombre(), cuerpo.rubro()));
    }

    /** Los integrantes del equipo: la pantalla del A3 los necesita para elegir facilitador y responsables. */
    @GetMapping("/{equipoId}/miembros")
    public List<RespuestaMiembro> miembros(@PathVariable UUID equipoId) {
        return listarMiembros.ejecutar(equipoId);
    }

    @PostMapping("/{equipoId}/invitaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaInvitacion invitar(@PathVariable UUID equipoId, @Valid @RequestBody CuerpoInvitacion cuerpo) {
        return generarInvitacion.ejecutar(equipoId, cuerpo.usosMaximos());
    }
}
