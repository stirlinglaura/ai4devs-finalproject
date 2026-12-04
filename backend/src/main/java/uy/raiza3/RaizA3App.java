package uy.raiza3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Punto de entrada de RaízA3.
 *
 * 📘 Esta clase vive en el paquete raíz (uy.raiza3) a propósito: Spring Modulith toma
 *    CADA subpaquete directo de acá como un "módulo de aplicación".
 *    Así, identidad, informes, coach, conocimiento y compartido son los cinco módulos,
 *    y ArquitecturaTest puede verificar que ninguno meta mano en las clases internas de otro.
 */
@SpringBootApplication
@Modulithic(systemName = "RaizA3")
/*
 * @EnableAsync es obligatorio para que @ApplicationModuleListener corra de verdad en otro
 * hilo. Sin esto la anotacion compila, el listener se ejecuta... pero de forma sincrona, y el
 * usuario esperaria a que se genere el embedding antes de recibir la respuesta de su guardado.
 * Es un error silencioso: nada falla, solo se pierde el beneficio.
 */
@EnableAsync
public class RaizA3App {

    public static void main(String[] args) {
        SpringApplication.run(RaizA3App.class, args);
    }
}
