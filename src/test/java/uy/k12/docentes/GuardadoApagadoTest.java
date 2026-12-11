package uy.k12.docentes;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Así queda el sitio público: no se puede guardar ni aparece el enlace. */
@SpringBootTest(properties = "k12.guardado.habilitado=false")
@AutoConfigureMockMvc
class GuardadoApagadoTest {

    @Autowired
    MockMvc mvc;

    @Test
    @DisplayName("Con el guardado apagado, /guardar no existe")
    void noExiste() throws Exception {
        mvc.perform(get("/guardar")).andExpect(status().isNotFound());
        mvc.perform(post("/guardar").param("clase", "{}")).andExpect(status().is4xxClientError());
        mvc.perform(get("/")).andExpect(content().string(not(containsString("Guardar clase"))));
        mvc.perform(post("/generador").param("tema", "Animales"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("ETAPA 3"))));
    }
}
