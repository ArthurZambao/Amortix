package br.com.arthurzambao.financiamento.compartilhado.excecao;

import java.net.URI;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManipuladorGlobalExcecoes {

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
		return criar(HttpStatus.NOT_FOUND, ex);
	}

	@ExceptionHandler({
			ParcelaJaPagaException.class,
			ContratoInativoException.class,
			TransicaoInvalidaException.class,
			PagamentoDuplicadoException.class,
			NegocioException.class
	})
	public ProblemDetail tratarNegocio(NegocioException ex) {
		HttpStatus status = ex instanceof PagamentoDuplicadoException
				? HttpStatus.CONFLICT
				: HttpStatus.UNPROCESSABLE_ENTITY;
		return criar(status, ex);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
		String detalhe = ex.getBindingResult().getFieldErrors().stream()
				.map(this::formatarCampo)
				.collect(Collectors.joining("; "));
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalhe);
		problem.setTitle("Requisicao invalida");
		problem.setType(URI.create("https://financiamento.local/erros/validacao"));
		return problem;
	}

	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ProblemDetail tratarConcorrencia(ObjectOptimisticLockingFailureException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
				"O recurso foi alterado por outra transacao. Tente novamente.");
		problem.setTitle("Conflito de concorrencia");
		problem.setType(URI.create("https://financiamento.local/erros/concorrencia"));
		return problem;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ProblemDetail tratarArgumentoInvalido(IllegalArgumentException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		problem.setTitle("Argumento invalido");
		problem.setType(URI.create("https://financiamento.local/erros/argumento-invalido"));
		return problem;
	}

	private ProblemDetail criar(HttpStatus status, NegocioException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
		problem.setTitle(ex.getTitulo());
		problem.setType(URI.create("https://financiamento.local/erros/negocio"));
		return problem;
	}

	private String formatarCampo(FieldError erro) {
		return erro.getField() + ": " + erro.getDefaultMessage();
	}
}
