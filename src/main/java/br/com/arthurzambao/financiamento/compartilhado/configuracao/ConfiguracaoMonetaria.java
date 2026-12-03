package br.com.arthurzambao.financiamento.compartilhado.configuracao;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Unico ponto de definicao de escala e arredondamento monetario.
 */
public final class ConfiguracaoMonetaria {

	public static final int ESCALA_MONETARIA = 2;
	public static final int ESCALA_TAXA = 6;
	public static final RoundingMode ARREDONDAMENTO = RoundingMode.HALF_EVEN;

	private ConfiguracaoMonetaria() {
	}

	public static BigDecimal monetario(BigDecimal valor) {
		return valor.setScale(ESCALA_MONETARIA, ARREDONDAMENTO);
	}

	public static BigDecimal taxa(BigDecimal valor) {
		return valor.setScale(ESCALA_TAXA, ARREDONDAMENTO);
	}

	public static BigDecimal zero() {
		return BigDecimal.ZERO.setScale(ESCALA_MONETARIA, ARREDONDAMENTO);
	}
}
