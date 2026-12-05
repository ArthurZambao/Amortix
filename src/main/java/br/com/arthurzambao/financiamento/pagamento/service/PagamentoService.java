package br.com.arthurzambao.financiamento.pagamento.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.repository.ContratoRepository;
import br.com.arthurzambao.financiamento.pagamento.dominio.Pagamento;
import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoRequisicao;
import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoResposta;
import br.com.arthurzambao.financiamento.pagamento.mapper.PagamentoMapper;
import br.com.arthurzambao.financiamento.pagamento.repository.PagamentoRepository;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela.ResultadoPagamentoParcela;
import br.com.arthurzambao.financiamento.parcela.repository.ParcelaRepository;

@Service
public class PagamentoService {

	private final PagamentoRepository pagamentoRepository;
	private final ParcelaRepository parcelaRepository;
	private final ContratoRepository contratoRepository;

	public PagamentoService(PagamentoRepository pagamentoRepository,
			ParcelaRepository parcelaRepository,
			ContratoRepository contratoRepository) {
		this.pagamentoRepository = pagamentoRepository;
		this.parcelaRepository = parcelaRepository;
		this.contratoRepository = contratoRepository;
	}

	@Transactional
	public PagamentoResposta pagar(UUID parcelaId, String chaveIdempotencia, PagamentoRequisicao requisicao) {
		var existente = pagamentoRepository.findByChaveIdempotencia(chaveIdempotencia);
		if (existente.isPresent()) {
			return PagamentoMapper.paraResposta(existente.get());
		}

		Parcela parcela = parcelaRepository.findWithContratoById(parcelaId)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Parcela nao encontrada: " + parcelaId));

		Contrato contrato = parcela.getContrato();
		ResultadoPagamentoParcela resultado = parcela.registrarPagamento(
				requisicao.valor(), requisicao.tipo(), LocalDate.now());

		Pagamento pagamento = Pagamento.criar(
				parcela, resultado.valorEfetivo(), resultado.tipo(), chaveIdempotencia);
		pagamentoRepository.save(pagamento);

		contrato.abaterSaldo(resultado.principalAbatido());
		contrato.regularizar();

		if (contrato.todasParcelasPagas()) {
			contrato.quitar();
		}

		contratoRepository.save(contrato);
		return PagamentoMapper.paraResposta(pagamento);
	}

	@Transactional(readOnly = true)
	public List<PagamentoResposta> listarPorParcela(UUID parcelaId) {
		if (!parcelaRepository.existsById(parcelaId)) {
			throw new RecursoNaoEncontradoException("Parcela nao encontrada: " + parcelaId);
		}
		return pagamentoRepository.findByParcelaIdOrderByCriadoEmAsc(parcelaId).stream()
				.map(PagamentoMapper::paraResposta)
				.toList();
	}
}
