package br.com.arthurzambao.financiamento.compartilhado.excecao;

public class ContratoInativoException extends NegocioException {

	public ContratoInativoException(String detalhe) {
		super("Contrato inativo", detalhe);
	}
}
