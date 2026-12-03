package br.com.arthurzambao.financiamento.cliente.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequisicao(
		@NotBlank @Size(max = 150) String nome,
		@NotBlank @Pattern(regexp = "\\d{11}", message = "cpf deve conter 11 digitos") String cpf,
		@NotBlank @Email @Size(max = 150) String email,
		@NotNull @Past LocalDate dataNascimento) {
}
