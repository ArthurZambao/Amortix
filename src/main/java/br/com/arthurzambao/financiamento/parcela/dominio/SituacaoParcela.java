package br.com.arthurzambao.financiamento.parcela.dominio;

import br.com.arthurzambao.financiamento.compartilhado.excecao.TransicaoInvalidaException;

public enum SituacaoParcela {
	PENDENTE,
	PAGA,
	ATRASADA;

	public boolean podeTransitarPara(SituacaoParcela destino) {
		return switch (this) {
			case PENDENTE -> destino == PAGA || destino == ATRASADA;
			case ATRASADA -> destino == PAGA;
			case PAGA -> false;
		};
	}

	public void validarTransicao(SituacaoParcela destino) {
		if (!podeTransitarPara(destino)) {
			throw new TransicaoInvalidaException(
					"Nao e permitido transitar parcela de " + this + " para " + destino);
		}
	}
}
