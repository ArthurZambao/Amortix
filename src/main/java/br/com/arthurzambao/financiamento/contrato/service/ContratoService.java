package br.com.arthurzambao.financiamento.contrato.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraFactory;
import br.com.arthurzambao.financiamento.amortizacao.dominio.ParcelaCalculada;
import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.cliente.service.ClienteService;
import br.com.arthurzambao.financiamento.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.dto.ContratacaoRequisicao;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoFiltro;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoResposta;
import br.com.arthurzambao.financiamento.contrato.mapper.ContratoMapper;
import br.com.arthurzambao.financiamento.contrato.repository.ContratoRepository;
import br.com.arthurzambao.financiamento.contrato.repository.ContratoSpecification;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;
import br.com.arthurzambao.financiamento.parcela.mapper.ParcelaMapper;
import br.com.arthurzambao.financiamento.parcela.repository.ParcelaRepository;

@Service
public class ContratoService {

	private final ContratoRepository contratoRepository;
	private final ParcelaRepository parcelaRepository;
	private final ClienteService clienteService;
	private final CalculadoraFactory calculadoraFactory;

	public ContratoService(ContratoRepository contratoRepository,
			ParcelaRepository parcelaRepository,
			ClienteService clienteService,
			CalculadoraFactory calculadoraFactory) {
		this.contratoRepository = contratoRepository;
		this.parcelaRepository = parcelaRepository;
		this.clienteService = clienteService;
		this.calculadoraFactory = calculadoraFactory;
	}

	@Transactional
	public ContratoResposta contratar(ContratacaoRequisicao requisicao) {
		Cliente cliente = clienteService.buscarEntidade(requisicao.clienteId());
		List<ParcelaCalculada> parcelasCalculadas = calculadoraFactory.obter(requisicao.sistema())
				.calcular(requisicao.valor(), requisicao.prazoEmMeses(), requisicao.taxaMensal());

		Contrato contrato = Contrato.criar(
				cliente,
				requisicao.valor(),
				requisicao.taxaMensal(),
				requisicao.prazoEmMeses(),
				requisicao.sistema(),
				LocalDate.now(),
				parcelasCalculadas);

		Contrato salvo = contratoRepository.save(contrato);
		return ContratoMapper.paraResposta(salvo);
	}

	@Transactional(readOnly = true)
	public ContratoResposta buscarPorId(UUID id) {
		Contrato contrato = contratoRepository.findWithParcelasById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Contrato nao encontrado: " + id));
		return ContratoMapper.paraResposta(contrato);
	}

	@Transactional(readOnly = true)
	public Page<ContratoResposta> listar(ContratoFiltro filtro, Pageable pageable) {
		return contratoRepository
				.findAll(ContratoSpecification.comFiltros(filtro.clienteId(), filtro.situacao()), pageable)
				.map(ContratoMapper::paraRespostaSemParcelas);
	}

	@Transactional(readOnly = true)
	public List<ParcelaResposta> listarParcelas(UUID contratoId) {
		if (!contratoRepository.existsById(contratoId)) {
			throw new RecursoNaoEncontradoException("Contrato nao encontrado: " + contratoId);
		}
		return parcelaRepository.findByContratoIdOrderByNumeroAsc(contratoId).stream()
				.map(ParcelaMapper::paraResposta)
				.toList();
	}

	@Transactional
	public ContratoResposta cancelar(UUID id) {
		Contrato contrato = buscarEntidade(id);
		contrato.cancelar();
		return ContratoMapper.paraResposta(contrato);
	}

	@Transactional(readOnly = true)
	public Contrato buscarEntidade(UUID id) {
		return contratoRepository.findWithParcelasById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Contrato nao encontrado: " + id));
	}
}
