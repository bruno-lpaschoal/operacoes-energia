package br.com.brunolpaschoal.operacoes.archfixtures.trading.domain;

import br.com.brunolpaschoal.operacoes.archfixtures.trading.application.ApplicationSample;

/**
 * Violates the architecture on purpose: domain must not depend on application.
 */
public class DomainDependingOnApplication {

	private ApplicationSample applicationSample;

}
