package uy.k12.docentes.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import uy.k12.docentes.aplicacion.ServicioLecciones;
import uy.k12.docentes.dominio.Leccion;
import uy.k12.docentes.dominio.LeccionInvalidaException;

/**
 * Guardar una clase creada con IA: GET muestra el formulario, POST la guarda.
 *
 * <p>⚠️ CUIDADO: todavía no hay usuarios, así que cualquiera que entre puede publicar. Por eso se
 * puede apagar con {@code k12.guardado.habilitado=false} (así queda en el sitio público).</p>
 */
@Controller
@ConditionalOnProperty(name = "k12.guardado.habilitado", havingValue = "true")
public class GuardarController {

    private final ServicioLecciones lecciones;

    public GuardarController(ServicioLecciones lecciones) {
        this.lecciones = lecciones;
    }

    @GetMapping("/guardar")
    public String formulario() {
        return "guardar";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(name = "clase", required = false) String clase) {
        Leccion guardada = lecciones.guardar(clase);
        // Se redirige para que recargar la página no guarde la clase dos veces
        return "redirect:/clases/" + guardada.id();
    }

    /** Si la clase tiene un error, vuelve al formulario con el texto pegado, para no perderlo. */
    @ExceptionHandler(LeccionInvalidaException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public String invalida(LeccionInvalidaException error, HttpServletRequest pedido, Model modelo) {
        // ⚠️ CUIDADO: acá Spring no admite @RequestParam; el texto se lee del pedido original.
        modelo.addAttribute("error", error.getMessage());
        modelo.addAttribute("clase", pedido.getParameter("clase"));
        return "guardar";
    }
}
