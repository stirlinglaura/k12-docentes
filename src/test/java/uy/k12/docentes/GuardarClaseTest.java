package uy.k12.docentes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import uy.k12.docentes.aplicacion.DatosClase;
import uy.k12.docentes.aplicacion.GeneradorPrompt;
import uy.k12.docentes.aplicacion.ServicioLecciones;
import uy.k12.docentes.dominio.interfaces.IConversorLecciones;

/** Guardar una clase creada con IA, de punta a punta. Usa una carpeta temporal. */
@SpringBootTest
@AutoConfigureMockMvc
class GuardarClaseTest {

    @TempDir
    static Path carpeta;

    @DynamicPropertySource
    static void usarCarpetaTemporal(DynamicPropertyRegistry propiedades) {
        propiedades.add("k12.lecciones.directorio", carpeta::toString);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    ServicioLecciones servicio;

    @Autowired
    IConversorLecciones conversor;

    private static String geometria() throws Exception {
        return new ClassPathResource("lecciones/geometria.json").getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Una clase guardada se ve igual que las precargadas: inicio, clase y ficha")
    void guardar() throws Exception {
        String clase = geometria().replace("\"id\": \"geometria\"", "\"id\": \"fracciones\"")
                .replaceFirst("Detectives de figuras", "Pizzas y fracciones");

        // Con el envoltorio que suelen agregar los asistentes de IA
        mvc.perform(post("/guardar").param("clase", "¡Claro! Aquí está:\n```json\n" + clase + "\n```\n¡Suerte!"))
                .andExpect(redirectedUrl("/clases/fracciones"));

        assertThat(carpeta.resolve("clase-fracciones.json")).exists();
        mvc.perform(get("/")).andExpect(content().string(containsString("Pizzas y fracciones")));
        mvc.perform(get("/clases/fracciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pizzas y fracciones")));
        mvc.perform(get("/clases/fracciones/ficha")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Una clase con errores no se guarda, explica por qué y conserva el texto")
    void claseInvalida() throws Exception {
        rechaza(geometria().replace("\"duracionMin\": 50", "\"duracionMin\": 45"), "terminar en el minuto 45");
        rechaza(geometria().replace("\"resumen\"", "\"resumne\""), "Falta el campo");
        rechaza(geometria().replace("\"edad\": 8", "\"edad\": \"ocho\""), "El valor");
        rechaza(geometria().replace("\"DIBUJO\"", "\"DIBUJOS\""), "El valor");
        rechaza(geometria().replace("https://", "javascript:"), "debe empezar con https://");
        rechaza(geometria().replaceFirst(",", " "), "incompleto o mal escrito");
        rechaza("Hola, no soy una clase", "No encontramos la clase");
        rechaza("   ", "Pega primero");
        rechaza("{" + "x".repeat(200_000) + "}", "demasiado largo");
    }

    private void rechaza(String clase, String motivo) throws Exception {
        int antes = servicio.listar().size();
        mvc.perform(post("/guardar").param("clase", clase))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string(containsString("No pudimos guardar la clase")))
                .andExpect(content().string(containsString(motivo)));
        assertThat(servicio.listar()).hasSize(antes);
    }

    @Test
    @DisplayName("El texto pegado se muestra escapado (no se ejecuta)")
    void escapaHtml() throws Exception {
        mvc.perform(post("/guardar").param("clase", "</textarea><script>alert(1)</script>"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().string(not(containsString("<script>alert(1)"))))
                .andExpect(content().string(containsString("&lt;script&gt;alert(1)")));
    }

    @Test
    @DisplayName("El ejemplo que el generador le da a la IA es una clase válida")
    void ejemploDelPromptEsValido() {
        String prompt = new GeneradorPrompt(true).construir(DatosClase.ejemplo());

        // El texto completo tiene "{" solo en el ejemplo, así que el conversor lo encuentra
        assertThat(conversor.desdeTexto(prompt).id()).isEqualTo("ejemplo-de-clase");
    }
}
