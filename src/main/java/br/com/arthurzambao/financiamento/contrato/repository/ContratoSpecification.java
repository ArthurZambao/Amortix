package br.com.arthurzambao.financiamento.contrato.repository;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;

public final class ContratoSpecification {

	private ContratoSpecification() {
	}

	public static Specification<Contrato> comClienteId(UUID clienteId) {
		return (root, query, cb) -> clienteId == null
				? cb.conjunction()
				: cb.equal(root.get("cliente").get("id"), clienteId);
	}

	public static Specification<Contrato> comSituacao(SituacaoContrato situacao) {
		return (root, query, cb) -> situacao == null
				? cb.conjunction()
				: cb.equal(root.get("situacao"), situacao);
	}

	public static Specification<Contrato> comFiltros(UUID clienteId, SituacaoContrato situacao) {
		return Specification.where(comClienteId(clienteId)).and(comSituacao(situacao));
	}
}
