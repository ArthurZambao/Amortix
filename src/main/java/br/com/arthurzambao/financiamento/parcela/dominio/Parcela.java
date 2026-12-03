package br.com.arthurzambao.financiamento.parcela.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;
import br.com.arthurzambao.financiamento.compartilhado.excecao.ParcelaJaPagaException;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento;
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
import jakarta.persistence.Version;

@Entity
@Table(name = "parcelas")
@Audited
public class Parcela {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id")
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "contrato_id", nullable = false)
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private Contrato contrato;

	@Column(name = "numero", nullable = false)
	private Integer numero;

	@Column(name = "data_vencimento", nullable = false)
	private LocalDate dataVencimento;

	@Column(name = "valor_principal", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorPrincipal;

	@Column(name = "valor_juros", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorJuros;

	@Column(name = "valor_total", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorTotal;

	@Column(name = "valor_pago", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorPago;

	@Column(name = "valor_multa", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorMulta;

	@Column(name = "valor_juros_mora", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorJurosMora;

	@Enumerated(EnumType.STRING)
	@Column(name = "situacao", nullable = false, length = 20)
	private SituacaoParcela situacao;

	@Column(name = "data_pagamento")
	private LocalDate dataPagamento;

	@Version
	@Column(name = "versao", nullable = false)
	private Long versao;

	protected Parcela() {
	}

	private Parcela(Contrato contrato, ParcelaCalculada calculada, LocalDate dataVencimento) {
		this.contrato = Objects.requireNonNull(contrato);
		this.numero = calculada.numero();
		this.dataVencimento = dataVencimento;
		this.valorPrincipal = ConfiguracaoMonetaria.monetario(calculada.valorPrincipal());
		this.valorJuros = ConfiguracaoMonetaria.monetario(calculada.valorJuros());
		this.valorTotal = ConfiguracaoMonetaria.monetario(calculada.valorTotal());
		this.valorPago = ConfiguracaoMonetaria.zero();
		this.valorMulta = ConfiguracaoMonetaria.zero();
		this.valorJurosMora = ConfiguracaoMonetaria.zero();
		this.situacao = SituacaoParcela.PENDENTE;
	}

	public static Parcela criar(Contrato contrato, ParcelaCalculada calculada, LocalDate dataVencimento) {
		return new Parcela(contrato, calculada, dataVencimento);
	}

	public BigDecimal valorDevido() {
		return ConfiguracaoMonetaria.monetario(
				valorTotal.add(valorMulta).add(valorJurosMora).subtract(valorPago));
	}

	/**
	 * Registra pagamento total, parcial ou antecipado.
	 * No antecipado (antes do vencimento), desconta juros proporcionais ao valor principal quitado.
	 */
	public ResultadoPagamentoParcela registrarPagamento(BigDecimal valor, TipoPagamento tipoSolicitado, LocalDate data) {
		contrato.garantirPermitePagamento();
		if (situacao == SituacaoParcela.PAGA) {
			throw new ParcelaJaPagaException("Parcela " + numero + " ja esta paga");
		}

		BigDecimal valorInformado = ConfiguracaoMonetaria.monetario(valor);
		if (valorInformado.signum() <= 0) {
			throw new IllegalArgumentException("Valor do pagamento deve ser positivo");
		}

		boolean antecipado = tipoSolicitado == TipoPagamento.ANTECIPADO
				&& situacao == SituacaoParcela.PENDENTE
				&& !data.isAfter(dataVencimento);

		BigDecimal devido;
		BigDecimal principalRestante = principalRestante();

		if (antecipado) {
			devido = principalRestante;
		} else {
			devido = valorDevido();
		}

		BigDecimal valorEfetivo = valorInformado.min(devido);
		BigDecimal principalAntes = principalRestante;

		this.valorPago = ConfiguracaoMonetaria.monetario(this.valorPago.add(valorEfetivo));

		BigDecimal principalAbatido;
		if (antecipado) {
			principalAbatido = valorEfetivo;
			BigDecimal proporcao = principalAntes.signum() == 0
					? BigDecimal.ZERO
					: valorEfetivo.divide(principalAntes, 8, ConfiguracaoMonetaria.ARREDONDAMENTO);
			BigDecimal jurosRestantes = ConfiguracaoMonetaria.monetario(
					valorJuros.multiply(BigDecimal.ONE.subtract(proporcaoPrincipalPagoAntesDoUltimoPagamento())));
			BigDecimal desconto = ConfiguracaoMonetaria.monetario(jurosRestantes.multiply(proporcao));
			this.valorJuros = ConfiguracaoMonetaria.monetario(this.valorJuros.subtract(desconto).max(ConfiguracaoMonetaria.zero()));
			this.valorTotal = ConfiguracaoMonetaria.monetario(this.valorPrincipal.add(this.valorJuros));
		} else {
			principalAbatido = calcularPrincipalAbatido(valorEfetivo, principalAntes, devido);
		}

		TipoPagamento tipoEfetivo;
		if (valorDevido().signum() <= 0 || this.valorPago.compareTo(
				ConfiguracaoMonetaria.monetario(valorTotal.add(valorMulta).add(valorJurosMora))) >= 0) {
			marcarPaga(data);
			tipoEfetivo = antecipado ? TipoPagamento.ANTECIPADO : TipoPagamento.TOTAL;
			principalAbatido = principalAntes;
		} else {
			tipoEfetivo = TipoPagamento.PARCIAL;
		}

		return new ResultadoPagamentoParcela(valorEfetivo, principalAbatido, tipoEfetivo);
	}

	private BigDecimal principalRestante() {
		BigDecimal jaPagoPrincipal = proporcaoPrincipalPago();
		return ConfiguracaoMonetaria.monetario(valorPrincipal.subtract(jaPagoPrincipal).max(ConfiguracaoMonetaria.zero()));
	}

	private BigDecimal proporcaoPrincipalPago() {
		BigDecimal base = ConfiguracaoMonetaria.monetario(valorTotal.add(valorMulta).add(valorJurosMora));
		if (base.signum() == 0 || valorPago.signum() == 0) {
			return ConfiguracaoMonetaria.zero();
		}
		return ConfiguracaoMonetaria.monetario(
				valorPago.multiply(valorPrincipal).divide(base, ConfiguracaoMonetaria.ESCALA_MONETARIA,
						ConfiguracaoMonetaria.ARREDONDAMENTO)).min(valorPrincipal);
	}

	private BigDecimal proporcaoPrincipalPagoAntesDoUltimoPagamento() {
		return proporcaoPrincipalPago();
	}

	private BigDecimal calcularPrincipalAbatido(BigDecimal valorEfetivo, BigDecimal principalAntes, BigDecimal devidoAntes) {
		if (devidoAntes.signum() == 0) {
			return ConfiguracaoMonetaria.zero();
		}
		BigDecimal proporcao = valorEfetivo.divide(devidoAntes, 8, ConfiguracaoMonetaria.ARREDONDAMENTO);
		return ConfiguracaoMonetaria.monetario(principalAntes.multiply(proporcao));
	}

	public void marcarAtrasada(BigDecimal multa, BigDecimal jurosMora) {
		if (situacao == SituacaoParcela.PAGA) {
			return;
		}
		if (situacao == SituacaoParcela.PENDENTE) {
			situacao.validarTransicao(SituacaoParcela.ATRASADA);
			this.situacao = SituacaoParcela.ATRASADA;
		}
		this.valorMulta = ConfiguracaoMonetaria.monetario(multa);
		this.valorJurosMora = ConfiguracaoMonetaria.monetario(jurosMora);
	}

	private void marcarPaga(LocalDate data) {
		situacao.validarTransicao(SituacaoParcela.PAGA);
		this.situacao = SituacaoParcela.PAGA;
		this.dataPagamento = data;
		this.valorPago = ConfiguracaoMonetaria.monetario(valorTotal.add(valorMulta).add(valorJurosMora));
	}

	public UUID getId() {
		return id;
	}

	public Contrato getContrato() {
		return contrato;
	}

	public Integer getNumero() {
		return numero;
	}

	public LocalDate getDataVencimento() {
		return dataVencimento;
	}

	public BigDecimal getValorPrincipal() {
		return valorPrincipal;
	}

	public BigDecimal getValorJuros() {
		return valorJuros;
	}

	public BigDecimal getValorTotal() {
		return valorTotal;
	}

	public BigDecimal getValorPago() {
		return valorPago;
	}

	public BigDecimal getValorMulta() {
		return valorMulta;
	}

	public BigDecimal getValorJurosMora() {
		return valorJurosMora;
	}

	public SituacaoParcela getSituacao() {
		return situacao;
	}

	public LocalDate getDataPagamento() {
		return dataPagamento;
	}

	public Long getVersao() {
		return versao;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Parcela parcela)) {
			return false;
		}
		return id != null && id.equals(parcela.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}

	public record ResultadoPagamentoParcela(BigDecimal valorEfetivo, BigDecimal principalAbatido, TipoPagamento tipo) {
	}
}
