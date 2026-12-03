package br.com.arthurzambao.financiamento.pagamento.dominio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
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

/**
 * Registro imutavel de pagamento (ledger). Sem UPDATE/DELETE.
 */
@Entity
@Table(name = "pagamentos")
public class Pagamento {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id")
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "parcela_id", nullable = false)
	private Parcela parcela;

	@Column(name = "valor", nullable = false, precision = 19, scale = 2)
	private BigDecimal valor;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo", nullable = false, length = 20)
	private TipoPagamento tipo;

	@Column(name = "data_pagamento", nullable = false)
	private Instant dataPagamento;

	@Column(name = "chave_idempotencia", nullable = false, length = 100)
	private String chaveIdempotencia;

	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;

	protected Pagamento() {
	}

	private Pagamento(Parcela parcela, BigDecimal valor, TipoPagamento tipo, String chaveIdempotencia) {
		this.parcela = Objects.requireNonNull(parcela);
		this.valor = ConfiguracaoMonetaria.monetario(valor);
		this.tipo = Objects.requireNonNull(tipo);
		this.chaveIdempotencia = Objects.requireNonNull(chaveIdempotencia);
		this.dataPagamento = Instant.now();
		this.criadoEm = this.dataPagamento;
	}

	public static Pagamento criar(Parcela parcela, BigDecimal valor, TipoPagamento tipo, String chaveIdempotencia) {
		if (valor == null || valor.signum() <= 0) {
			throw new IllegalArgumentException("Valor do pagamento deve ser positivo");
		}
		return new Pagamento(parcela, valor, tipo, chaveIdempotencia);
	}

	public UUID getId() {
		return id;
	}

	public Parcela getParcela() {
		return parcela;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public TipoPagamento getTipo() {
		return tipo;
	}

	public Instant getDataPagamento() {
		return dataPagamento;
	}

	public String getChaveIdempotencia() {
		return chaveIdempotencia;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Pagamento pagamento)) {
			return false;
		}
		return id != null && id.equals(pagamento.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
