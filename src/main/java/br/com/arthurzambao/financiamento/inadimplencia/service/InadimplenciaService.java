package br.com.arthurzambao.financiamento.inadimplencia.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.inadimplencia.dominio.CalculadoraMora;
import br.com.arthurzambao.financiamento.inadimplencia.dominio.CalculadoraMora.ResultadoMora;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;
import br.com.arthurzambao.financiamento.parcela.repository.ParcelaRepository;

@Service
public class InadimplenciaService {

	private static final Logger log = LoggerFactory.getLogger(InadimplenciaService.class);

	private final ParcelaRepository parcelaRepository;
	private final CalculadoraMora calculadoraMora;

	public InadimplenciaService(ParcelaRepository parcelaRepository, CalculadoraMora calculadoraMora) {
		this.parcelaRepository = parcelaRepository;
		this.calculadoraMora = calculadoraMora;
	}

	@Transactional
	public int processar(LocalDate dataReferencia) {
		List<Parcela> vencidas = parcelaRepository.findBySituacaoAndDataVencimentoBefore(
				SituacaoParcela.PENDENTE, dataReferencia);

		int processadas = 0;
		for (Parcela parcela : vencidas) {
			ResultadoMora mora = calculadoraMora.calcular(parcela, dataReferencia);
			parcela.marcarAtrasada(mora.multa(), mora.jurosMora());
			parcela.getContrato().marcarInadimplente();
			processadas++;
		}

		log.info("Inadimplencia processada: {} parcelas marcadas como atrasadas em {}", processadas, dataReferencia);
		return processadas;
	}
}
