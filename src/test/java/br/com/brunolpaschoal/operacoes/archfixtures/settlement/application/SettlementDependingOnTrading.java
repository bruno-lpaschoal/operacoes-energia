package br.com.brunolpaschoal.operacoes.archfixtures.settlement.application;

import br.com.brunolpaschoal.operacoes.archfixtures.trading.application.ApplicationSample;

/**
 * Violates the architecture on purpose: settlement must not depend on trading.
 */
public class SettlementDependingOnTrading {

	private ApplicationSample applicationSample;

}
