package br.com.arthurzambao.financiamento.contrato.mapper;

import java.util.List;

import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoResposta;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;
import br.com.arthurzambao.financiamento.parcela.mapper.ParcelaMapper;

public final class ContratoMapper {

	private ContratoMapper() {
	}

	public static ContratoResposta paraResposta(Contrato contrato) {
		List<ParcelaResposta> parcelas = contrato.getParcelas().stream()
				.map(ParcelaMapper::paraResposta)
				.toList();
		return new ContratoResposta(
				contrato.getId(),
				contrato.getCliente().getId(),
				contrato.getValorContratado(),
				contrato.getTaxaMensal(),
				contrato.getPrazoEmMeses(),
				contrato.getSistemaAmortizacao(),
				contrato.getSaldoDevedor(),
				contrato.getSituacao(),
				contrato.getDataContratacao(),
				contrato.getCriadoEm(),
				parcelas);
	}

	public static ContratoResposta paraRespostaSemParcelas(Contrato contrato) {
		return new ContratoResposta(
				contrato.getId(),
				contrato.getCliente().getId(),
				contrato.getValorContratado(),
				contrato.getTaxaMensal(),
				contrato.getPrazoEmMeses(),
				contrato.getSistemaAmortizacao(),
				contrato.getSaldoDevedor(),
				contrato.getSituacao(),
				contrato.getDataContratacao(),
				contrato.getCriadoEm(),
				List.of());
	}
}
