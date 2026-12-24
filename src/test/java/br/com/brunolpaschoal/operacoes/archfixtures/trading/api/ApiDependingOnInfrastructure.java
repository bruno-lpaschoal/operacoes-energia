package br.com.brunolpaschoal.operacoes.archfixtures.trading.api;

import br.com.brunolpaschoal.operacoes.archfixtures.trading.infrastructure.InfrastructureSample;

/**
 * Violates the architecture on purpose: api must not depend on infrastructure.
 */
public class ApiDependingOnInfrastructure {

	private InfrastructureSample infrastructureSample;

}
