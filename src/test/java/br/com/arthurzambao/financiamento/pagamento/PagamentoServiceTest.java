package br.com.arthurzambao.financiamento.pagamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.arthurzambao.financiamento.amortizacao.dominio.CalculadoraSac;
import br.com.arthurzambao.financiamento.amortizacao.dominio.SistemaAmortizacao;
import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;
import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;
import br.com.arthurzambao.financiamento.contrato.repository.ContratoRepository;
import br.com.arthurzambao.financiamento.pagamento.dominio.Pagamento;
import br.com.arthurzambao.financiamento.pagamento.dominio.TipoPagamento;
import br.com.arthurzambao.financiamento.pagamento.dto.PagamentoRequisicao;
import br.com.arthurzambao.financiamento.pagamento.repository.PagamentoRepository;
import br.com.arthurzambao.financiamento.pagamento.service.PagamentoService;
import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.repository.ParcelaRepository;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

	@Mock
	private PagamentoRepository pagamentoRepository;
	@Mock
	private ParcelaRepository parcelaRepository;
	@Mock
	private ContratoRepository contratoRepository;

	private PagamentoService pagamentoService;
	private Contrato contrato;
	private Parcela parcela;

	@BeforeEach
	void setUp() {
		pagamentoService = new PagamentoService(pagamentoRepository, parcelaRepository, contratoRepository);
		Cliente cliente = new Cliente("Ana", "12345678901", "ana@email.com", LocalDate.of(1990, 1, 1));
		contrato = Contrato.criar(cliente, new BigDecimal("12000.00"), new BigDecimal("0.01"), 12,
				SistemaAmortizacao.SAC, LocalDate.now(),
				new CalculadoraSac().calcular(new BigDecimal("12000.00"), 12, new BigDecimal("0.01")));
		parcela = contrato.getParcelas().get(0);
	}

	@Test
	void deveRegistrarPagamentoEAbaterSaldo() {
		UUID parcelaId = UUID.randomUUID();
		when(pagamentoRepository.findByChaveIdempotencia("key-1")).thenReturn(Optional.empty());
		when(parcelaRepository.findWithContratoById(parcelaId)).thenReturn(Optional.of(parcela));
		when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(inv -> inv.getArgument(0));
		when(contratoRepository.save(any(Contrato.class))).thenAnswer(inv -> inv.getArgument(0));

		var resposta = pagamentoService.pagar(parcelaId, "key-1",
				new PagamentoRequisicao(parcela.getValorTotal(), TipoPagamento.TOTAL));

		assertEquals(TipoPagamento.TOTAL, resposta.tipo());
		ArgumentCaptor<Pagamento> captor = ArgumentCaptor.forClass(Pagamento.class);
		verify(pagamentoRepository).save(captor.capture());
		assertEquals("key-1", captor.getValue().getChaveIdempotencia());
	}

	@Test
	void deveRetornarPagamentoExistenteQuandoMesmaChaveIdempotencia() {
		Pagamento existente = Pagamento.criar(parcela, parcela.getValorTotal(), TipoPagamento.TOTAL, "key-1");
		when(pagamentoRepository.findByChaveIdempotencia("key-1")).thenReturn(Optional.of(existente));

		var resposta = pagamentoService.pagar(UUID.randomUUID(), "key-1",
				new PagamentoRequisicao(parcela.getValorTotal(), TipoPagamento.TOTAL));

		assertEquals("key-1", resposta.chaveIdempotencia());
		verify(pagamentoRepository).findByChaveIdempotencia("key-1");
	}
}
