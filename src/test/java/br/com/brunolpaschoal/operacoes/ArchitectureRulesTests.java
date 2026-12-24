package br.com.brunolpaschoal.operacoes;

import br.com.brunolpaschoal.operacoes.archfixtures.settlement.application.SettlementDependingOnTrading;
import br.com.brunolpaschoal.operacoes.archfixtures.trading.api.ApiDependingOnInfrastructure;
import br.com.brunolpaschoal.operacoes.archfixtures.trading.application.ApplicationDependingOnApi;
import br.com.brunolpaschoal.operacoes.archfixtures.trading.application.ApplicationDependingOnInfrastructure;
import br.com.brunolpaschoal.operacoes.archfixtures.trading.application.TradingDependingOnSettlement;
import br.com.brunolpaschoal.operacoes.archfixtures.trading.domain.DomainDependingOnApplication;
import br.com.brunolpaschoal.operacoes.archfixtures.trading.domain.DomainDependingOnSpring;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves that each rule in {@link ArchitectureRules} detects violations, using fixture classes
 * that break the architecture on purpose.
 */
class ArchitectureRulesTests {

	private static final String FIXTURES = "br.com.brunolpaschoal.operacoes.archfixtures";

	private static final String TRADING = FIXTURES + ".trading";

	private static final String SETTLEMENT = FIXTURES + ".settlement";

	private static final JavaClasses CLASSES = new ClassFileImporter().importPackages(FIXTURES);

	@Test
	void domainRuleDetectsDependencyOnSpring() {
		assertViolationDetected(ArchitectureRules.domainDependsOnlyOnJdkAndJpa(TRADING),
				DomainDependingOnSpring.class);
	}

	@Test
	void domainRuleDetectsDependencyOnApplication() {
		assertViolationDetected(ArchitectureRules.domainDependsOnlyOnJdkAndJpa(TRADING),
				DomainDependingOnApplication.class);
	}

	@Test
	void layerRuleDetectsDomainDependingOnApplication() {
		assertViolationDetected(ArchitectureRules.layersRespectDependencyDirection(TRADING),
				DomainDependingOnApplication.class);
	}

	@Test
	void layerRuleDetectsApiDependingOnInfrastructure() {
		assertViolationDetected(ArchitectureRules.layersRespectDependencyDirection(TRADING),
				ApiDependingOnInfrastructure.class);
	}

	@Test
	void layerRuleDetectsApplicationDependingOnInfrastructure() {
		assertViolationDetected(ArchitectureRules.layersRespectDependencyDirection(TRADING),
				ApplicationDependingOnInfrastructure.class);
	}

	@Test
	void layerRuleDetectsApplicationDependingOnApi() {
		assertViolationDetected(ArchitectureRules.layersRespectDependencyDirection(TRADING),
				ApplicationDependingOnApi.class);
	}

	@Test
	void contextRuleDetectsTradingDependingOnSettlement() {
		assertViolationDetected(ArchitectureRules.contextDoesNotDependOn(TRADING, SETTLEMENT),
				TradingDependingOnSettlement.class);
	}

	@Test
	void contextRuleDetectsSettlementDependingOnTrading() {
		assertViolationDetected(ArchitectureRules.contextDoesNotDependOn(SETTLEMENT, TRADING),
				SettlementDependingOnTrading.class);
	}

	private static void assertViolationDetected(ArchRule rule, Class<?> violatingClass) {
		EvaluationResult result = rule.evaluate(CLASSES);

		assertThat(result.hasViolation()).isTrue();
		assertThat(result.getFailureReport().getDetails())
			.anyMatch(detail -> detail.contains(violatingClass.getName()));
	}

}
