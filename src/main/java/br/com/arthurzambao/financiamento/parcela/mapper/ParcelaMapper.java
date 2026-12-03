package br.com.arthurzambao.financiamento.parcela.mapper;

import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;

public final class ParcelaMapper {

	private ParcelaMapper() {
	}

	public static ParcelaResposta paraResposta(Parcela parcela) {
		return new ParcelaResposta(
				parcela.getId(),
				parcela.getNumero(),
				parcela.getDataVencimento(),
				parcela.getValorPrincipal(),
				parcela.getValorJuros(),
				parcela.getValorTotal(),
				parcela.getValorPago(),
				parcela.getValorMulta(),
				parcela.getValorJurosMora(),
				parcela.getSituacao(),
				parcela.getDataPagamento());
	}
}
