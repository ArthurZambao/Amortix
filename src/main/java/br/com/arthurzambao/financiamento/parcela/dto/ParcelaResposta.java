package br.com.arthurzambao.financiamento.parcela.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;

public record ParcelaResposta(
		UUID id,
		Integer numero,
		LocalDate dataVencimento,
		BigDecimal valorPrincipal,
		BigDecimal valorJuros,
		BigDecimal valorTotal,
		BigDecimal valorPago,
		BigDecimal valorMulta,
		BigDecimal valorJurosMora,
		SituacaoParcela situacao,
		LocalDate dataPagamento) {
}
