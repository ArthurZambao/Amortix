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

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraPrice;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;

class CalculadoraPriceTest {

	private CalculadoraPrice calculadora;

	@BeforeEach
	void setUp() {
		calculadora = new CalculadoraPrice();
	}

	@ParameterizedTest(name = "Price valor={0} prazo={1} taxa={2}")
	@MethodSource("cenariosPrice")
	void deveGerarParcelasComSomaDePrincipalIgualAoValor(
			BigDecimal valor, int prazo, BigDecimal taxa) {
		List<ParcelaCalculada> parcelas = calculadora.calcular(valor, prazo, taxa);

		assertEquals(prazo, parcelas.size());

		BigDecimal somaPrincipal = parcelas.stream()
				.map(ParcelaCalculada::valorPrincipal)
				.reduce(ConfiguracaoMonetaria.zero(), BigDecimal::add);

		assertEquals(0, ConfiguracaoMonetaria.monetario(valor).compareTo(ConfiguracaoMonetaria.monetario(somaPrincipal)));
	}

	@Test
	void deveManterParcelasIntermediariasConstantes() {
		List<ParcelaCalculada> parcelas = calculadora.calcular(
				new BigDecimal("10000.00"), 12, new BigDecimal("0.01"));

		BigDecimal parcelaEsperada = parcelas.get(0).valorTotal();
		for (int i = 0; i < parcelas.size() - 1; i++) {
			assertEquals(parcelaEsperada, parcelas.get(i).valorTotal());
		}
	}

	@Test
	void deveAumentarAmortizacaoAoLongoDoPrazo() {
		List<ParcelaCalculada> parcelas = calculadora.calcular(
				new BigDecimal("10000.00"), 12, new BigDecimal("0.01"));

		assertTrue(parcelas.get(0).valorPrincipal().compareTo(parcelas.get(parcelas.size() - 1).valorPrincipal()) < 0);
	}

	static Stream<Arguments> cenariosPrice() {
		return Stream.of(
				Arguments.of(new BigDecimal("10000.00"), 12, new BigDecimal("0.01")),
				Arguments.of(new BigDecimal("25000.00"), 36, new BigDecimal("0.012")),
				Arguments.of(new BigDecimal("9999.99"), 5, new BigDecimal("0.02")));
	}
}
