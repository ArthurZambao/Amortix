package br.com.arthurzambao.financiamento.amortizacao.dominio;

import java.util.EnumMap;
import java.util.Map;

public class CalculadoraFactory {

	private final Map<SistemaAmortizacao, CalculadoraAmortizacao> calculadoras;

	public CalculadoraFactory() {
		this.calculadoras = new EnumMap<>(SistemaAmortizacao.class);
		this.calculadoras.put(SistemaAmortizacao.SAC, new CalculadoraSac());
		this.calculadoras.put(SistemaAmortizacao.PRICE, new CalculadoraPrice());
	}

	public CalculadoraAmortizacao obter(SistemaAmortizacao sistema) {
		CalculadoraAmortizacao calculadora = calculadoras.get(sistema);
		if (calculadora == null) {
			throw new IllegalArgumentException("Sistema de amortizacao nao suportado: " + sistema);
		}
		return calculadora;
	}
}
