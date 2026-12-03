package br.com.arthurzambao.financiamento.compartilhado.excecao;

public class PagamentoDuplicadoException extends NegocioException {

	public PagamentoDuplicadoException(String detalhe) {
		super("Pagamento duplicado", detalhe);
	}
}
