package br.com.arthurzambao.financiamento.seguranca.dominio;

import java.util.Objects;
import java.util.UUID;

import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id")
	private UUID id;

	@Column(name = "email", nullable = false, length = 150)
	private String email;

	@Column(name = "senha_hash", nullable = false)
	private String senhaHash;

	@Enumerated(EnumType.STRING)
	@Column(name = "perfil", nullable = false, length = 20)
	private Perfil perfil;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cliente_id")
	private Cliente cliente;

	@Column(name = "ativo", nullable = false)
	private boolean ativo;

	protected Usuario() {
	}

	public Usuario(String email, String senhaHash, Perfil perfil, Cliente cliente) {
		this.email = Objects.requireNonNull(email, "email e obrigatorio");
		this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash e obrigatoria");
		this.perfil = Objects.requireNonNull(perfil, "perfil e obrigatorio");
		this.cliente = cliente;
		this.ativo = true;
	}

	public UUID getId() {
		return id;
	}

	public String getEmail() {
		return email;
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void desativar() {
		this.ativo = false;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Usuario usuario)) {
			return false;
		}
		return id != null && id.equals(usuario.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
