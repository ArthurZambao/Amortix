package br.com.arthurzambao.financiamento.parcela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraSac;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.compartilhado.excecao.ParcelaJaPagaException;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;

class ParcelaTest {

	private Contrato contrato;

	@BeforeEach
	void setUp() {
		Cliente cliente = new Cliente("Ana", "12345678901", "ana@email.com", LocalDate.of(1990, 1, 1));
		List<ParcelaCalculada> calculadas = new CalculadoraSac().calcular(
				new BigDecimal("12000.00"), 12, new BigDecimal("0.01"));
		contrato = Contrato.criar(cliente, new BigDecimal("12000.00"), new BigDecimal("0.01"), 12,
				SistemaAmortizacao.SAC, LocalDate.now(), calculadas);
	}

	@Test
	void devePagarParcelaTotalmente() {
		Parcela parcela = contrato.getParcelas().get(0);
		var resultado = parcela.registrarPagamento(parcela.getValorTotal(), TipoPagamento.TOTAL, LocalDate.now());

		assertEquals(SituacaoParcela.PAGA, parcela.getSituacao());
		assertEquals(TipoPagamento.TOTAL, resultado.tipo());
	}

	@Test
	void deveManterParcelaPendenteEmPagamentoParcial() {
		Parcela parcela = contrato.getParcelas().get(0);
		BigDecimal metade = parcela.getValorTotal().divide(new BigDecimal("2"));
		parcela.registrarPagamento(metade, TipoPagamento.PARCIAL, LocalDate.now());

		assertEquals(SituacaoParcela.PENDENTE, parcela.getSituacao());
		assertEquals(0, metade.compareTo(parcela.getValorPago()));
	}

	@Test
	void deveRejeitarPagamentoDeParcelaJaPaga() {
		Parcela parcela = contrato.getParcelas().get(0);
		parcela.registrarPagamento(parcela.getValorTotal(), TipoPagamento.TOTAL, LocalDate.now());

		assertThrows(ParcelaJaPagaException.class,
				() -> parcela.registrarPagamento(new BigDecimal("10.00"), TipoPagamento.TOTAL, LocalDate.now()));
	}
}
