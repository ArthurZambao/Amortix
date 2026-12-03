package br.com.arthurzambao.financiamento.cliente.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.arthurzambao.financiamento.cliente.dominio.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

	boolean existsByCpf(String cpf);

	boolean existsByEmail(String email);

	Optional<Cliente> findByCpf(String cpf);
}
