package br.com.brunolpaschoal.operacoes.archfixtures.trading.application;

import br.com.brunolpaschoal.operacoes.archfixtures.trading.infrastructure.InfrastructureSample;

/**
 * Violates the architecture on purpose: application must not depend on infrastructure.
 */
public class ApplicationDependingOnInfrastructure {

	private InfrastructureSample infrastructureSample;

}
