package br.com.arthurzambao.financiamento.parcela.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.arthurzambao.financiamento.parcela.dominio.Parcela;
import br.com.arthurzambao.financiamento.parcela.dominio.SituacaoParcela;

public interface ParcelaRepository extends JpaRepository<Parcela, UUID> {

	List<Parcela> findByContratoIdOrderByNumeroAsc(UUID contratoId);

	@EntityGraph(attributePaths = {"contrato", "contrato.cliente"})
	Optional<Parcela> findWithContratoById(UUID id);

	@EntityGraph(attributePaths = {"contrato"})
	List<Parcela> findBySituacaoAndDataVencimentoBefore(SituacaoParcela situacao, LocalDate data);
}
