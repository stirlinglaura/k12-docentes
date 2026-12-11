package uy.k12.docentes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import uy.k12.docentes.aplicacion.ServicioLecciones;
import uy.k12.docentes.dominio.Leccion;

/**
 * Pruebas automáticas. Se ejecutan con: mvn test
 *
 * <p>Sirven para que, si un día cambias una clase o el código, un error (por ejemplo un
 * cronograma que ya no suma 50 minutos) se detecte solo, antes de publicar.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc // permite "llamar" a las páginas sin abrir un navegador real
class AplicacionTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    ServicioLecciones servicio;

    @Test
    @DisplayName("Todas las clases tienen un cronograma que suma exactamente su duración")
    void cronogramasCoherentes() {
        assertThat(servicio.listar()).isNotEmpty();
        for (Leccion l : servicio.listar()) {
            assertThat(l.cronogramaCoherente())
                    .as("Cronograma de %s: planificado %d de %d min", l.id(), l.minutosPlanificados(), l.duracionMin())
                    .isTrue();
        }
    }

    @Test
    @DisplayName("Cada clase tiene como máximo 2 objetivos y marcas de revisión")
    void objetivosYRevisiones() {
        for (Leccion l : servicio.listar()) {
            assertThat(l.objetivosDocente()).hasSizeBetween(1, 2);
            assertThat(l.revisar()).isNotEmpty();
            assertThat(l.alineacion().estado()).containsIgnoringCase("verificar");
        }
    }

    @Test
    @DisplayName("La página de inicio muestra las clases")
    void inicio() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Detectives de figuras")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Detectives del ecosistema")));
    }

    @Test
    @DisplayName("Cada clase y cada ficha se muestran correctamente")
    void clasesYFichas() throws Exception {
        for (Leccion l : servicio.listar()) {
            mvc.perform(get("/clases/" + l.id())).andExpect(status().isOk());
            mvc.perform(get("/clases/" + l.id() + "/ficha")).andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("Una clase inexistente devuelve 404")
    void noEncontrada() throws Exception {
        mvc.perform(get("/clases/no-existe")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("El generador arma el prompt con los datos del formulario")
    void generador() throws Exception {
        mvc.perform(post("/generador")
                        .param("tema", "Los animales de Uruguay")
                        .param("duracion", "45")
                        .param("edad", "7"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Los animales de Uruguay")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("[SUPUESTO: no informado]")));
    }

    @Test
    @DisplayName("Un texto con HTML malicioso se muestra escapado (no se ejecuta)")
    void escapaHtml() throws Exception {
        mvc.perform(post("/generador").param("tema", "<script>alert(1)</script>"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("<script>alert(1)</script>"))));
    }

    @Test
    @DisplayName("Las respuestas llevan cabeceras de seguridad")
    void cabeceras() throws Exception {
        mvc.perform(get("/"))
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    @DisplayName("El chequeo de salud para Render responde")
    void salud() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
