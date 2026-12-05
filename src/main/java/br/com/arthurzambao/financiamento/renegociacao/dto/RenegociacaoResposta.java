package br.com.arthurzambao.financiamento.renegociacao.dto;

import java.util.UUID;

import br.com.arthurzambao.financiamento.contrato.dto.ContratoResposta;

public record RenegociacaoResposta(
		UUID contratoOriginalId,
		ContratoResposta novoContrato) {
}
