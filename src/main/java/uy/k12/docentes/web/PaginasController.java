package uy.k12.docentes.web;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import uy.k12.docentes.aplicacion.ServicioLecciones;
import uy.k12.docentes.dominio.LeccionNoEncontradaException;

/**
 * Controlador de las páginas de lectura: inicio, clase y ficha imprimible.
 *
 * <p>Un controlador solo "traduce": recibe la URL, pide datos al servicio, los pone en el
 * {@code Model} y devuelve el NOMBRE de la plantilla HTML (en resources/templates).</p>
 */
@Controller
public class PaginasController {

    private final ServicioLecciones lecciones;

    public PaginasController(ServicioLecciones lecciones) {
        this.lecciones = lecciones;
    }

    @GetMapping("/")
    public String inicio(Model modelo) {
        modelo.addAttribute("lecciones", lecciones.listar());
        return "inicio";
    }

    // {id} es una variable de la URL: /clases/geometria → id = "geometria"
    @GetMapping("/clases/{id}")
    public String leccion(@PathVariable String id, Model modelo) {
        modelo.addAttribute("leccion", lecciones.obtener(id));
        return "leccion";
    }

    @GetMapping("/clases/{id}/ficha")
    public String ficha(@PathVariable String id, Model modelo) {
        modelo.addAttribute("leccion", lecciones.obtener(id));
        return "ficha";
    }

    /** Si piden una clase inexistente mostramos una página amable con código 404. */
    @ExceptionHandler(LeccionNoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrada() {
        return "no-encontrada";
    }
}
