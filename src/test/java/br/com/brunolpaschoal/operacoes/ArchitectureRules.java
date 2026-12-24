package br.com.brunolpaschoal.operacoes;

import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

/**
 * Architecture rules applied to each context package. Empty packages are accepted, because
 * the contexts have no classes until the first business epic.
 */
final class ArchitectureRules {

	private ArchitectureRules() {
	}

	static ArchRule domainDependsOnlyOnJdkAndJpa(String contextPackage) {
		return classes().that().resideInAPackage(contextPackage + ".domain..")
			.should().onlyDependOnClassesThat()
			.resideInAnyPackage(contextPackage + ".domain..", "java..", "jakarta.persistence..")
			.allowEmptyShould(true);
	}

	static ArchRule layersRespectDependencyDirection(String contextPackage) {
		return layeredArchitecture().consideringOnlyDependenciesInLayers()
			.withOptionalLayers(true)
			.layer("Domain").definedBy(contextPackage + ".domain..")
			.layer("Application").definedBy(contextPackage + ".application..")
			.layer("Infrastructure").definedBy(contextPackage + ".infrastructure..")
			.layer("Api").definedBy(contextPackage + ".api..")
			.whereLayer("Api").mayNotBeAccessedByAnyLayer()
			.whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
			.whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure", "Api");
	}

	static ArchRule contextDoesNotDependOn(String contextPackage, String otherContextPackage) {
		return noClasses().that().resideInAPackage(contextPackage + "..")
			.should().dependOnClassesThat().resideInAPackage(otherContextPackage + "..")
			.allowEmptyShould(true);
	}

}
