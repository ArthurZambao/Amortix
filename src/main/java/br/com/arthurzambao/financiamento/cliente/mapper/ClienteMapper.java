package br.com.arthurzambao.financiamento.cliente.mapper;

import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteRequisicao;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteResposta;

public final class ClienteMapper {

	private ClienteMapper() {
	}

	public static Cliente paraEntidade(ClienteRequisicao requisicao) {
		return new Cliente(
				requisicao.nome(),
				requisicao.cpf(),
				requisicao.email(),
				requisicao.dataNascimento());
	}

	public static ClienteResposta paraResposta(Cliente cliente) {
		return new ClienteResposta(
				cliente.getId(),
				cliente.getNome(),
				cliente.getCpf(),
				cliente.getEmail(),
				cliente.getDataNascimento(),
				cliente.getCriadoEm());
	}
}
