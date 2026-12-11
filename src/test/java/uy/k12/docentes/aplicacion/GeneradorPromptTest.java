package uy.k12.docentes.aplicacion;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests unitarios del generador.
 *
 * <p>🤔 POR QUÉ no usan Spring: alcanza con un simple "new". Que sea tan fácil de probar es
 * el premio de haber separado la lógica de la web. Además tardan milisegundos.</p>
 */
class GeneradorPromptTest {

    private final GeneradorPrompt generador = new GeneradorPrompt(true);

    private static DatosClase conTema(String tema) {
        return new DatosClase("", "", "", "", tema, "", "", "", "", "", "");
    }

    @Test
    @DisplayName("Solo pide la versión para guardar si el sitio permite guardar")
    void etapaGuardar() {
        assertThat(new GeneradorPrompt(true).construir(DatosClase.ejemplo())).contains("ETAPA 3");
        assertThat(new GeneradorPrompt(false).construir(DatosClase.ejemplo()))
                .contains("ETAPA 2")
                .doesNotContain("ETAPA 3", "guardar");
    }

    @Test
    @DisplayName("Un campo vacío o nulo se marca como supuesto")
    void campoVacioSeMarcaComoSupuesto() {
        assertThat(generador.construir(conTema("   "))).contains("- Tema: [SUPUESTO: no informado]");
        assertThat(generador.construir(conTema(null))).contains("- Tema: [SUPUESTO: no informado]");
    }

    @Test
    @DisplayName("Los espacios y saltos de línea de más se reducen a uno")
    void normalizaEspacios() {
        assertThat(generador.construir(conTema("  Las \n\n  fracciones ")))
                .contains("- Tema: Las fracciones\n");
    }

    @Test
    @DisplayName("Un campo larguísimo se recorta a 400 caracteres")
    void recortaCamposLargos() {
        assertThat(generador.construir(conTema("x".repeat(1000))))
                .contains("x".repeat(400))
                .doesNotContain("x".repeat(401));
    }

    @Test
    @DisplayName("Cada dato cae en su renglón (los %s de la plantilla son posicionales)")
    void cadaDatoEnSuLugar() {
        DatosClase datos = new DatosClase("CTX", "GRADO", "EDAD", "ASIG", "TEMA", "DUR",
                "CANT", "PREVIOS", "RECURSOS", "NECES", "PALABRAS");

        assertThat(generador.construir(datos)).contains(
                "didáctica de ASIG,",
                "escolar: CTX\n",
                "Grado y edad: GRADO (EDAD años)",
                "Asignatura o área: ASIG\n",
                "Tema: TEMA\n",
                "Duración: DUR minutos",
                "estudiantes: CANT\n",
                "previos: PREVIOS\n",
                "disponibles: RECURSOS\n",
                "reales): NECES\n",
                "niños de EDAD años",
                "exactamente DUR minutos",
                "PALABRAS palabras");
    }
}
