package br.com.arthurzambao.financiamento.compartilhado.excecao;

public class TransicaoInvalidaException extends NegocioException {

	public TransicaoInvalidaException(String detalhe) {
		super("Transicao invalida", detalhe);
	}
}
