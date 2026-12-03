package br.com.arthurzambao.financiamento.contrato.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import br.com.arthurzambao.financiamento.contrato.dominio.Contrato;

public interface ContratoRepository extends JpaRepository<Contrato, UUID>, JpaSpecificationExecutor<Contrato> {

	@EntityGraph(attributePaths = {"parcelas", "cliente"})
	Optional<Contrato> findWithParcelasById(UUID id);
}
