package br.com.arthurzambao.financiamento.contrato.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;

public record ContratoResposta(
		UUID id,
		UUID clienteId,
		BigDecimal valorContratado,
		BigDecimal taxaMensal,
		Integer prazoEmMeses,
		SistemaAmortizacao sistemaAmortizacao,
		BigDecimal saldoDevedor,
		SituacaoContrato situacao,
		LocalDate dataContratacao,
		Instant criadoEm,
		List<ParcelaResposta> parcelas) {
}
