package br.com.arthurzambao.financiamento.compartilhado.excecao;

public class NegocioException extends RuntimeException {

	private final String titulo;

	public NegocioException(String titulo, String detalhe) {
		super(detalhe);
		this.titulo = titulo;
	}

	public String getTitulo() {
		return titulo;
	}
}
