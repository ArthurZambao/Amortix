package br.com.arthurzambao.financiamento.seguranca.dto;

public record TokenResposta(
		String accessToken,
		String tokenType,
		long expiresIn) {
}
