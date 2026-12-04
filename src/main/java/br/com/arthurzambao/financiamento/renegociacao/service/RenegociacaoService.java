package br.com.arthurzambao.financiamento.renegociacao.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraFactory;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.compartilhado.configuracao.ConfiguracaoMonetaria;
import br.com.arthurzambao.financiamento.compartilhado.excecao.ContratoInativoException;
import br.com.arthurzambao.financiamento.compartilhado.excecao.NegocioException;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.dominio.SituacaoContrato;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoResposta;
import br.com.arthurzambao.financiamento.contrato.mapper.ContratoMapper;
import br.com.arthurzambao.financiamento.contrato.repository.ContratoRepository;
import br.com.arthurzambao.financiamento.contrato.service.ContratoService;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;
import br.com.arthurzambao.financiamento.renegociacao.dto.QuitacaoResposta;
import br.com.arthurzambao.financiamento.renegociacao.dto.RenegociacaoRequisicao;
import br.com.arthurzambao.financiamento.renegociacao.dto.RenegociacaoResposta;

@Service
public class RenegociacaoService {

	private final ContratoService contratoService;
	private final ContratoRepository contratoRepository;
	private final CalculadoraFactory calculadoraFactory;

	public RenegociacaoService(ContratoService contratoService,
			ContratoRepository contratoRepository,
			CalculadoraFactory calculadoraFactory) {
		this.contratoService = contratoService;
		this.contratoRepository = contratoRepository;
		this.calculadoraFactory = calculadoraFactory;
	}

	@Transactional(readOnly = true)
	public BigDecimal calcularValorQuitacao(UUID contratoId) {
		Contrato contrato = contratoService.buscarEntidade(contratoId);
		return somarSaldoPendente(contrato);
	}

	@Transactional
	public QuitacaoResposta quitar(UUID contratoId) {
		Contrato contrato = contratoService.buscarEntidade(contratoId);
		if (!contrato.getSituacao().permitePagamento()) {
			throw new ContratoInativoException("Contrato nao permite quitacao na situacao " + contrato.getSituacao());
		}

		BigDecimal valorQuitacao = somarSaldoPendente(contrato);
		for (Parcela parcela : contrato.getParcelas()) {
			if (parcela.getSituacao() != SituacaoParcela.PAGA) {
				BigDecimal devido = parcela.valorDevido();
				if (devido.signum() > 0) {
					parcela.registrarPagamento(devido,
							br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento.TOTAL,
							LocalDate.now());
				}
			}
		}

		contrato.abaterSaldo(contrato.getSaldoDevedor());
		contrato.quitar();
		contratoRepository.save(contrato);

		return new QuitacaoResposta(contrato.getId(), valorQuitacao, SituacaoContrato.QUITADO);
	}

	@Transactional
	public RenegociacaoResposta renegociar(UUID contratoId, RenegociacaoRequisicao requisicao) {
		Contrato original = contratoService.buscarEntidade(contratoId);
		if (original.getSituacao() != SituacaoContrato.INADIMPLENTE
				&& original.getSituacao() != SituacaoContrato.ATIVO) {
			throw new NegocioException("Renegociacao invalida",
					"Somente contratos ATIVO ou INADIMPLENTE podem ser renegociados");
		}

		BigDecimal saldo = somarSaldoPendente(original);
		if (saldo.signum() <= 0) {
			throw new NegocioException("Renegociacao invalida", "Contrato sem saldo para renegociar");
		}

		if (original.getSituacao() == SituacaoContrato.ATIVO) {
			original.marcarInadimplente();
		}

		List<ParcelaCalculada> novasParcelas = calculadoraFactory.obter(requisicao.sistema())
				.calcular(saldo, requisicao.novoPrazoEmMeses(), requisicao.novaTaxaMensal());

		Contrato novo = Contrato.criar(
				original.getCliente(),
				saldo,
				requisicao.novaTaxaMensal(),
				requisicao.novoPrazoEmMeses(),
				requisicao.sistema(),
				LocalDate.now(),
				novasParcelas);

		original.marcarRenegociado();
		contratoRepository.save(original);
		Contrato salvo = contratoRepository.save(novo);

		ContratoResposta resposta = ContratoMapper.paraResposta(salvo);
		return new RenegociacaoResposta(original.getId(), resposta);
	}

	private BigDecimal somarSaldoPendente(Contrato contrato) {
		BigDecimal total = contrato.getParcelas().stream()
				.filter(p -> p.getSituacao() != SituacaoParcela.PAGA)
				.map(Parcela::valorDevido)
				.reduce(ConfiguracaoMonetaria.zero(), BigDecimal::add);
		return ConfiguracaoMonetaria.monetario(total);
	}
}
