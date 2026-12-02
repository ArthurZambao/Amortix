package br.com.arthurzambao.financiamento.compartilhado.configuracao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraFactory;

@Configuration
public class AmortizacaoConfiguracao {

	@Bean
	public CalculadoraFactory calculadoraFactory() {
		return new CalculadoraFactory();
	}
}
