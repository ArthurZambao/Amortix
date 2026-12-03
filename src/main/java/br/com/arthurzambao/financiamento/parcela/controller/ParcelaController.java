package br.com.arthurzambao.financiamento.parcela.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoRequisicao;
import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoResposta;
import br.com.arthurzambao.financiamento.pagamento.service.PagamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/parcelas")
public class ParcelaController {

	private final PagamentoService pagamentoService;

	public ParcelaController(PagamentoService pagamentoService) {
		this.pagamentoService = pagamentoService;
	}

	@PostMapping("/{id}/pagamentos")
	public ResponseEntity<PagamentoResposta> pagar(
			@PathVariable UUID id,
			@RequestHeader("Idempotency-Key") String chaveIdempotencia,
			@Valid @RequestBody PagamentoRequisicao requisicao) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(pagamentoService.pagar(id, chaveIdempotencia, requisicao));
	}

	@GetMapping("/{id}/pagamentos")
	public List<PagamentoResposta> historico(@PathVariable UUID id) {
		return pagamentoService.listarPorParcela(id);
	}
}
