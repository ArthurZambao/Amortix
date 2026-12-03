package br.com.arthurzambao.financiamento.seguranca.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.arthurzambao.financiamento.seguranca.dominio.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

	@EntityGraph(attributePaths = "cliente")
	Optional<Usuario> findByEmail(String email);

	boolean existsByEmail(String email);
}
