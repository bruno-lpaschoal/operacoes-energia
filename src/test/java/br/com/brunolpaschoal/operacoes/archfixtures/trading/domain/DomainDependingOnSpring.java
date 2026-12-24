package br.com.brunolpaschoal.operacoes.archfixtures.trading.domain;

import org.springframework.context.ApplicationContext;

/**
 * Violates the architecture on purpose: domain must not depend on Spring.
 */
public class DomainDependingOnSpring {

	private ApplicationContext applicationContext;

}
