package br.com.arthurzambao.financiamento.cliente.dominio;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id")
	private UUID id;

	@Column(name = "nome", nullable = false, length = 150)
	private String nome;

	@Column(name = "cpf", nullable = false, length = 11)
	private String cpf;

	@Column(name = "email", nullable = false, length = 150)
	private String email;

	@Column(name = "data_nascimento", nullable = false)
	private LocalDate dataNascimento;

	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;

	protected Cliente() {
	}

	public Cliente(String nome, String cpf, String email, LocalDate dataNascimento) {
		this.nome = Objects.requireNonNull(nome, "nome e obrigatorio");
		this.cpf = Objects.requireNonNull(cpf, "cpf e obrigatorio");
		this.email = Objects.requireNonNull(email, "email e obrigatorio");
		this.dataNascimento = Objects.requireNonNull(dataNascimento, "dataNascimento e obrigatoria");
		this.criadoEm = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}

	public String getCpf() {
		return cpf;
	}

	public String getEmail() {
		return email;
	}

	public LocalDate getDataNascimento() {
		return dataNascimento;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Cliente cliente)) {
			return false;
		}
		return id != null && id.equals(cliente.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
