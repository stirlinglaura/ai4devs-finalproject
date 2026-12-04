package uy.raiza3.informes.web;

import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import uy.raiza3.informes.aplicacion.casosdeuso.CrearInforme;
import uy.raiza3.informes.aplicacion.casosdeuso.ListarInformes;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.PedidoCrearInforme;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.RespuestaInforme;
import uy.raiza3.informes.aplicacion.dto.DtosInformes.ResumenInforme;
import uy.raiza3.informes.dominio.EstadoA3;
import uy.raiza3.informes.dominio.TipoA3;

/**
 * Los A3 vistos desde su equipo: listar y crear (HU-04, HU-17).
 *
 * 💡 ¿Por qué estas dos rutas cuelgan de /api/equipos y no de /api/informes? Porque un A3
 *    siempre nace DENTRO de un equipo: la ruta refleja que el equipo es su dueño, y así el
 *    equipoId no puede faltar por accidente. Una vez creado, el A3 se identifica solo
 *    (/api/informes/{id}) y la autorización se resuelve mirando a qué equipo pertenece.
 */
@RestController
@RequestMapping("/api/equipos/{equipoId}/informes")
public class EquipoInformesController {

    private final CrearInforme crearInforme;
    private final ListarInformes listarInformes;

    public EquipoInformesController(CrearInforme crearInforme, ListarInformes listarInformes) {
        this.crearInforme = crearInforme;
        this.listarInformes = listarInformes;
    }

    public record CuerpoCrearInforme(
            @NotBlank(message = "Ponele un título al A3.") String titulo,
            @NotNull(message = "Elegí si es un A3 de Mejora o de No conformidad.") TipoA3 tipo,
            String plantillaOrigen) {
    }

    @GetMapping
    public List<ResumenInforme> listar(
            @PathVariable UUID equipoId,
            @RequestParam(required = false) EstadoA3 estado,
            @RequestParam(required = false) TipoA3 tipo) {
        return listarInformes.ejecutar(equipoId, estado, tipo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaInforme crear(@PathVariable UUID equipoId, @Valid @RequestBody CuerpoCrearInforme cuerpo) {
        return crearInforme.ejecutar(equipoId,
                new PedidoCrearInforme(cuerpo.titulo(), cuerpo.tipo(), cuerpo.plantillaOrigen()));
    }
}
