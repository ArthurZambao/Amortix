package br.com.arthurzambao.financiamento.amortizacao.dominio;

import java.math.BigDecimal;
import java.util.List;

public interface CalculadoraAmortizacao {

	SistemaAmortizacao sistema();

	List<ParcelaCalculada> calcular(BigDecimal valorContratado, int prazoEmMeses, BigDecimal taxaMensal);
}
