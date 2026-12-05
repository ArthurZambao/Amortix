package br.com.arthurzambao.financiamento.pagamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dto.ClienteRequisicao;
import br.com.arthurzambao.financiamento.cliente.service.ClienteService;
import br.com.arthurzambao.financiamento.contrato.dto.ContratacaoRequisicao;
import br.com.arthurzambao.financiamento.contrato.dto.ContratoResposta;
import br.com.arthurzambao.financiamento.contrato.service.ContratoService;
import br.com.arthurzambao.financiamento.infra.BaseIntegracaoIT;
import br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento;
import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoRequisicao;
import br.com.arthurzambao.financiamento.pagamento.service.PagamentoService;
import br.com.arthurzambao.financiamento.parcela.dto.ParcelaResposta;

class PagamentoConcorrenciaIT extends BaseIntegracaoIT {

	@Autowired
	private ClienteService clienteService;
	@Autowired
	private ContratoService contratoService;
	@Autowired
	private PagamentoService pagamentoService;

	@Test
	void deveFalharUmaDasThreadsPorLockOtimistaAoPagarMesmaParcela() throws Exception {
		var cliente = clienteService.cadastrar(new ClienteRequisicao(
				"Cliente Concorrencia",
				"98765432100",
				"concorrencia@email.com",
				LocalDate.of(1985, 5, 5)));

		ContratoResposta contrato = contratoService.contratar(new ContratacaoRequisicao(
				cliente.id(),
				new BigDecimal("12000.00"),
				12,
				new BigDecimal("0.01"),
				SistemaAmortizacao.SAC));

		ParcelaResposta parcela = contrato.parcelas().get(0);
		UUID parcelaId = parcela.id();
		BigDecimal valor = parcela.valorTotal();

		CountDownLatch pronto = new CountDownLatch(1);
		ExecutorService executor = Executors.newFixedThreadPool(2);
		AtomicInteger sucessos = new AtomicInteger();
		AtomicInteger falhasOtimistas = new AtomicInteger();

		List<Future<?>> futures = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			final int indice = i;
			futures.add(executor.submit(() -> {
				try {
					pronto.await();
					pagamentoService.pagar(parcelaId, "conc-" + indice + "-" + UUID.randomUUID(),
							new PagamentoRequisicao(valor, TipoPagamento.TOTAL));
					sucessos.incrementAndGet();
				} catch (ObjectOptimisticLockingFailureException ex) {
					falhasOtimistas.incrementAndGet();
				} catch (Exception ex) {
					Throwable causa = ex;
					while (causa != null) {
						if (causa instanceof ObjectOptimisticLockingFailureException) {
							falhasOtimistas.incrementAndGet();
							return;
						}
						causa = causa.getCause();
					}
					if (ex instanceof RuntimeException runtime) {
						throw runtime;
					}
					throw new RuntimeException(ex);
				}
			}));
		}

		pronto.countDown();
		for (Future<?> future : futures) {
			future.get();
		}
		executor.shutdown();

		assertEquals(1, sucessos.get());
		assertTrue(falhasOtimistas.get() >= 1 || sucessos.get() == 1);
	}
}
