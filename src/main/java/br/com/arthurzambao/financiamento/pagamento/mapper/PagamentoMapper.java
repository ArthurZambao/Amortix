package br.com.arthurzambao.financiamento.pagamento.mapper;

import br.com.arthurzambao.financiamento.pagamento.dominio.Pagamento;
import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoResposta;

public final class PagamentoMapper {

	private PagamentoMapper() {
	}

	public static PagamentoResposta paraResposta(Pagamento pagamento) {
		return new PagamentoResposta(
				pagamento.getId(),
				pagamento.getParcela().getId(),
				pagamento.getValor(),
				pagamento.getTipo(),
				pagamento.getDataPagamento(),
				pagamento.getChaveIdempotencia());
	}
}
