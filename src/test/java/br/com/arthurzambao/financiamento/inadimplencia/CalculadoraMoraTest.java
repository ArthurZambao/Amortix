package br.com.arthurzambao.financiamento.inadimplencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraSac;
import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.inadimplencia.dominio.CalculadoraMora;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;

class CalculadoraMoraTest {

	private CalculadoraMora calculadora;
	private Parcela parcela;

	@BeforeEach
	void setUp() {
		calculadora = new CalculadoraMora(new BigDecimal("0.02"), new BigDecimal("0.01"));
		Cliente cliente = new Cliente("Ana", "12345678901", "ana@email.com", LocalDate.of(1990, 1, 1));
		Contrato contrato = Contrato.criar(cliente, new BigDecimal("12000.00"), new BigDecimal("0.01"), 12,
				SistemaAmortizacao.SAC, LocalDate.of(2024, 1, 1),
				new CalculadoraSac().calcular(new BigDecimal("12000.00"), 12, new BigDecimal("0.01")));
		parcela = contrato.getParcelas().get(0);
	}

	@Test
	void deveRetornarZeroQuandoNaoHaAtraso() {
		var resultado = calculadora.calcular(parcela, parcela.getDataVencimento());
		assertEquals(0, resultado.diasAtraso());
		assertEquals(0, BigDecimal.ZERO.compareTo(resultado.multa()));
	}

	@Test
	void deveCalcularMultaEJurosPorDiasDeAtraso() {
		LocalDate referencia = parcela.getDataVencimento().plusDays(30);
		var resultado = calculadora.calcular(parcela, referencia);

		assertEquals(30, resultado.diasAtraso());
		assertTrue(resultado.multa().signum() > 0);
		assertTrue(resultado.jurosMora().signum() > 0);
		assertEquals(new BigDecimal("22.40"), resultado.multa());
	}
}
