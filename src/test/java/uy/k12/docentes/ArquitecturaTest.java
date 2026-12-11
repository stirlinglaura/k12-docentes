package uy.k12.docentes;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Vigila la regla de dependencia: si alguien agrega un import prohibido, el test falla.
 *
 * <p>📚 CONCEPTO: ArchUnit lee las clases compiladas y revisa quién usa a quién.</p>
 */
class ArquitecturaTest {

    private static final JavaClasses CLASES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("uy.k12.docentes");

    @Test
    @DisplayName("El dominio solo usa Java: ni Spring, ni Jackson, ni las otras capas")
    void dominioPuro() {
        classes().that().resideInAPackage("..dominio..")
                .should().onlyDependOnClassesThat().resideInAnyPackage("..docentes.dominio..", "java..")
                .check(CLASES);
    }

    @Test
    @DisplayName("Las flechas entre capas apuntan hacia el dominio")
    void capas() {
        layeredArchitecture().consideringOnlyDependenciesInLayers()
                .layer("dominio").definedBy("..docentes.dominio..")
                .layer("aplicacion").definedBy("..docentes.aplicacion..")
                .layer("infraestructura").definedBy("..docentes.infraestructura..")
                .layer("web").definedBy("..docentes.web..")
                .whereLayer("web").mayNotBeAccessedByAnyLayer()
                .whereLayer("infraestructura").mayNotBeAccessedByAnyLayer()
                .whereLayer("aplicacion").mayOnlyBeAccessedByLayers("web")
                .check(CLASES);
    }
}
