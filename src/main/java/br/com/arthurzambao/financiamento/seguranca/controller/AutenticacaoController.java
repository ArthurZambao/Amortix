package br.com.arthurzambao.financiamento.seguranca.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.com.arthurzambao.financiamento.compartilhado.excecao.RecursoNaoEncontradoException;
import br.com.arthurzambao.financiamento.seguranca.dominio.Usuario;
import br.com.arthurzambao.financiamento.seguranca.dto.LoginRequisicao;
import br.com.arthurzambao.financiamento.seguranca.dto.TokenResposta;
import br.com.arthurzambao.financiamento.seguranca.jwt.JwtService;
import br.com.arthurzambao.financiamento.seguranca.repository.UsuarioRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/autenticacao")
public class AutenticacaoController {

	private final AuthenticationManager authenticationManager;
	private final UsuarioRepository usuarioRepository;
	private final JwtService jwtService;

	public AutenticacaoController(AuthenticationManager authenticationManager,
			UsuarioRepository usuarioRepository,
			JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.usuarioRepository = usuarioRepository;
		this.jwtService = jwtService;
	}

	@PostMapping("/login")
	public TokenResposta login(@Valid @RequestBody LoginRequisicao requisicao) {
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(requisicao.email(), requisicao.senha()));
		} catch (AuthenticationException ex) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais invalidas");
		}

		Usuario usuario = usuarioRepository.findByEmail(requisicao.email())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado"));

		String token = jwtService.gerarToken(usuario);
		return new TokenResposta(token, "Bearer", jwtService.expiracaoSegundos());
	}
}
