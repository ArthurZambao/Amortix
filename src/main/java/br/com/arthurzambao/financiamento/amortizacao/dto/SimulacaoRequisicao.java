package br.com.arthurzambao.financiamento.amortizacao.dto;

import java.math.BigDecimal;

import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SimulacaoRequisicao(
		@NotNull @Positive BigDecimal valor,
		@NotNull @Min(1) Integer prazoEmMeses,
		@NotNull @Positive BigDecimal taxaMensal,
		@NotNull SistemaAmortizacao sistema) {
}
