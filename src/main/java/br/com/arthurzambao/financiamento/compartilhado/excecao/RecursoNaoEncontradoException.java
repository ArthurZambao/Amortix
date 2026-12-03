package br.com.arthurzambao.financiamento.compartilhado.excecao;

public class RecursoNaoEncontradoException extends NegocioException {

	public RecursoNaoEncontradoException(String detalhe) {
		super("Recurso nao encontrado", detalhe);
	}
}
