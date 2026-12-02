package br.com.arthurzambao.financiamento.amortizacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraSac;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;

class CalculadoraSacTest {

	private CalculadoraSac calculadora;

	@BeforeEach
	void setUp() {
		calculadora = new CalculadoraSac();
	}

	@ParameterizedTest(name = "SAC valor={0} prazo={1} taxa={2}")
	@MethodSource("cenariosSac")
	void deveGerarParcelasComAmortizacaoConstanteESomaDePrincipalIgualAoValor(
			BigDecimal valor, int prazo, BigDecimal taxa) {
		List<ParcelaCalculada> parcelas = calculadora.calcular(valor, prazo, taxa);

		assertEquals(prazo, parcelas.size());

		BigDecimal somaPrincipal = parcelas.stream()
				.map(ParcelaCalculada::valorPrincipal)
				.reduce(ConfiguracaoMonetaria.zero(), BigDecimal::add);

		assertEquals(0, ConfiguracaoMonetaria.monetario(valor).compareTo(ConfiguracaoMonetaria.monetario(somaPrincipal)));

		if (prazo > 1) {
			assertTrue(parcelas.get(0).valorTotal().compareTo(parcelas.get(prazo - 1).valorTotal()) > 0);
		}
	}

	@Test
	void deveColocarDiferencaDeCentavosNaUltimaParcela() {
		BigDecimal valor = new BigDecimal("10000.00");
		List<ParcelaCalculada> parcelas = calculadora.calcular(valor, 3, new BigDecimal("0.01"));

		BigDecimal somaPrincipal = parcelas.stream()
				.map(ParcelaCalculada::valorPrincipal)
				.reduce(ConfiguracaoMonetaria.zero(), BigDecimal::add);

		assertEquals(ConfiguracaoMonetaria.monetario(valor), ConfiguracaoMonetaria.monetario(somaPrincipal));
		assertEquals(3, parcelas.get(2).numero());
	}

	@Test
	void deveCalcularPrimeiraParcelaConhecida() {
		List<ParcelaCalculada> parcelas = calculadora.calcular(
				new BigDecimal("12000.00"), 12, new BigDecimal("0.010000"));

		ParcelaCalculada primeira = parcelas.get(0);
		assertEquals(new BigDecimal("1000.00"), primeira.valorPrincipal());
		assertEquals(new BigDecimal("120.00"), primeira.valorJuros());
		assertEquals(new BigDecimal("1120.00"), primeira.valorTotal());
	}

	static Stream<Arguments> cenariosSac() {
		return Stream.of(
				Arguments.of(new BigDecimal("10000.00"), 10, new BigDecimal("0.01")),
				Arguments.of(new BigDecimal("50000.00"), 24, new BigDecimal("0.015")),
				Arguments.of(new BigDecimal("12345.67"), 7, new BigDecimal("0.02")));
	}
}
