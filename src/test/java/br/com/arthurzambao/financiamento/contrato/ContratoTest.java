package br.com.arthurzambao.financiamento.contrato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraSac;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.compartilhado.excecao.TransicaoInvalidaException;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;

class ContratoTest {

	@Test
	void deveCriarContratoAtivoComParcelas() {
		Contrato contrato = criarContrato();
		assertEquals(SituacaoContrato.ATIVO, contrato.getSituacao());
		assertEquals(12, contrato.getParcelas().size());
	}

	@Test
	void devePermitirTransicaoAtivoParaInadimplente() {
		Contrato contrato = criarContrato();
		contrato.marcarInadimplente();
		assertEquals(SituacaoContrato.INADIMPLENTE, contrato.getSituacao());
	}

	@Test
	void deveRejeitarTransicaoDeQuitado() {
		Contrato contrato = criarContrato();
		contrato.quitar();
		assertThrows(TransicaoInvalidaException.class, contrato::marcarInadimplente);
	}

	@Test
	void deveCancelarContratoSemPagamentos() {
		Contrato contrato = criarContrato();
		contrato.cancelar();
		assertEquals(SituacaoContrato.CANCELADO, contrato.getSituacao());
	}

	private Contrato criarContrato() {
		Cliente cliente = new Cliente("Ana Silva", "12345678901", "ana@email.com", LocalDate.of(1990, 1, 1));
		List<ParcelaCalculada> parcelas = new CalculadoraSac().calcular(
				new BigDecimal("12000.00"), 12, new BigDecimal("0.01"));
		return Contrato.criar(cliente, new BigDecimal("12000.00"), new BigDecimal("0.01"), 12,
				SistemaAmortizacao.SAC, LocalDate.now(), parcelas);
	}
}
