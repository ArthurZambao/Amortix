package br.com.arthurzambao.financiamento.contrato.dominio;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;
import br.com.arthurzambao.financiamento.compartilhado.excecao.ContratoInativoException;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "contratos")
@Audited
public class Contrato {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id")
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cliente_id", nullable = false)
	@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
	private Cliente cliente;

	@Column(name = "valor_contratado", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorContratado;

	@Column(name = "taxa_mensal", nullable = false, precision = 9, scale = 6)
	private BigDecimal taxaMensal;

	@Column(name = "prazo_em_meses", nullable = false)
	private Integer prazoEmMeses;

	@Enumerated(EnumType.STRING)
	@Column(name = "sistema_amortizacao", nullable = false, length = 10)
	private SistemaAmortizacao sistemaAmortizacao;

	@Column(name = "saldo_devedor", nullable = false, precision = 19, scale = 2)
	private BigDecimal saldoDevedor;

	@Enumerated(EnumType.STRING)
	@Column(name = "situacao", nullable = false, length = 20)
	private SituacaoContrato situacao;

	@Column(name = "data_contratacao", nullable = false)
	private LocalDate dataContratacao;

	@Version
	@Column(name = "versao", nullable = false)
	private Long versao;

	@Column(name = "criado_em", nullable = false)
	private Instant criadoEm;

	@Column(name = "atualizado_em", nullable = false)
	private Instant atualizadoEm;

	@OneToMany(mappedBy = "contrato", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@OrderBy("numero ASC")
	private List<Parcela> parcelas = new ArrayList<>();

	protected Contrato() {
	}

	private Contrato(Cliente cliente, BigDecimal valorContratado, BigDecimal taxaMensal, Integer prazoEmMeses,
			SistemaAmortizacao sistemaAmortizacao, LocalDate dataContratacao) {
		this.cliente = Objects.requireNonNull(cliente, "cliente e obrigatorio");
		this.valorContratado = ConfiguracaoMonetaria.monetario(valorContratado);
		this.taxaMensal = ConfiguracaoMonetaria.taxa(taxaMensal);
		this.prazoEmMeses = Objects.requireNonNull(prazoEmMeses, "prazoEmMeses e obrigatorio");
		this.sistemaAmortizacao = Objects.requireNonNull(sistemaAmortizacao, "sistemaAmortizacao e obrigatorio");
		this.saldoDevedor = this.valorContratado;
		this.situacao = SituacaoContrato.ATIVO;
		this.dataContratacao = Objects.requireNonNull(dataContratacao, "dataContratacao e obrigatoria");
		this.criadoEm = Instant.now();
		this.atualizadoEm = this.criadoEm;
	}

	public static Contrato criar(Cliente cliente, BigDecimal valorContratado, BigDecimal taxaMensal,
			Integer prazoEmMeses, SistemaAmortizacao sistema, LocalDate dataContratacao,
			List<ParcelaCalculada> parcelasCalculadas) {
		Contrato contrato = new Contrato(cliente, valorContratado, taxaMensal, prazoEmMeses, sistema, dataContratacao);
		for (ParcelaCalculada calculada : parcelasCalculadas) {
			LocalDate vencimento = dataContratacao.plusMonths(calculada.numero());
			contrato.adicionarParcela(Parcela.criar(contrato, calculada, vencimento));
		}
		return contrato;
	}

	private void adicionarParcela(Parcela parcela) {
		this.parcelas.add(parcela);
	}

	public void abaterSaldo(BigDecimal valorPrincipalPago) {
		garantirPermitePagamento();
		BigDecimal abatimento = ConfiguracaoMonetaria.monetario(valorPrincipalPago);
		this.saldoDevedor = ConfiguracaoMonetaria.monetario(this.saldoDevedor.subtract(abatimento));
		if (this.saldoDevedor.signum() < 0) {
			this.saldoDevedor = ConfiguracaoMonetaria.zero();
		}
		tocar();
	}

	public void quitar() {
		transitarPara(SituacaoContrato.QUITADO);
		this.saldoDevedor = ConfiguracaoMonetaria.zero();
	}

	public void cancelar() {
		boolean possuiPagamento = parcelas.stream().anyMatch(p -> p.getValorPago().signum() > 0);
		if (possuiPagamento) {
			throw new ContratoInativoException("Nao e possivel cancelar contrato com pagamentos");
		}
		transitarPara(SituacaoContrato.CANCELADO);
	}

	public void marcarInadimplente() {
		if (this.situacao == SituacaoContrato.INADIMPLENTE) {
			return;
		}
		transitarPara(SituacaoContrato.INADIMPLENTE);
	}

	public void regularizar() {
		boolean aindaAtrasada = parcelas.stream().anyMatch(p -> p.getSituacao() == SituacaoParcela.ATRASADA);
		if (!aindaAtrasada && this.situacao == SituacaoContrato.INADIMPLENTE) {
			transitarPara(SituacaoContrato.ATIVO);
		}
	}

	public void marcarRenegociado() {
		transitarPara(SituacaoContrato.RENEGOCIADO);
	}

	public void garantirPermitePagamento() {
		if (!situacao.permitePagamento()) {
			throw new ContratoInativoException(
					"Nao e possivel pagar parcela de contrato na situacao " + situacao);
		}
	}

	public boolean todasParcelasPagas() {
		return parcelas.stream().allMatch(p -> p.getSituacao() == SituacaoParcela.PAGA);
	}

	private void transitarPara(SituacaoContrato destino) {
		this.situacao.validarTransicao(destino);
		this.situacao = destino;
		tocar();
	}

	private void tocar() {
		this.atualizadoEm = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public BigDecimal getValorContratado() {
		return valorContratado;
	}

	public BigDecimal getTaxaMensal() {
		return taxaMensal;
	}

	public Integer getPrazoEmMeses() {
		return prazoEmMeses;
	}

	public SistemaAmortizacao getSistemaAmortizacao() {
		return sistemaAmortizacao;
	}

	public BigDecimal getSaldoDevedor() {
		return saldoDevedor;
	}

	public SituacaoContrato getSituacao() {
		return situacao;
	}

	public LocalDate getDataContratacao() {
		return dataContratacao;
	}

	public Long getVersao() {
		return versao;
	}

	public Instant getCriadoEm() {
		return criadoEm;
	}

	public Instant getAtualizadoEm() {
		return atualizadoEm;
	}

	public List<Parcela> getParcelas() {
		return Collections.unmodifiableList(parcelas);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Contrato contrato)) {
			return false;
		}
		return id != null && id.equals(contrato.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
