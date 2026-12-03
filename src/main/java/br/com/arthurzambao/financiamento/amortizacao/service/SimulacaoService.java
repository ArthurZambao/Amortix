package br.com.arthurzambao.financiamento.amortizacao.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraAmortizacao;
import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraFactory;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.amortizacao.dto.SimulacaoRequisicao;
import br.com.arthurzambao.financiamento.amortizacao.dto.SimulacaoResposta;
import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;

@Service
public class SimulacaoService {

	private final CalculadoraFactory calculadoraFactory;

	public SimulacaoService(CalculadoraFactory calculadoraFactory) {
		this.calculadoraFactory = calculadoraFactory;
	}

	public SimulacaoResposta simular(SimulacaoRequisicao requisicao) {
		CalculadoraAmortizacao calculadora = calculadoraFactory.obter(requisicao.sistema());
		List<ParcelaCalculada> parcelas = calculadora.calcular(
				requisicao.valor(), requisicao.prazoEmMeses(), requisicao.taxaMensal());

		BigDecimal totalJuros = parcelas.stream()
				.map(ParcelaCalculada::valorJuros)
				.reduce(ConfiguracaoMonetaria.zero(), BigDecimal::add);
		BigDecimal totalGeral = parcelas.stream()
				.map(ParcelaCalculada::valorTotal)
				.reduce(ConfiguracaoMonetaria.zero(), BigDecimal::add);

		return new SimulacaoResposta(
				ConfiguracaoMonetaria.monetario(requisicao.valor()),
				requisicao.prazoEmMeses(),
				ConfiguracaoMonetaria.taxa(requisicao.taxaMensal()),
				requisicao.sistema(),
				parcelas,
				ConfiguracaoMonetaria.monetario(totalJuros),
				ConfiguracaoMonetaria.monetario(totalGeral));
	}
}
