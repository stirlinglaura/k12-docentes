package uy.k12.docentes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import uy.k12.docentes.aplicacion.DatosClase;
import uy.k12.docentes.aplicacion.GeneradorPrompt;

/**
 * Generador de prompt: GET muestra el formulario, POST devuelve el prompt armado.
 *
 * <p>No se guarda nada: ni datos de la docente ni del grupo. Cada pedido se resuelve y se olvida.</p>
 */
@Controller
public class GeneradorController {

    private final GeneradorPrompt generador;

    public GeneradorController(GeneradorPrompt generador) {
        this.generador = generador;
    }

    @GetMapping("/generador")
    public String formulario(Model modelo) {
        modelo.addAttribute("datos", DatosClase.ejemplo());
        return "generador";
    }

    @PostMapping("/generador")
    public String generar(@ModelAttribute("datos") DatosClase datos, Model modelo) {
        modelo.addAttribute("prompt", generador.construir(datos));
        return "generador";
    }
}
