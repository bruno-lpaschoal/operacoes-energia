package br.com.brunolpaschoal.operacoes.archfixtures.trading.application;

import br.com.brunolpaschoal.operacoes.archfixtures.settlement.application.SettlementSample;

/**
 * Violates the architecture on purpose: trading must not depend on settlement.
 */
public class TradingDependingOnSettlement {

	private SettlementSample settlementSample;

}
