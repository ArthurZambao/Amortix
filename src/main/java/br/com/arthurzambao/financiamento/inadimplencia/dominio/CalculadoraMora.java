package br.com.arthurzambao.financiamento.inadimplencia.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;

public class CalculadoraMora {

	private final BigDecimal percentualMulta;
	private final BigDecimal percentualJurosMensal;

	public CalculadoraMora(BigDecimal percentualMulta, BigDecimal percentualJurosMensal) {
		this.percentualMulta = percentualMulta;
		this.percentualJurosMensal = percentualJurosMensal;
	}

	public ResultadoMora calcular(Parcela parcela, LocalDate dataReferencia) {
		long diasAtraso = ChronoUnit.DAYS.between(parcela.getDataVencimento(), dataReferencia);
		if (diasAtraso <= 0) {
			return new ResultadoMora(ConfiguracaoMonetaria.zero(), ConfiguracaoMonetaria.zero(), 0);
		}

		BigDecimal base = ConfiguracaoMonetaria.monetario(parcela.getValorTotal().subtract(parcela.getValorPago())
				.max(ConfiguracaoMonetaria.zero()));
		BigDecimal multa = ConfiguracaoMonetaria.monetario(base.multiply(percentualMulta));
		BigDecimal jurosDiario = percentualJurosMensal.divide(BigDecimal.valueOf(30), 10, RoundingMode.HALF_EVEN);
		BigDecimal jurosMora = ConfiguracaoMonetaria.monetario(
				base.multiply(jurosDiario).multiply(BigDecimal.valueOf(diasAtraso)));

		return new ResultadoMora(multa, jurosMora, diasAtraso);
	}

	public record ResultadoMora(BigDecimal multa, BigDecimal jurosMora, long diasAtraso) {
	}
}
