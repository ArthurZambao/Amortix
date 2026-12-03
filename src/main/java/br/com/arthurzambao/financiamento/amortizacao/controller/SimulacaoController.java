package br.com.arthurzambao.financiamento.amortizacao.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.arthurzambao.financiamento.amortizacao.dto.SimulacaoRequisicao;
import br.com.arthurzambao.financiamento.amortizacao.dto.SimulacaoResposta;
import br.com.arthurzambao.financiamento.amortizacao.service.SimulacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/simulacoes")
public class SimulacaoController {

	private final SimulacaoService simulacaoService;

	public SimulacaoController(SimulacaoService simulacaoService) {
		this.simulacaoService = simulacaoService;
	}

	@PostMapping
	public SimulacaoResposta simular(@Valid @RequestBody SimulacaoRequisicao requisicao) {
		return simulacaoService.simular(requisicao);
	}
}
