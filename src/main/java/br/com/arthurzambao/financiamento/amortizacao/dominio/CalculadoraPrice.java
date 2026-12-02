package br.com.arthurzambao.financiamento.amortizacao.dominio;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;

/**
 * Tabela Price: parcela constante, amortizacao crescente.
 */
public class CalculadoraPrice implements CalculadoraAmortizacao {

	private static final MathContext MATH_CONTEXT = new MathContext(16, ConfiguracaoMonetaria.ARREDONDAMENTO);

	@Override
	public SistemaAmortizacao sistema() {
		return SistemaAmortizacao.PRICE;
	}

	@Override
	public List<ParcelaCalculada> calcular(BigDecimal valorContratado, int prazoEmMeses, BigDecimal taxaMensal) {
		validar(valorContratado, prazoEmMeses, taxaMensal);

		BigDecimal valor = ConfiguracaoMonetaria.monetario(valorContratado);
		BigDecimal taxa = ConfiguracaoMonetaria.taxa(taxaMensal);

		BigDecimal parcelaFixa = calcularParcelaFixa(valor, prazoEmMeses, taxa);
		List<ParcelaCalculada> parcelas = new ArrayList<>(prazoEmMeses);
		BigDecimal saldo = valor;
		BigDecimal somaPrincipal = ConfiguracaoMonetaria.zero();

		for (int numero = 1; numero <= prazoEmMeses; numero++) {
			BigDecimal juros = ConfiguracaoMonetaria.monetario(saldo.multiply(taxa));
			BigDecimal principal;
			BigDecimal total;

			if (numero == prazoEmMeses) {
				principal = ConfiguracaoMonetaria.monetario(valor.subtract(somaPrincipal));
				total = ConfiguracaoMonetaria.monetario(principal.add(juros));
			} else {
				total = parcelaFixa;
				principal = ConfiguracaoMonetaria.monetario(total.subtract(juros));
				somaPrincipal = somaPrincipal.add(principal);
			}

			parcelas.add(new ParcelaCalculada(numero, principal, juros, total));
			saldo = ConfiguracaoMonetaria.monetario(saldo.subtract(principal));
		}

		return List.copyOf(parcelas);
	}

	private BigDecimal calcularParcelaFixa(BigDecimal valor, int prazoEmMeses, BigDecimal taxa) {
		if (taxa.signum() == 0) {
			return ConfiguracaoMonetaria.monetario(
					valor.divide(BigDecimal.valueOf(prazoEmMeses), ConfiguracaoMonetaria.ESCALA_MONETARIA,
							ConfiguracaoMonetaria.ARREDONDAMENTO));
		}

		BigDecimal umMaisTaxa = BigDecimal.ONE.add(taxa);
		BigDecimal fator = umMaisTaxa.pow(prazoEmMeses, MATH_CONTEXT);
		BigDecimal numerador = valor.multiply(taxa).multiply(fator);
		BigDecimal denominador = fator.subtract(BigDecimal.ONE);
		return ConfiguracaoMonetaria.monetario(numerador.divide(denominador, MATH_CONTEXT));
	}

	private void validar(BigDecimal valorContratado, int prazoEmMeses, BigDecimal taxaMensal) {
		if (valorContratado == null || valorContratado.signum() <= 0) {
			throw new IllegalArgumentException("Valor contratado deve ser positivo");
		}
		if (prazoEmMeses < 1) {
			throw new IllegalArgumentException("Prazo deve ser no minimo 1 mes");
		}
		if (taxaMensal == null || taxaMensal.signum() < 0) {
			throw new IllegalArgumentException("Taxa mensal nao pode ser negativa");
		}
	}
}
