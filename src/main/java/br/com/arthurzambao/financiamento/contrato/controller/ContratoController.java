package br.com.arthurzambao.financiamento.contrato.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;
import br.com.arthurzambao.financiamento.contrato.dto.ContratacaoRequisicao;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoFiltro;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoResposta;
import br.com.arthurzambao.financiamento.contrato.service.ContratoService;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/contratos")
public class ContratoController {

	private final ContratoService contratoService;

	public ContratoController(ContratoService contratoService) {
		this.contratoService = contratoService;
	}

	@PostMapping
	public ResponseEntity<ContratoResposta> contratar(@Valid @RequestBody ContratacaoRequisicao requisicao) {
		return ResponseEntity.status(HttpStatus.CREATED).body(contratoService.contratar(requisicao));
	}

	@GetMapping
	public Page<ContratoResposta> listar(
			@RequestParam(required = false) UUID clienteId,
			@RequestParam(required = false) SituacaoContrato situacao,
			Pageable pageable) {
		return contratoService.listar(new ContratoFiltro(clienteId, situacao), pageable);
	}

	@GetMapping("/{id}")
	public ContratoResposta buscar(@PathVariable UUID id) {
		return contratoService.buscarPorId(id);
	}

	@GetMapping("/{id}/parcelas")
	public List<ParcelaResposta> listarParcelas(@PathVariable UUID id) {
		return contratoService.listarParcelas(id);
	}

	@PostMapping("/{id}/cancelamento")
	public ContratoResposta cancelar(@PathVariable UUID id) {
		return contratoService.cancelar(id);
	}
}
