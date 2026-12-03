package br.com.arthurzambao.financiamento.compartilhado.excecao;

public class ParcelaJaPagaException extends NegocioException {

	public ParcelaJaPagaException(String detalhe) {
		super("Parcela ja paga", detalhe);
	}
}
