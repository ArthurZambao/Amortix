package br.com.arthurzambao.financiamento.renegociacao.dto;

import java.math.BigDecimal;

import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RenegociacaoRequisicao(
		@NotNull @Min(1) Integer novoPrazoEmMeses,
		@NotNull @Positive BigDecimal novaTaxaMensal,
		@NotNull SistemaAmortizacao sistema) {
}
