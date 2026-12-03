package br.com.arthurzambao.financiamento.contrato.dto;

import java.util.UUID;

import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;

public record ContratoFiltro(
		UUID clienteId,
		SituacaoContrato situacao) {
}
