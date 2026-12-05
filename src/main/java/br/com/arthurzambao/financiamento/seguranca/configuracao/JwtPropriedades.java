package br.com.arthurzambao.financiamento.seguranca.configuracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "financiamento.jwt")
public class JwtPropriedades {

	private String issuer = "financiamento-api";
	private long expiracaoMinutos = 60;
	private String secret;

	public String getIssuer() {
		return issuer;
	}

	public void setIssuer(String issuer) {
		this.issuer = issuer;
	}

	public long getExpiracaoMinutos() {
		return expiracaoMinutos;
	}

	public void setExpiracaoMinutos(long expiracaoMinutos) {
		this.expiracaoMinutos = expiracaoMinutos;
	}

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}
}
