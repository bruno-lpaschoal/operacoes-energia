package br.com.brunolpaschoal.operacoes_energia;

import org.springframework.boot.SpringApplication;

public class TestOperacoesEnergiaApplication {

	public static void main(String[] args) {
		SpringApplication.from(OperacoesEnergiaApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
