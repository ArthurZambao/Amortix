package br.com.arthurzambao.financiamento.amortizacao.dto;

import java.math.BigDecimal;
import java.util.List;

import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;

public record SimulacaoResposta(
		BigDecimal valor,
		Integer prazoEmMeses,
		BigDecimal taxaMensal,
		SistemaAmortizacao sistema,
		List<ParcelaCalculada> parcelas,
		BigDecimal totalJuros,
		BigDecimal totalGeral) {
}
