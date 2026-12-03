package br.com.arthurzambao.financiamento.pagamento.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.arthurzambao.financiamento.pagamento.dominio.Pagamento;

public interface PagamentoRepository extends JpaRepository<Pagamento, UUID> {

	Optional<Pagamento> findByChaveIdempotencia(String chaveIdempotencia);

	List<Pagamento> findByParcelaIdOrderByCriadoEmAsc(UUID parcelaId);

	boolean existsByParcelaContratoId(UUID contratoId);
}
