package br.com.arthurzambao.financiamento.cliente.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteRequisicao;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteResposta;
import br.com.arthurzambao.financiamento.cliente.mapper.ClienteMapper;
import br.com.arthurzambao.financiamento.cliente.repository.ClienteRepository;
import br.com.arthurzambao.financiamento.compartilhado.excecao.NegocioException;
import br.com.arthurzambao.financiamento.compartilhado.excecao.RecursoNaoEncontradoException;

@Service
public class ClienteService {

	private final ClienteRepository clienteRepository;

	public ClienteService(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	@Transactional
	public ClienteResposta cadastrar(ClienteRequisicao requisicao) {
		if (clienteRepository.existsByCpf(requisicao.cpf())) {
			throw new NegocioException("CPF duplicado", "Ja existe cliente com o CPF informado");
		}
		if (clienteRepository.existsByEmail(requisicao.email())) {
			throw new NegocioException("Email duplicado", "Ja existe cliente com o email informado");
		}
		Cliente salvo = clienteRepository.save(ClienteMapper.paraEntidade(requisicao));
		return ClienteMapper.paraResposta(salvo);
	}

	@Transactional(readOnly = true)
	public ClienteResposta buscarPorId(UUID id) {
		return ClienteMapper.paraResposta(buscarEntidade(id));
	}

	@Transactional(readOnly = true)
	public Cliente buscarEntidade(UUID id) {
		return clienteRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Cliente nao encontrado: " + id));
	}
}
