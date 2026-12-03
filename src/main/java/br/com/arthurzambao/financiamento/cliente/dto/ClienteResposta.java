package br.com.arthurzambao.financiamento.cliente.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ClienteResposta(
		UUID id,
		String nome,
		String cpf,
		String email,
		LocalDate dataNascimento,
		Instant criadoEm) {
}
