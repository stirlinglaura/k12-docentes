package uy.k12.docentes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 *
 * <p>Organización del código (arquitectura limpia simplificada):</p>
 * <ul>
 *   <li><b>dominio</b>: lo que ES el negocio (una Leccion) y los "puertos" (interfaces).
 *       No depende de Spring ni de ninguna librería externa.</li>
 *   <li><b>aplicacion</b>: casos de uso (listar clases, generar el prompt).</li>
 *   <li><b>infraestructura</b>: detalles técnicos (leer las clases desde archivos JSON).</li>
 *   <li><b>web</b>: controladores que reciben pedidos HTTP y eligen la página a mostrar.</li>
 * </ul>
 * La regla: las flechas de dependencia apuntan hacia el dominio, nunca al revés.
 */
@SpringBootApplication
public class K12DocentesApplication {

    public static void main(String[] args) {
        SpringApplication.run(K12DocentesApplication.class, args);
    }
}
