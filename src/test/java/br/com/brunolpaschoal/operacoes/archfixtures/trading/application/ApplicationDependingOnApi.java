package br.com.brunolpaschoal.operacoes.archfixtures.trading.application;

import br.com.brunolpaschoal.operacoes.archfixtures.trading.api.ApiSample;

/**
 * Violates the architecture on purpose: application must not depend on api.
 */
public class ApplicationDependingOnApi {

	private ApiSample apiSample;

}
