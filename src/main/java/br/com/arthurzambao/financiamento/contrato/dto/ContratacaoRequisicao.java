package br.com.arthurzambao.financiamento.contrato.dto;

import java.math.BigDecimal;
import java.util.UUID;

import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ContratacaoRequisicao(
		@NotNull UUID clienteId,
		@NotNull @Positive BigDecimal valor,
		@NotNull @Min(1) Integer prazoEmMeses,
		@NotNull @Positive BigDecimal taxaMensal,
		@NotNull SistemaAmortizacao sistema) {
}
