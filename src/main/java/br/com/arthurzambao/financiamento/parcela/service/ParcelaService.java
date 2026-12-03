package br.com.arthurzambao.financiamento.parcela.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;
import br.com.arthurzambao.financiamento.parcela.mapper.ParcelaMapper;
import br.com.arthurzambao.financiamento.parcela.repository.ParcelaRepository;

@Service
public class ParcelaService {

	private final ParcelaRepository parcelaRepository;

	public ParcelaService(ParcelaRepository parcelaRepository) {
		this.parcelaRepository = parcelaRepository;
	}

	@Transactional(readOnly = true)
	public ParcelaResposta buscarPorId(UUID id) {
		return ParcelaMapper.paraResposta(buscarEntidade(id));
	}

	@Transactional(readOnly = true)
	public Parcela buscarEntidade(UUID id) {
		return parcelaRepository.findWithContratoById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Parcela nao encontrada: " + id));
	}
}
