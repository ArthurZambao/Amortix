package br.com.arthurzambao.financiamento.inadimplencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteRequisicao;
import br.com.arthurzambao.financiamento.cliente.service.ClienteService;
import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;
import br.com.arthurzambao.financiamento.contrato.dto.ContratacaoRequisicao;
import br.com.arthurzambao.financiamento.contrato.service.ContratoService;
import br.com.arthurzambao.financiamento.inadimplencia.service.InadimplenciaService;
import br.com.arthurzambao.financiamento.infra.BaseIntegracaoIT;
import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;
import br.com.arthurzambao.financiamento.parcela.repository.ParcelaRepository;

class InadimplenciaJobIT extends BaseIntegracaoIT {

	@Autowired
	private ClienteService clienteService;
	@Autowired
	private ContratoService contratoService;
	@Autowired
	private InadimplenciaService inadimplenciaService;
	@Autowired
	private ParcelaRepository parcelaRepository;

	@Test
	void deveMarcarParcelasVencidasComoAtrasadas() {
		var cliente = clienteService.cadastrar(new ClienteRequisicao(
				"Cliente Mora",
				"11122233344",
				"mora@email.com",
				LocalDate.of(1980, 1, 1)));

		var contrato = contratoService.contratar(new ContratacaoRequisicao(
				cliente.id(),
				new BigDecimal("6000.00"),
				6,
				new BigDecimal("0.01"),
				SistemaAmortizacao.SAC));

		int processadas = inadimplenciaService.processar(LocalDate.now().plusMonths(2));
		assertTrue(processadas >= 1);

		var parcela = parcelaRepository.findByContratoIdOrderByNumeroAsc(contrato.id()).get(0);
		assertEquals(SituacaoParcela.ATRASADA, parcela.getSituacao());
		assertTrue(parcela.getValorMulta().signum() > 0);

		var atualizado = contratoService.buscarPorId(contrato.id());
		assertEquals(SituacaoContrato.INADIMPLENTE, atualizado.situacao());
	}
}
