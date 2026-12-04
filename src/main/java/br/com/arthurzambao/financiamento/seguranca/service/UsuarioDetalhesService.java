package br.com.arthurzambao.financiamento.seguranca.service;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.arthurzambao.financiamento.seguranca.dominio.Usuario;
import br.com.arthurzambao.financiamento.seguranca.repository.UsuarioRepository;

@Service
public class UsuarioDetalhesService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;

	public UsuarioDetalhesService(UsuarioRepository usuarioRepository) {
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Usuario usuario = usuarioRepository.findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado: " + username));

		if (!usuario.isAtivo()) {
			throw new UsernameNotFoundException("Usuario inativo: " + username);
		}

		return User.withUsername(usuario.getEmail())
				.password(usuario.getSenhaHash())
				.authorities(List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getPerfil().name())))
				.build();
	}
}
