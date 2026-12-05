package br.com.arthurzambao.financiamento.pagamento.dto;

import java.math.BigDecimal;

import br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PagamentoRequisicao(
		@NotNull @Positive BigDecimal valor,
		@NotNull TipoPagamento tipo) {
}
