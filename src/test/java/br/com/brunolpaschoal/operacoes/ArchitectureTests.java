package br.com.brunolpaschoal.operacoes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ArchitectureTests {

	private static final String ROOT = "br.com.brunolpaschoal.operacoes";

	private static final String TRADING = ROOT + ".trading";

	private static final String SETTLEMENT = ROOT + ".settlement";

	private static final JavaClasses CLASSES = new ClassFileImporter()
		.withImportOption(new ImportOption.DoNotIncludeTests())
		.importPackages(ROOT);

	@Test
	void layersRespectDependencyDirection() {
		ArchitectureRules.layersRespectDependencyDirection(TRADING).check(CLASSES);
		ArchitectureRules.layersRespectDependencyDirection(SETTLEMENT).check(CLASSES);
	}

	@Test
	void domainDependsOnlyOnJdkAndJpa() {
		ArchitectureRules.domainDependsOnlyOnJdkAndJpa(TRADING).check(CLASSES);
		ArchitectureRules.domainDependsOnlyOnJdkAndJpa(SETTLEMENT).check(CLASSES);
	}

	@Test
	void contextsDoNotDependOnEachOther() {
		ArchitectureRules.contextDoesNotDependOn(TRADING, SETTLEMENT).check(CLASSES);
		ArchitectureRules.contextDoesNotDependOn(SETTLEMENT, TRADING).check(CLASSES);
	}

}
