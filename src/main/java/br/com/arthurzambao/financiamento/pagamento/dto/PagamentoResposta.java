package br.com.arthurzambao.financiamento.pagamento.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento;

public record PagamentoResposta(
		UUID id,
		UUID parcelaId,
		BigDecimal valor,
		TipoPagamento tipo,
		Instant dataPagamento,
		String chaveIdempotencia) {
}
