package uy.raiza3.identidad.infraestructura.seed;

import java.time.Instant;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import uy.raiza3.compartido.dominio.Rubro;
import uy.raiza3.compartido.dominio.auxiliares.DatosDemo;
import uy.raiza3.identidad.aplicacion.puertos.HasheadorPassword;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioEquipos;
import uy.raiza3.identidad.aplicacion.puertos.RepositorioUsuarios;
import uy.raiza3.identidad.dominio.Equipo;
import uy.raiza3.identidad.dominio.Membresia;
import uy.raiza3.identidad.dominio.RolEquipo;
import uy.raiza3.identidad.dominio.Usuario;

/**
 * Crea los usuarios y equipos de demostración al arrancar con el perfil {@code demo}.
 *
 * 📘 Sin esto no se puede entrar a la aplicación: no habría ninguna cuenta, y el registro
 *    tampoco alcanzaría para mostrar el flujo completo (hacen falta DOS personas, porque nadie
 *    facilita su propio A3).
 *
 * 💡 {@code @Order(1)} y el seed de informes con {@code @Order(2)}: el A3 de ejemplo necesita
 *    que el equipo exista primero. Los dos seeds viven en su propio módulo y no se hablan entre
 *    ellos; lo único que comparten son los ids fijos de {@link DatosDemo}.
 *
 * ⚠️ {@code @Profile("demo")} es importante: en producción esta clase no se instancia, así que
 *    no hay forma de que queden cuentas con contraseña conocida.
 */
@Component
@Profile("demo")
@Order(1)
public class SeedIdentidadDemo implements ApplicationRunner {

    private final RepositorioUsuarios usuarios;
    private final RepositorioEquipos equipos;
    private final HasheadorPassword hasheador;

    public SeedIdentidadDemo(RepositorioUsuarios usuarios, RepositorioEquipos equipos,
                             HasheadorPassword hasheador) {
        this.usuarios = usuarios;
        this.equipos = equipos;
        this.hasheador = hasheador;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.buscarPorId(DatosDemo.ANA).isPresent()) {
            return;   // ya está cargado
        }

        String hash = hasheador.hashear(DatosDemo.PASSWORD);
        Instant ahora = Instant.now();

        // Se usan los constructores de RECONSTRUCCIÓN (los que reciben el id) para que los
        // identificadores sean los fijos de DatosDemo y la demo sea reproducible.
        Usuario ana = new Usuario(DatosDemo.ANA, "ana@raiza3.demo", "Ana Pereira", hash, ahora);
        Usuario bruno = new Usuario(DatosDemo.BRUNO, "bruno@raiza3.demo", "Bruno Silva", hash, ahora);
        Usuario carla = new Usuario(DatosDemo.CARLA, "carla@raiza3.demo", "Carla Méndez", hash, ahora);
        usuarios.guardar(ana);
        usuarios.guardar(bruno);
        usuarios.guardar(carla);

        Equipo planta = new Equipo(DatosDemo.EQUIPO_PLANTA, "Planta de envasado",
                Rubro.INDUSTRIA_AGRO, ana.id(), ahora);
        Equipo software = new Equipo(DatosDemo.EQUIPO_SOFTWARE, "Equipo de plataforma",
                Rubro.SOFTWARE, bruno.id(), ahora);
        equipos.guardar(planta);
        equipos.guardar(software);

        // Ana es ADMIN de la planta; Bruno y Carla, miembros. Así el A3 de ejemplo puede tener
        // autora (Ana) y facilitador (Bruno), que es la regla del método.
        equipos.guardarMembresia(new Membresia(planta.id(), ana.id(), RolEquipo.ADMIN));
        equipos.guardarMembresia(new Membresia(planta.id(), bruno.id(), RolEquipo.MIEMBRO));
        equipos.guardarMembresia(new Membresia(planta.id(), carla.id(), RolEquipo.MIEMBRO));
        equipos.guardarMembresia(new Membresia(software.id(), bruno.id(), RolEquipo.ADMIN));
        equipos.guardarMembresia(new Membresia(software.id(), ana.id(), RolEquipo.MIEMBRO));

        System.out.println("""

                ┌─────────────────────────────────────────────────────────────┐
                │  RaízA3 · perfil demo                                       │
                │  Cuentas (contraseña: raiza3demo)                           │
                │    ana@raiza3.demo     Ana Pereira    · autora del ejemplo  │
                │    bruno@raiza3.demo   Bruno Silva    · facilitador         │
                │    carla@raiza3.demo   Carla Méndez                         │
                │                                                             │
                │  ⚠️  Datos en memoria: se pierden al reiniciar.             │
                └─────────────────────────────────────────────────────────────┘
                """);
    }
}
