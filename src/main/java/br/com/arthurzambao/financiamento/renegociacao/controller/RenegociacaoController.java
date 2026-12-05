package br.com.arthurzambao.financiamento.renegociacao.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.arthurzambao.financiamento.renegociacao.dto.QuitacaoResposta;
import br.com.arthurzambao.financiamento.renegociacao.dto.RenegociacaoRequisicao;
import br.com.arthurzambao.financiamento.renegociacao.dto.RenegociacaoResposta;
import br.com.arthurzambao.financiamento.renegociacao.service.RenegociacaoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contratos")
public class RenegociacaoController {

	private final RenegociacaoService renegociacaoService;

	public RenegociacaoController(RenegociacaoService renegociacaoService) {
		this.renegociacaoService = renegociacaoService;
	}

	@PostMapping("/{id}/quitacao")
	public QuitacaoResposta quitar(@PathVariable UUID id) {
		return renegociacaoService.quitar(id);
	}

	@PostMapping("/{id}/renegociacao")
	public RenegociacaoResposta renegociar(
			@PathVariable UUID id,
			@Valid @RequestBody RenegociacaoRequisicao requisicao) {
		return renegociacaoService.renegociar(id, requisicao);
	}
}
