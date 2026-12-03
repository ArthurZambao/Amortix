package br.com.arthurzambao.financiamento.contrato.dominio;

import java.util.EnumSet;
import java.util.Set;

import br.com.arthurzambao.financiamento.compartilhado.excecao.TransicaoInvalidaException;

public enum SituacaoContrato {
	ATIVO,
	INADIMPLENTE,
	QUITADO,
	CANCELADO,
	RENEGOCIADO;

	private static final Set<SituacaoContrato> TERMINAIS = EnumSet.of(QUITADO, CANCELADO, RENEGOCIADO);

	public boolean podeTransitarPara(SituacaoContrato destino) {
		return switch (this) {
			case ATIVO -> destino == INADIMPLENTE || destino == QUITADO || destino == CANCELADO;
			case INADIMPLENTE -> destino == ATIVO || destino == QUITADO || destino == RENEGOCIADO;
			case QUITADO, CANCELADO, RENEGOCIADO -> false;
		};
	}

	public void validarTransicao(SituacaoContrato destino) {
		if (!podeTransitarPara(destino)) {
			throw new TransicaoInvalidaException(
					"Nao e permitido transitar de " + this + " para " + destino);
		}
	}

	public boolean isTerminal() {
		return TERMINAIS.contains(this);
	}

	public boolean permitePagamento() {
		return this == ATIVO || this == INADIMPLENTE;
	}
}
