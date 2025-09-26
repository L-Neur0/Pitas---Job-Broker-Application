package ch.unisg.pitas.workers;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class DependencyRuleTests {

    @Test
    void testPackageDependencies() {
        noClasses()
                .that()
                .resideInAPackage("ch.unisg.pitas.workers.domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("ch.unisg.pitas.workers.application..")
                .check(new ClassFileImporter()
                        .importPackages("ch.unisg.pitas.workers.."));
    }

}
