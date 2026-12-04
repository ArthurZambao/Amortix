package br.com.arthurzambao.financiamento.compartilhado.configuracao;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.arthurzambao.financiamento.inadimplencia.dominio.CalculadoraMora;

@Configuration
public class MoraConfiguracao {

	@Bean
	@ConfigurationProperties(prefix = "financiamento.mora")
	public MoraPropriedades moraPropriedades() {
		return new MoraPropriedades();
	}

	@Bean
	public CalculadoraMora calculadoraMora(MoraPropriedades propriedades) {
		return new CalculadoraMora(propriedades.getPercentualMulta(), propriedades.getPercentualJurosMensal());
	}

	public static class MoraPropriedades {
		private BigDecimal percentualMulta = new BigDecimal("0.02");
		private BigDecimal percentualJurosMensal = new BigDecimal("0.01");

		public BigDecimal getPercentualMulta() {
			return percentualMulta;
		}

		public void setPercentualMulta(BigDecimal percentualMulta) {
			this.percentualMulta = percentualMulta;
		}

		public BigDecimal getPercentualJurosMensal() {
			return percentualJurosMensal;
		}

		public void setPercentualJurosMensal(BigDecimal percentualJurosMensal) {
			this.percentualJurosMensal = percentualJurosMensal;
		}
	}
}
