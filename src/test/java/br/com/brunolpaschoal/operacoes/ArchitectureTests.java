package br.com.brunolpaschoal.operacoes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

class ArchitectureTests {

	private static final String ROOT = "br.com.brunolpaschoal.operacoes";

	private static final JavaClasses CLASSES = new ClassFileImporter()
		.withImportOption(new ImportOption.DoNotIncludeTests())
		.importPackages(ROOT);

	@Test
	void layersRespectDependencyDirection() {
		// Optional layers: the packages do not exist until the first epic creates them.
		layeredArchitecture().consideringOnlyDependenciesInLayers()
			.withOptionalLayers(true)
			.layer("Domain").definedBy(ROOT + ".domain..")
			.layer("Application").definedBy(ROOT + ".application..")
			.layer("Infrastructure").definedBy(ROOT + ".infrastructure..")
			.layer("Api").definedBy(ROOT + ".api..")
			.whereLayer("Api").mayNotBeAccessedByAnyLayer()
			.whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
			.whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure", "Api")
			.check(CLASSES);
	}

	@Test
	void domainDependsOnlyOnJdkAndJpa() {
		classes().that().resideInAPackage(ROOT + ".domain..")
			.should().onlyDependOnClassesThat()
			.resideInAnyPackage(ROOT + ".domain..", "java..", "jakarta.persistence..")
			.allowEmptyShould(true)
			.check(CLASSES);
	}

}
