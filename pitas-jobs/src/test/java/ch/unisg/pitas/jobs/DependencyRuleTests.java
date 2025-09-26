package ch.unisg.pitas.jobs;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class DependencyRuleTests {

	@Test
	void testPackageDependencies() {
		noClasses()
				.that()
				.resideInAPackage("ch.unisg.pitas.jobs.domain..")
				.should()
				.dependOnClassesThat()
				.resideInAnyPackage("ch.unisg.pitas.jobs.application..")
				.check(new ClassFileImporter()
						.importPackages("ch.unisg.pitas.jobs.."));
	}

}
