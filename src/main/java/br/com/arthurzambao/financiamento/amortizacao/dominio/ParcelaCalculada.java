package br.com.arthurzambao.financiamento.amortizacao.dominio;

import java.math.BigDecimal;

public record ParcelaCalculada(
		int numero,
		BigDecimal valorPrincipal,
		BigDecimal valorJuros,
		BigDecimal valorTotal) {
}
