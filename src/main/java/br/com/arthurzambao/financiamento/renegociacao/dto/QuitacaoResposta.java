package br.com.arthurzambao.financiamento.renegociacao.dto;

import java.math.BigDecimal;
import java.util.UUID;

import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;

public record QuitacaoResposta(
		UUID contratoId,
		BigDecimal valorQuitacao,
		SituacaoContrato situacao) {
}
