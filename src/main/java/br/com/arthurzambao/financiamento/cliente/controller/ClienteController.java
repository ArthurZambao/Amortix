package br.com.arthurzambao.financiamento.cliente.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.arthurzambao.financiamento.cliente.dto.ClienteRequisicao;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteResposta;
import br.com.arthurzambao.financiamento.cliente.service.ClienteService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/clientes")
public class ClienteController {

	private final ClienteService clienteService;

	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	@PostMapping
	public ResponseEntity<ClienteResposta> cadastrar(@Valid @RequestBody ClienteRequisicao requisicao) {
		return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.cadastrar(requisicao));
	}

	@GetMapping("/{id}")
	public ClienteResposta buscar(@PathVariable UUID id) {
		return clienteService.buscarPorId(id);
	}
}
