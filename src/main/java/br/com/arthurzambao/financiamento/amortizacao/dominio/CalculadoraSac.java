package br.com.arthurzambao.financiamento.amortizacao.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;

/**
 * Sistema de Amortizacao Constante: amortizacao fixa, parcelas decrescentes.
 */
public class CalculadoraSac implements CalculadoraAmortizacao {

	@Override
	public SistemaAmortizacao sistema() {
		return SistemaAmortizacao.SAC;
	}

	@Override
	public List<ParcelaCalculada> calcular(BigDecimal valorContratado, int prazoEmMeses, BigDecimal taxaMensal) {
		validar(valorContratado, prazoEmMeses, taxaMensal);

		BigDecimal valor = ConfiguracaoMonetaria.monetario(valorContratado);
		BigDecimal taxa = ConfiguracaoMonetaria.taxa(taxaMensal);
		BigDecimal amortizacaoBase = ConfiguracaoMonetaria.monetario(
				valor.divide(BigDecimal.valueOf(prazoEmMeses), ConfiguracaoMonetaria.ESCALA_MONETARIA,
						ConfiguracaoMonetaria.ARREDONDAMENTO));

		List<ParcelaCalculada> parcelas = new ArrayList<>(prazoEmMeses);
		BigDecimal saldo = valor;
		BigDecimal somaPrincipal = ConfiguracaoMonetaria.zero();

		for (int numero = 1; numero <= prazoEmMeses; numero++) {
			BigDecimal juros = ConfiguracaoMonetaria.monetario(saldo.multiply(taxa));
			BigDecimal principal;

			if (numero == prazoEmMeses) {
				principal = ConfiguracaoMonetaria.monetario(valor.subtract(somaPrincipal));
			} else {
				principal = amortizacaoBase;
				somaPrincipal = somaPrincipal.add(principal);
			}

			BigDecimal total = ConfiguracaoMonetaria.monetario(principal.add(juros));
			parcelas.add(new ParcelaCalculada(numero, principal, juros, total));
			saldo = ConfiguracaoMonetaria.monetario(saldo.subtract(principal));
		}

		return List.copyOf(parcelas);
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
