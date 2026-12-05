package br.com.arthurzambao.financiamento.seguranca.jwt;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.com.arthurzambao.financiamento.seguranca.configuracao.JwtPropriedades;
import br.com.arthurzambao.financiamento.seguranca.dominio.Perfil;
import br.com.arthurzambao.financiamento.seguranca.dominio.Usuario;

@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final JwtPropriedades propriedades;

	public JwtService(JwtEncoder jwtEncoder, JwtPropriedades propriedades) {
		this.jwtEncoder = jwtEncoder;
		this.propriedades = propriedades;
	}

	public String gerarToken(Usuario usuario) {
		Instant agora = Instant.now();
		Instant expiracao = agora.plus(propriedades.getExpiracaoMinutos(), ChronoUnit.MINUTES);

		JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
				.issuer(propriedades.getIssuer())
				.issuedAt(agora)
				.expiresAt(expiracao)
				.subject(usuario.getEmail())
				.claim("uid", usuario.getId().toString())
				.claim("roles", List.of(usuario.getPerfil().name()));

		if (usuario.getCliente() != null) {
			builder.claim("clienteId", usuario.getCliente().getId().toString());
		}

		return jwtEncoder.encode(JwtEncoderParameters.from(builder.build())).getTokenValue();
	}

	public long expiracaoSegundos() {
		return propriedades.getExpiracaoMinutos() * 60;
	}

	public String authorityDe(Perfil perfil) {
		return "ROLE_" + perfil.name();
	}
}
