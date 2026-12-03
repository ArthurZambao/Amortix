package br.com.arthurzambao.financiamento;

import org.springframework.boot.SpringApplication;

public class TestFinanciamentoApplication {

	public static void main(String[] args) {
		SpringApplication.from(FinanciamentoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
